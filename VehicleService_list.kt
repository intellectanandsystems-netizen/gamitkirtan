class vehicle(
    var id: Int = 0,
    var name: String = "",
    var vehicle_number: String = "",
    var vehicle_type: String = "",
    var service_type: String = "",
    var service_charge: Double = 0.0,
    var service_status: String = ""
) {
    fun input() {
        print("Enter Service ID: ")
        id = readln().toInt()

        print("Enter Owner Name: ")
        name = readln()

        print("Enter Vehicle Number: ")
        vehicle_number = readln()

        print("Enter Vehicle Type: ")
        vehicle_type = readln()

        print("Enter Service Type: ")
        service_type = readln()

        print("Enter Service Charge: ")
        service_charge = readln().toDouble()

        print("Enter Service Status: ")
        service_status = readln()
    }

    fun show() {
        println("Service ID: $id")
        println("Owner Name: $name")
        println("Vehicle Number: $vehicle_number")
        println("Vehicle Type: $vehicle_type")
        println("Service Type: $service_type")
        println("Service Charge: $service_charge")
        println("Service Status: $service_status")
        println("---------------------")
    }
}

fun main() {
    val vehicles = mutableListOf<vehicle>()

    var choice: Int

    do {
        println("\n===== Vehicle MANAGMENT =====")
        println("1. Add Vehicle")
        println("2. Display Vehicle")
        println("3. Search Vehicle")
        println("4. Update Vehicle")
        println("5. Delete Vehicle")
        println("6. Exit")

        print("Enter Choice: ")
        choice = readln().toInt()

        when (choice) {
            1 -> {
                val v = vehicle()
                v.input()

                vehicles.add(v)

                println("Vehicle Added Successfully!")
            }

            2 -> {
                if (vehicles.isEmpty()) {
                    println("NO Vehicle Found")
                } else {
                    for (v in vehicles) {
                        v.show()
                    }
                }
            }

            3 -> {
                print("Enter Vehicle ID: ")
                val id = readln().toInt()

                val v = vehicles.find { it.id == id }

                if (v != null) {
                    v.show()
                } else {
                    println("Vehicle Not Found")
                }
            }

            4 -> {
                print("Enter Vehicle ID to Update: ")
                val id = readln().toInt()

                val v = vehicles.find { it.id == id }

                if (v != null) {
                    println("Enter New Vehicle Details: ")
                    v.input()

                    println("Vehicle Updated Successfully!")
                } else {
                    println("Vehicle Not Found")
                }
            }

            5 -> {
                print("Enter Vehicle ID to Delete: ")
                val id = readln().toInt()

                val result = vehicles.removeIf { it.id == id }

                if (result) {
                    println("Vehicle Deleted Successfully!")
                } else {
                    println("Vehicle Not Found")
                }
            }

            6 -> println("Application Closed")

            else -> println("Invalid Choice")
        }
    } while (choice != 6)
}