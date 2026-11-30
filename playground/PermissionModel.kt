// Task 1 — "Denied twice" model (run in Kotlin Playground: https://play.kotlinlang.org)

class PermissionModel {
    var granted = false
    var rationale = false      // true only after exactly one denial
    var dialogShows = true     // false after two denials
    private var denials = 0

    fun request(userAllows: Boolean) {
        if (!dialogShows) {
            println("no dialog, denied immediately")
        } else if (userAllows) {
            granted = true
        } else {
            denials++
        }
        rationale = !granted && denials == 1
        dialogShows = !granted && denials < 2
        println("granted=$granted rationale=$rationale dialogShows=$dialogShows")
    }
}

fun main() {
    val p = PermissionModel()
    println("Step 1: deny");    p.request(false)
    println("Step 2: deny");    p.request(false)
    println("Step 3: request"); p.request(true)
    println("Step 4: allow");   p.request(true)
}
