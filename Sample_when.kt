fun main() {
    println("Enter Nos  (1-5)")
    //var y:Float= readLine()!!.toFloat();
    val x: Int = Integer.valueOf(readln());
    var numberProvided = when (x) {
        1 -> "One"

        2 -> "Two"
        3 -> "Three"
        4 -> "Four"
        5 -> "Five"
        else -> "invalid number"
    }
    println("You provide $numberProvided")
}  