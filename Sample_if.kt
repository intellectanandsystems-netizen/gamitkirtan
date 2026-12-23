//import com.sun.jdi.IntegerValue

fun main() {

    println("Enter 2 Nos ");
    var x: Int = Integer.valueOf(readln());
    val y: Int = Integer.valueOf(readln());
    x = x + 5;
    if (x > y)
        println("Max is ${x}")
    else
        println("Max is ${y}")


}
