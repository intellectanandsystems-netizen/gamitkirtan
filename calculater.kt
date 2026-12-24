fun main() {
    println("Enter a number")
    var num1: Int = Integer.valueOf(readln())

    println("Enter a number")
    var num2: Int = Integer.valueOf(readln())
    println("1 + ")
    println("2 - ")
    println("3 * ")
    println("4 / ")
    println("Enter your choice  ")
    var choice: Int = Integer.valueOf(readln());

    if (choice == 1) {
        var ans = num1 + num2
        println("$ans")
    } else if (choice == 2) {
        var ans = num1 - num2
        println("$ans")
    } else if (choice == 3) {
        var ans = num1 * num2
        println("$ans")
    } else {
        var ans = num1 / num2
        println("$ans")
    }
}