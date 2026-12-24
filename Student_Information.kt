fun main() {
    print("Please enter your name: ")
    val name = readln()

    print("Please enter your roll number: ")
    val rollNumber = readln().toInt()

    print("Please enter your course name: ")
    val courseName = readln()

    print("Please enter your percentage: ")
    val percentage = readln().toInt()
    println(
        """
        Student Details
        Name: $name
        Roll Number: $rollNumber
        Course: $courseName
        Percentage: $percentage%
        """.trimIndent()
    )

    val result = if (percentage >= 40) "Pass" else "Fail"
    println("Result: $result")
}