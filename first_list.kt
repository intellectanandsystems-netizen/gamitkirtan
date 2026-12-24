

fun main(){
    var theList = listOf("one", "two", "three", "four")
    println(theList)
    val theMutableList = mutableListOf("one", "two", "three", "four")
    println(theMutableList)
    theMutableList.add("five")
    println(theMutableList)
    
    
    for (i in theList.indices){
        println(theList[i])
    }
    
    val itr = theList.listIterator()
    while (itr.hasNext()) {
        println(itr.next())
    }
    theList.forEach { println(it) }
}