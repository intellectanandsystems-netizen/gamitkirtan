fun main() {
    println("Enter Unit Consumed")
    var unit: Int = Integer.valueOf(readln())

    if (unit <= 100) {
        var count = unit * 2
        println("$count")
    } else if (unit > 100 && unit < 200) {
        var count = (100 * 2) + ((unit - 100) * 3)
        println("$count")
    } else {
        var count = (100 * 2) + (100 * 3) + ((unit - 200) * 5)
        println("$count")
    }
}