fun main(args : Array<String>) {
    val range: Byte = 112
    println("$range")
    val score: Int =  100000
    println("$score")


    var test: Number = 12.2
    println("$test")

    test = 12
    // Int smart cast from Number
    println("$test")

    test = 120L
    // Long smart cast from Number
    println("$test")


    val letter: Char
    letter = 'k'
    println("$letter")

    val str1 = "Hello,Users\n"
    val str2 = """Welcome To 
        |Intellect Computers""".trimMargin()
    println("$str1")

    println("$str2")
}