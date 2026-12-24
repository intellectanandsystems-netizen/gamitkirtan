fun  main()
{
    for (i in 1 .. 10)
    {
        println(i)
    }
    for (i in 5 downTo 1)
        print( "${i}\t" )

    println()
    for (i in 1..5)
        print("${i}\t")

    println()

    for (i in 1..5 step 2)
        print("${i}\t")

    println()
    for (i in 5 downTo 1 step 2)
        print("${i}\t")

    println()
}