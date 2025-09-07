import java.util.Scanner
import java.io.*

// main function to run the program
fun main() {
    val scanner = Scanner(System.`in`) // create scanner to read user input

    var running = true // flag to control the loop
    while (running) {
        // show main menu
        println("""
                Enter Number Option:
                1. Attendance
                2. Dropped
                3. Update Attendance
                4. Exit
            """.trimIndent())
        print("Enter Your Choice (1-4): ") // prompt user for choice
        val choice = scanner.nextInt() // read user input

        // call function based on choice
        when (choice) {
            1 -> attendance(scanner) // show enrolled students
            2 -> dropped(scanner) // show dropped students
            3 -> updateAttendance(scanner) // update attendance
            4 -> {
                println("Exiting Program...") // exit message
                running = false // stop loop
            }
            else -> println("Invalid Choice! Please Try Again.") // handle wrong input
        }

        println() // blank line for readability
    }
}

// function to show students with status enrolled
fun attendance(scanner: Scanner) {
    println(""" Class List
        |1. CS211
        |2. CS113
        |3. CS311
        |4. IT411
    """.trimMargin())
    print("Enter The Number Of The Class: ") // prompt class selection
    val choice = scanner.nextInt()

    // convert number to class code in lowercase
    val classCode = when (choice) {
        1 -> "CS211"
        2 -> "CS113"
        3 -> "CS311"
        4 -> "IT411"
        else -> ""
    }

    // read csv file from res folder
    val inputStream = File("res/students.csv").inputStream()
    val records = readCSV(inputStream) // parse csv into attendance objects

    // filter students with enrolled status
    val enrolled = records.filter { it.classCode == classCode && it.status == "Enrolled" }

    println("Enrolled Students in ${classCode}:")
    if (enrolled.isEmpty()) {
        println("No Enrolled Students Found.") // handle empty list
    } else {
        println(String.format("%-8s %-20s %-12s", "ID", "Name", "Attendance")) // header
        println("-".repeat(42))
        enrolled.forEach {
            println(String.format("%-8s %-20s %-12s", it.idNum, it.name, it.attendance))
        }
    }
}

// function to show students with status dropped
fun dropped(scanner: Scanner) {
    println(""" Class List
        |1. CS211
        |2. CS113
        |3. CS311
        |4. IT411
    """.trimMargin())
    print("Enter The Number Of The Class: ") // prompt class selection
    val choice = scanner.nextInt()

    // convert number to class code
    val classCode = when (choice) {
        1 -> "CS211"
        2 -> "CS113"
        3 -> "CS311"
        4 -> "IT411"
        else -> ""
    }

    // read csv file
    val inputStream = File("res/students.csv").inputStream()
    val records = readCSV(inputStream) // parse csv

    // filter students with dropped status
    val dropped = records.filter { it.classCode == classCode && it.status == "Dropped" }

    println("Dropped Students In ${classCode}:")
    if (dropped.isEmpty()) {
        println("No Dropped Students Found.") // handle empty list
    } else {
        println(String.format("%-8s %-20s %-12s", "ID", "Name", "Attendance")) // header
        println("-".repeat(42))
        dropped.forEach {
            println(String.format("%-8s %-20s %-12s", it.idNum, it.name, it.attendance))
        }
    }
}

// function to update a student's attendance
fun updateAttendance(scanner: Scanner) {
    println(""" Class List
        |1. CS211
        |2. CS113
        |3. CS311
        |4. IT411
    """.trimMargin())
    print("Enter The Number Of The Class: ") // prompt class selection
    val choice = scanner.nextInt()

    // convert number to class code
    val classCode = when (choice) {
        1 -> "CS211"
        2 -> "CS113"
        3 -> "CS311"
        4 -> "IT411"
        else -> ""
    }

    val file = File("res/students.csv") // file object for csv
    val records = readCSV(file.inputStream()).toMutableList() // mutable list to update

    print("Enter Student ID To Update Attendance: ") // prompt for student id
    val id = scanner.nextInt()

    // find student in list
    val student = records.find { it.classCode == classCode && it.idNum == id }

    if (student != null) {
        println("Current Attendance: ${student.attendance}") // show current status
        print("Enter New Status (Present, Late, Absent): ") // prompt new status
        val newStatus = scanner.next()
        val index = records.indexOf(student) // get index of student
        records[index] = student.copy(attendance = newStatus) // update attendance

        // write updated list back to csv
        file.printWriter().use { out ->
            out.println("classcode,firstname,lastname,id,attendance,status") // header
            records.forEach {
                val names = it.name.split(",") // split full name
                out.println("${it.classCode},${names[0]},${names[1]},${it.idNum},${it.attendance},${it.status}")
            }
        }
        println("Attendance Updated Successfully!") // confirm update
    } else {
        println("Student Not Found In ${classCode}.") // handle missing student
    }
}

// method to read csv and convert to attendance objects
fun readCSV(inputStream: InputStream) : List<Attendance> {
    val reader = inputStream.bufferedReader()
    val header = reader.readLine() // skip header

    return reader.lineSequence()
        .filter { it.isNotBlank() } // ignore empty lines
        .map { line ->
            val tokens = line.split(",")
            Attendance(
                classCode = tokens[0],
                name = tokens[1].trim('"') + "," + tokens[2].trim('"'), // combine first and last name
                idNum = tokens[3].toInt(),
                attendance = tokens[4],
                status = tokens[5]
            )
        }.toList()
}

// data class for student attendance
data class Attendance(
    val classCode: String,
    val name: String,
    val idNum: Int,
    val attendance: String,
    val status: String
)
