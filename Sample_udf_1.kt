fun main(){
    var x:Int=5
    var y:Int=10
    fnmax(x,y)
    print("code after sFunction call")
}
fun fnmax(x:Int, y:Int){
    if (x>y)
        println("Max is $x")
    else
        println("Max is ${y}")

}  