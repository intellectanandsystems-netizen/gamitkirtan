fun main() {
    println("Enter 3 Nos ")
    val x: Int = Integer.valueOf(readln());
    val y: Int = Integer.valueOf(readln());
    val z: Int = Integer.valueOf(readln());
//readLine().toFloat()
    if (x > y && x > z)
        println("Max is ${x}")
    else if (y > z)
        println("Max is ${y}")
    else
        println("Max is ${z}")
}