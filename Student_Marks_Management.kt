fun main() {
    println("subject1: ")
    var subject1: Int = Integer.valueOf(readln())

    println("subject2: ")
    var subject2: Int = Integer.valueOf(readln())

    println("subject3:     ")
    var subject3: Int = Integer.valueOf(readln())

    println("subject4: ")
    var subject4: Int = Integer.valueOf(readln())

    println("subject5: ")
    var subject5: Int = Integer.valueOf(readln())


    println("Subject1 = $subject1 \n Subject2 = $subject2 \n Subject3 = $subject3 \n Marks of Fourth Subject4 = $subject4\n subject5 = $subject5")

    var average = subject1 + subject2 + subject3 + subject4 + subject5 / 5 println ("$avrage")



    if (subject1 > subject2 && subject1 > subject3 && subject1 > subject4 && subject1 > subject5)
        println("Highest Marks is $subject1")
    else if (subject2 > subject3 && subject2 > subject4 && subject2 > subject5)
        println("Highest Marks is $subject2")
    else if (subject3 > subject4 && subject3 > subject5)
        println("Highest Marks is $subject3")
    else if (subject4 > subject5)
        println("Highest Marks is $subject4")
    else
        println("Highest Marks is $subject5")


    if (subject1 < subject2 && subject1 < subject3 && subject1 < subject4 && subject1 < subject5)
        println("Lowest Marks is $subject1")
    else if (subject2 < subject3 && subject2 < subject4 && subject2 < subject5)
        println("Lowest Marks is $subject2")
    else if (subject3 < subject4 && subject3 < subject5)
        println("Lowest Marks is $subject3")
    else if (subject4 < subject5)
        println("Lowest Marks is $subject4")
    else
        println("Lowest Marks is $subject5")





    if (subject1 < 35)
        println("Fail")
    else if (subject2 < 35)
        println("Fail")
    else if (subject3 < 35)
        println("Fail")
    else if (subject4 < 35)
        println("Fail")
    else if (subject5 < 35)
        println("Fail")
    else
        println("Pass")

}