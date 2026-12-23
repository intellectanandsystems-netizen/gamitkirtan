class Product(var id: Int = 0, var name: String = "", var price: Double = 0.0) {

    fun input() {
        print("Enter Product ID: ")
        id = readln().toInt()

        print("Enter Product Name: ")
        name = readln()

        print("Enter Product Price: ")
        price = readln().toDouble()
    }

    fun show() {
        println("Product ID: $id")
        println("Product Name: $name")
        println("Product Price: $price")
        println("---------------------")
    }
}

fun main() {

    val products = mutableListOf<Product>()

    var choice: Int

    do {
        println("\n===== PRODUCT MANAGEMENT =====")
        println("1. Add Product")
        println("2. Display Product")
        println("3. Search Product")
        println("4. Update Product")
        println("5. Delete Product")
        println("6. Exit")

        print("Enter Choice: ")
        choice = readln().toInt()

        when (choice) {

            1 -> {
                val p = Product()
                p.input()

                products.add(p)

                println("Product Added Successfully!")
            }

            2 -> {
                if (products.isEmpty()) {
                    println("NO Products Found")
                } else {
                    for (p in products) {
                        p.show()
                    }
                }
            }

            3 -> {
                print("Enter Product ID: ")
                val id = readln().toInt()

                val p = products.find { it.id == id }

                if (p != null) {
                    p.show()
                } else {
                    println("Product Not Found")
                }
            }

            4 -> {
                print("Enter Product Id to Update: ")
                val id = readln().toInt()

                val p = products.find { it.id == id }

                if (p != null) {
                    println("Enter New Product Details")

                    p.input()

                    println("Product Updated Successfully!")
                } else {
                    println("Product Not Found")
                }
            }

            5 -> {
                print("Enter Product Id to Delete: ")
                val id = readln().toInt()

                val p = products.find { it.id == id }

                if (p != null) {
                    products.remove(p)

                    println("Product Deleted Successfully!")
                } else {
                    println("Product Not Found")
                }
            }

            6 -> {
                println("Thank You!")
            }

            else -> {
                println("Invalid Choice!")
            }
        }

    } while (choice != 6)
}