import kotlin.math.sqrt

fun main() {
    println("Enter No  ")
    //wrapper class
    val n: Int = Integer.valueOf(readln());
    println("1 Square  ")
    println("2 Cube  ")
    println("3 Root  ")
    println("Enter your choice  ")
    val ch: Int = Integer.valueOf(readln());
    when (ch) {
        1 -> {
            var ans = n * n
            println("Square is ${ans}")
        }

        2 -> {
            var ans = n * n * n
            println("Cube is ${ans}")
        }

        3 -> {

            var ans = sqrt(n.toDouble())
            println("Square Root is ${ans}")
        }

        else -> println("invalid number")
    }

}