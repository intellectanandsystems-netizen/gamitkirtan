import com.sun.jdi.IntegerValue


fun main() {
    println("Enter Name")
    var nm: String? = readln()

    println("Enter Age")
    var age: Int = Integer.valueOf(readln())
    println("Hello User $nm \n Age is $age")
}