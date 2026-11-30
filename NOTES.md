# Seminar 16 — Dependency Injection with Hilt: notes

App: GitHub users (Retrofit + Room cache) and a Notes feature (Room), wired with Hilt.
Emulator used for runtime checks: `Pixel_10a` AVD.

<!-- RESULTS -->

---

## Section 1 — DI fundamentals & manual DI

### Q2 (theory) — construct / grab / supplied

| Snippet | Kind | Why |
|---|---|---|
| (a) `Room.databaseBuilder(...).build()` inside a class | construct | the class builds the database itself with `new`-style code |
| (b) `val api = ApiInstance.service` | grab | it reaches into a global object (service locator) to fetch the instance |
| (c) `class Repo(private val api: Api)` | supplied | the caller passes it through the constructor |
| (d) `LocalContext.current` in a composable | grab | the composable pulls the value out of the composition tree, nobody passes it as a parameter |
| (e) `by viewModels()` with a custom factory | grab (for the screen) | the screen fetches the ViewModel from `ViewModelProvider`; the ViewModel's own dependencies are supplied by the factory |
| (f) `@Inject lateinit var logger: Logger` | supplied | Hilt sets the field from outside; the class never creates or looks up the logger |

### Q5 (theory) — dependency graph of the Notes + Users app (arrow = "needs")

```
NotesScreen ──> NoteViewModel ───────┐
NoteDetailScreen ──> NoteDetailVM ───┼──> NoteRepository ──> NoteDao ──> AppDatabase ──> Context
DraftScreens ──> DraftViewModel ─────┘                                       ▲
UsersScreen ──> UsersViewModel ──> UserRepository ──> UserDao ───────────────┘
                                         └──> GitHubService ──> Retrofit ──> OkHttpClient
```

Pains of manual DI that this graph shows (slide 7):

1. **Factory boilerplate** — every ViewModel needed a `Factory` that reads `APPLICATION_KEY`, casts it
   to `App` and digs into the container. Hilt removes this entirely (`@HiltViewModel` + `hiltViewModel()`).
2. **Wiring order** — `AppContainer` must build `OkHttpClient` before Retrofit before the service before
   the repository. Adding one constructor parameter means editing the container. Hilt removes this:
   it reads constructors and builds the order at compile time.
3. **Lifetimes / scopes** — I had to decide by hand which objects are `by lazy` (one per app) and which are
   created per screen. Hilt only **moves** this: I still choose, but with `@Singleton`,
   `@ViewModelScoped`, ... instead of code.
4. **Context handling** — the container had to keep `applicationContext` and pass it on. Hilt moves this to
   the `@ApplicationContext` qualifier.
5. **Swapping for tests** — with a container I would need a second container class. Hilt moves this to
   `@TestInstallIn` modules.

---

## Section 2 — Setting up Hilt

### Q10 (theory) — reading a Dagger error

A Dagger error reads from the top down:

1. The first line names the **type that cannot be provided**, e.g.
   `[Dagger/MissingBinding] okhttp3.OkHttpClient cannot be provided without an @Inject constructor or an @Provides-annotated method.`
2. The next lines are the **path**: `X is injected at Y(x)` — each line is one step of the dependency
   chain, going from the missing type up to whoever needs it.
3. The last line of the path (`... is injected at MainActivity.fileDownloader` / `is requested at ...`)
   is **where the injection request started** — the entry point (an activity field, a ViewModel, ...).

The two kinds of error from the lecture:

- **Missing binding** — an interface or a third-party class has no way to be built. Fix: `@Binds` for an
  interface, `@Provides` for a class you don't own, `@Inject constructor` for your own class, and check
  the module is `@InstallIn` a component the requester can see. (Real outputs: Q13, Q14 below.)
- **Dependency cycle** — `A needs B needs C needs A`. Fix: redesign so the shared part lives in a third
  class, or break one edge with `Provider<T>` / `Lazy<T>` so the object is created later. (Real output: see Q10 result below.)

---

## Section 4 — Components & scopes

### Q17 (theory) — component hierarchy

```
SingletonComponent                 @Singleton        (whole app)
├── ActivityRetainedComponent      @ActivityRetainedScoped (survives rotation)
│   ├── ViewModelComponent         @ViewModelScoped  (one ViewModel)
│   └── ActivityComponent          @ActivityScoped   (one activity instance)
│       ├── FragmentComponent      @FragmentScoped
│       └── ViewComponent          @ViewScoped
└── ServiceComponent               @ServiceScoped
```

A child can use everything from its parents, never the other way.

- `@Singleton` class needing an `@ActivityScoped` class — **illegal**: the app-wide object would outlive
  the activity and keep it alive (leak). Dagger rejects it (Q18).
- `@ActivityScoped` class needing a `@Singleton` class — **legal**: the child sees its parent.
- `@ViewModelScoped` class injected into an activity — **illegal**: `ViewModelComponent` is a sibling of
  `ActivityComponent`, not a parent. I checked this in Q16 and got a build error.
- Configuration change: `SingletonComponent`, `ActivityRetainedComponent` and `ViewModelComponent`
  survive; `ActivityComponent`, `FragmentComponent`, `ViewComponent` and unscoped objects are rebuilt.

### Q20 (theory) — choosing scopes

| Class | Scope | Reason |
|---|---|---|
| `UserSession` (one per launch) | `@Singleton` | must be shared by every screen for the whole process; it is mutable, so keep its state thread-safe (e.g. a `StateFlow`) |
| `NoteListState` (one per screen visit) | `@ViewModelScoped` (or simply a field of the ViewModel) | should die when the screen leaves the back stack and survive rotation |
| `HttpClient` (expensive) | `@Singleton` | expensive to build, holds connection and thread pools, and `OkHttpClient` is thread-safe and meant to be shared |
| `DateFormatter` (stateless, cheap) | none | cheap to create, so caching it forever saves nothing; `SimpleDateFormat` is not thread-safe, so a fresh one per user is safer |
| `AuthToken` (changes at login) | none (read it from a `@Singleton` `UserSession`/token store) | a `@Singleton` token would keep the old value after a new login |

`@Singleton` is wrong when the object holds an activity or screen context (leak), holds state that must
reset per user or per screen, is mutable but not thread-safe, or is a value that changes (the token).
"Just make it a singleton" is not a design decision because a scope **is** a decision about lifetime and
sharing: who sees the same instance, for how long, and from which threads. The default (no scope, a new
instance every time) is the safe choice unless the object is expensive or must be shared.

---

## Section 6 — Testing

### Q26 (theory) — replacing modules in tests

- `@TestInstallIn(components = [SingletonComponent::class], replaces = [NetworkModule::class])` — a module
  in the test source set that removes `NetworkModule` from **every** Hilt test in that source set and
  installs itself instead. It must provide all the bindings the replaced module provided.
- `@HiltAndroidTest` — tells Hilt to generate a separate component for this test class (with the test
  modules installed).
- `HiltAndroidRule` — creates that component for each test and, with `hiltRule.inject()`, fills the
  test's own `@Inject` fields.
- A custom `AndroidJUnitRunner` returning `HiltTestApplication` — the app under test must be a Hilt
  application that knows about test components; the real `App` would build the production graph, so the
  runner swaps the `Application` class.
- A unit test of a class with an `@Inject constructor` needs none of this: `@Inject` is just an annotation,
  the constructor is a normal constructor, so the test calls it with hand-made fakes (see Q27).
