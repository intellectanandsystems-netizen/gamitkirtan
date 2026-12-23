fun main() {
    println("Enter A Number")
    var num: Int = Integer.valueOf(readln())

    if (num % 2 == 0)
        println("Number is Even")
    else
        println("Number is Odd")

    if (num > 0)
        println("Number is Positive")
    else if (num < 0)
        println("Number is Negative")
    else
        println("Number is Zero")
}