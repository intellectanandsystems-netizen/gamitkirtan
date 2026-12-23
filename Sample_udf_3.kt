fun main(args: Array<String>){
    var x:Int=5
    var y:Int=10
    var ans= max2(x,y)
    print("Max is $ans")
}
fun max2(x:Int, y:Int):Int{
    if (x>y)
        return  x
    else
        return  y

}  