fun main() {
    val arr = IntArray(5)
    for (i in 0..arr.size - 1) {
        println("Enter Data")
        arr[i] = Integer.valueOf(readln())

    }
    var max = arr[0]
    var sum = 0
    for (i in 0..arr.size - 1) {
        if (max < arr[i])
            max = arr[i]
        println(arr[i])
        sum = sum + arr[i]
    }
    println("\n Using For each loop\n")
    for (x in arr) {
        println(x)
    }
    println("Max is $max")
    println("Sum is $sum")
}