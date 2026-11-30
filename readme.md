# GitHub Users — Retrofit

One-screen Compose app that loads GitHub users with Retrofit.

## Items

| # | Item | Where | What to show |
|---|------|-------|--------------|
| 1 | Retrofit 2.9.0, converter-gson 2.9.0, logging-interceptor 4.10.0, INTERNET permission | `gradle/libs.versions.toml`, `app/build.gradle.kts`, `AndroidManifest.xml` | Gradle sync passes |
| 2 | `User` with `@SerializedName("avatar_url")` | `data/User.kt` | `html_url`, `type` are ignored. Misspelled `avatarUrll` (without `@SerializedName`) → no crash, value is `null` |
| 3 | `GitHubService` with `@GET`, `@Path`, `@Query` | `data/GitHubService.kt` | `users()` and `user(login)` |
| 4 | `Retrofit.Builder` with `baseUrl` + `GsonConverterFactory` | `data/ApiInstance.kt` | Base URL without trailing `/` → `IllegalArgumentException: baseUrl must end in /` |
| 5 | ViewModel + `StateFlow`, `LaunchedEffect` calls `vm.load()`, `LazyColumn` with `key = id` | `ui/UsersViewModel.kt`, `ui/UsersScreen.kt` | Removing INTERNET permission → **`java.lang.SecurityException`** ("Permission denied (missing INTERNET permission?)") |
| 6 | `@Query("per_page")` = 5, tap login → `user(login)` with `@Path` | `UsersViewModel.kt` | Exactly 5 items, id + avatarUrl under the tapped login |
| 7 | Sealed `UiState`: `Loading`, `Success(users)`, `Error(message)` | `UsersViewModel.kt` | Spinner / list / message |
| 8 | `ApiInstance.createService(...)`, Retrofit built `by lazy` | `data/ApiInstance.kt` | Find in Files `Retrofit.Builder` → one result |
| 9 | `HttpLoggingInterceptor`: `BASIC` in debug, `NONE` in release (`buildConfig = true`) | `data/ApiInstance.kt` | Logcat shows GET, 200 and time only in debug |
| 10 | `safeApiCall` → sealed `ApiResult` (`Success`, `HttpError`, `NetworkError`), retry counter, Wi-Fi settings button | `data/ApiResult.kt`, `UsersScreen.kt` | "No network", "Server error: 404", Retry hidden after 3 tries |

Note: when the failed tries reach 3, Retry is hidden and "Open Wi-Fi settings" is shown. A "Reload" button stays next to it so the list can be loaded again after the network is back.

## How a call travels from the interface to the server

```text
UsersScreen
  └─ LaunchedEffect calls vm.load()                 (the screen never calls the API itself)

UsersViewModel.load()
  └─ viewModelScope.launch { safeApiCall { service.users(perPage = 5) } }

service = ApiInstance.createService(GitHubService::class.java)
  └─ Retrofit creates a proxy object that implements GitHubService

1. Retrofit (interface → request)
   reads the annotations on users(): @GET("/users") + @Query("per_page") 5
   and builds the request  GET https://api.github.com/users?per_page=5

2. OkHttp (request → server → response)
   the OkHttpClient from ApiInstance sends it.
   HttpLoggingInterceptor logs "--> GET ..." and "<-- 200 ... (time)" (debug only)

3. Converter (response → Kotlin objects)
   GsonConverterFactory turns the JSON body into List<User>.
   "avatar_url" goes into avatarUrl because of @SerializedName,
   keys that are not in User are skipped.

4. Back in the ViewModel
   safeApiCall wraps the result:
     OK           → ApiResult.Success(users) → UiState.Success → LazyColumn
     HTTP 4xx/5xx → HttpException → ApiResult.HttpError(code) → "Server error: 404"
     no network   → IOException   → ApiResult.NetworkError    → "No network" + Retry
```
