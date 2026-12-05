
package com.example.quizzy.ui.screens

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object QuizDataUploader {

    private data class SeedQuestion(
        val question: String,
        val options: List<String>,
        val correctAnswer: Int
    )

    fun uploadQuizData(
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {

        // Check whether the user is authenticated
        if (FirebaseAuth.getInstance().currentUser == null) {
            onFailure(
                IllegalStateException("Please sign in first.")
            )
            return
        }

        val db = FirebaseFirestore.getInstance()

        // Create a single batch for all documents
        val batch = db.batch()

        // ------------------------------------
        // QUIZ CATEGORIES
        // ------------------------------------

        val categories = listOf(
            Triple("programming", "Programming", 1),
            Triple("data_structures", "Data Structures", 2),
            Triple("algorithms", "Algorithms", 3),
            Triple("databases", "Databases", 4),
            Triple("networking", "Networking", 5)
        )

        categories.forEach { category ->

            val document = db.collection("categories")
                .document(category.first)

            batch.set(
                document,
                mapOf(
                    "name" to category.second,
                    "order" to category.third
                )
            )
        }

        // ------------------------------------
        // PROGRAMMING QUESTIONS
        // ------------------------------------

        val programming = listOf(

            SeedQuestion(
                "Which keyword is used to define a function in Python?",
                listOf("def", "function", "fun", "define"),
                0
            ),

            SeedQuestion(
                "Which data type represents True or False?",
                listOf("String", "Integer", "Boolean", "Float"),
                2
            ),

            SeedQuestion(
                "Which symbol is used for a single-line comment in Python?",
                listOf("//", "#", "/*", "--"),
                1
            ),

            SeedQuestion(
                "Which loop is commonly used to iterate over a sequence in Python?",
                listOf("switch", "repeat", "select", "for"),
                3
            ),

            SeedQuestion(
                "What is the output of 5 + 3 * 2?",
                listOf("16", "11", "13", "10"),
                1
            ),

            SeedQuestion(
                "Which Python function returns the length of a list?",
                listOf("size()", "length()", "len()", "countAll()"),
                2
            ),

            SeedQuestion(
                "What is encapsulation in object-oriented programming?",
                listOf(
                    "Bundling data and methods together",
                    "Deleting variables",
                    "Repeating a loop",
                    "Sorting an array"
                ),
                0
            ),

            SeedQuestion(
                "Which keyword is used to create a class in Python?",
                listOf("object", "struct", "define", "class"),
                3
            ),

            SeedQuestion(
                "Which operator checks equality in Python?",
                listOf("=", "==", "!=", ">="),
                1
            ),

            SeedQuestion(
                "What is inheritance in object-oriented programming?",
                listOf(
                    "Removing all methods",
                    "Creating a database",
                    "Acquiring properties and methods from another class",
                    "Executing a loop"
                ),
                2
            )
        )

        // ------------------------------------
        // DATA STRUCTURES QUESTIONS
        // ------------------------------------

        val dataStructures = listOf(

            SeedQuestion(
                "Which data structure follows the LIFO principle?",
                listOf("Queue", "Stack", "Tree", "Graph"),
                1
            ),

            SeedQuestion(
                "Which data structure follows the FIFO principle?",
                listOf("Stack", "Tree", "Queue", "Graph"),
                2
            ),

            SeedQuestion(
                "What is the index of the first element in a Python list?",
                listOf("0", "1", "-1", "2"),
                0
            ),

            SeedQuestion(
                "What does a node in a singly linked list contain?",
                listOf(
                    "Only an index",
                    "Only a previous reference",
                    "Only a number",
                    "Data and a reference to the next node"
                ),
                3
            ),

            SeedQuestion(
                "How many children can a binary tree node have at most?",
                listOf("1", "3", "2", "4"),
                2
            ),

            SeedQuestion(
                "Which data structure stores key-value pairs?",
                listOf("Dictionary", "Stack", "Queue", "Array"),
                0
            ),

            SeedQuestion(
                "Which operation adds an element to a stack?",
                listOf("Pop", "Push", "Dequeue", "Search"),
                1
            ),

            SeedQuestion(
                "Which operation removes an element from the front of a queue?",
                listOf("Push", "Peek", "Enqueue", "Dequeue"),
                3
            ),

            SeedQuestion(
                "Which data structure represents vertices and edges?",
                listOf("Stack", "Queue", "Graph", "Array"),
                2
            ),

            SeedQuestion(
                "Which data structure stores unique elements?",
                listOf("Set", "List", "Queue", "Stack"),
                0
            )
        )

        // ------------------------------------
        // ALGORITHMS QUESTIONS
        // ------------------------------------

        val algorithms = listOf(

            SeedQuestion(
                "What is the worst-case time complexity of linear search?",
                listOf("O(1)", "O(log n)", "O(n)", "O(n²)"),
                2
            ),

            SeedQuestion(
                "What is required for standard binary search on an array?",
                listOf(
                    "Sorted data",
                    "Random data",
                    "Duplicate elements",
                    "Negative numbers"
                ),
                0
            ),

            SeedQuestion(
                "Which sorting algorithm repeatedly compares adjacent elements?",
                listOf(
                    "Merge Sort",
                    "Quick Sort",
                    "Heap Sort",
                    "Bubble Sort"
                ),
                3
            ),

            SeedQuestion(
                "What is the worst-case time complexity of binary search on a sorted array?",
                listOf("O(n)", "O(log n)", "O(n²)", "O(2ⁿ)"),
                1
            ),

            SeedQuestion(
                "Which algorithm uses the divide-and-conquer approach?",
                listOf(
                    "Linear Search",
                    "Bubble Sort",
                    "Merge Sort",
                    "Insertion Sort"
                ),
                2
            ),

            SeedQuestion(
                "What does recursion mean?",
                listOf(
                    "A function calling itself",
                    "Creating a database",
                    "Deleting an array",
                    "Executing code only once"
                ),
                0
            ),

            SeedQuestion(
                "Which notation describes an asymptotic upper bound on algorithm growth?",
                listOf(
                    "SQL notation",
                    "HTML notation",
                    "Binary notation",
                    "Big O notation"
                ),
                3
            ),

            SeedQuestion(
                "Which algorithm finds shortest paths from a source in a graph with non-negative edge weights?",
                listOf(
                    "Bubble Sort",
                    "Dijkstra's algorithm",
                    "Linear Search",
                    "Selection Sort"
                ),
                1
            ),

            SeedQuestion(
                "Which data structure is commonly used in breadth-first search?",
                listOf("Stack", "Array", "Queue", "Set"),
                2
            ),

            SeedQuestion(
                "What is the worst-case time complexity of standard Bubble Sort?",
                listOf("O(n²)", "O(1)", "O(log n)", "O(n log n)"),
                0
            )
        )

        // ------------------------------------
        // DATABASE QUESTIONS
        // ------------------------------------

        val databases = listOf(

            SeedQuestion(
                "What does SQL stand for?",
                listOf(
                    "Simple Query Language",
                    "Structured Query Language",
                    "System Question Language",
                    "Standard Queue Logic"
                ),
                1
            ),

            SeedQuestion(
                "Which SQL command retrieves data from a table?",
                listOf("INSERT", "DELETE", "UPDATE", "SELECT"),
                3
            ),

            SeedQuestion(
                "What is the purpose of a primary key?",
                listOf(
                    "Uniquely identify each record",
                    "Delete all records",
                    "Sort every table",
                    "Create duplicate records"
                ),
                0
            ),

            SeedQuestion(
                "Which SQL command adds a new record?",
                listOf("SELECT", "DROP", "INSERT", "ALTER"),
                2
            ),

            SeedQuestion(
                "Which SQL clause filters individual rows based on a condition?",
                listOf("ORDER BY", "WHERE", "GROUP BY", "SELECT"),
                1
            ),

            SeedQuestion(
                "Which type of database is Cloud Firestore?",
                listOf(
                    "Relational database",
                    "Spreadsheet",
                    "File system",
                    "NoSQL document database"
                ),
                3
            ),

            SeedQuestion(
                "Which SQL command modifies existing records?",
                listOf("UPDATE", "SELECT", "CREATE", "DROP"),
                0
            ),

            SeedQuestion(
                "What is a foreign key used for?",
                listOf(
                    "Encrypting passwords",
                    "Deleting databases",
                    "Referencing a key in another or the same table",
                    "Creating duplicate rows"
                ),
                2
            ),

            SeedQuestion(
                "Which SQL function counts rows when used as COUNT(*)?",
                listOf("SUM()", "COUNT()", "AVG()", "MAX()"),
                1
            ),

            SeedQuestion(
                "What is a common purpose of database normalisation?",
                listOf(
                    "Increase duplicate data",
                    "Delete all relationships",
                    "Remove every primary key",
                    "Reduce data redundancy"
                ),
                3
            )
        )

        // ------------------------------------
        // NETWORKING QUESTIONS
        // ------------------------------------

        val networking = listOf(

            SeedQuestion(
                "What does IP stand for?",
                listOf(
                    "Internet Protocol",
                    "Internal Process",
                    "Information Program",
                    "Internet Package"
                ),
                0
            ),

            SeedQuestion(
                "Which protocol provides encrypted web communication?",
                listOf("FTP", "HTTP", "HTTPS", "SMTP"),
                2
            ),

            SeedQuestion(
                "What does DNS primarily do?",
                listOf(
                    "Stores passwords",
                    "Resolves domain names to IP addresses",
                    "Creates applications",
                    "Compresses files"
                ),
                1
            ),

            SeedQuestion(
                "Which device forwards packets between different networks?",
                listOf("Keyboard", "Monitor", "Printer", "Router"),
                3
            ),

            SeedQuestion(
                "What does LAN stand for?",
                listOf(
                    "Large Access Network",
                    "Logical Address Node",
                    "Local Area Network",
                    "Long Area Network"
                ),
                2
            ),

            SeedQuestion(
                "Which transport protocol provides reliable, ordered delivery?",
                listOf("TCP", "UDP", "HTTP", "DNS"),
                0
            ),

            SeedQuestion(
                "What is the default port number for HTTPS?",
                listOf("21", "80", "25", "443"),
                3
            ),

            SeedQuestion(
                "What is the main purpose of a firewall?",
                listOf(
                    "Increase screen brightness",
                    "Filter network traffic",
                    "Compile source code",
                    "Create databases"
                ),
                1
            ),

            SeedQuestion(
                "How many layers are in the OSI model?",
                listOf("4", "5", "7", "10"),
                2
            ),

            SeedQuestion(
                "What does DHCP commonly provide?",
                listOf(
                    "Automatic IP address configuration",
                    "Database encryption",
                    "File compression",
                    "Web page design"
                ),
                0
            )
        )

        // ------------------------------------
        // GROUP QUESTIONS BY CATEGORY
        // ------------------------------------

        val allQuestions = mapOf(
            "programming" to programming,
            "data_structures" to dataStructures,
            "algorithms" to algorithms,
            "databases" to databases,
            "networking" to networking
        )

        // ------------------------------------
        // ADD QUESTIONS TO FIRESTORE BATCH
        // ------------------------------------

        allQuestions.forEach { (categoryId, questions) ->

            questions.forEachIndexed { index, question ->

                val documentId = "${categoryId}_${index + 1}"

                val document = db.collection("questions")
                    .document(documentId)

                batch.set(
                    document,
                    mapOf(
                        "categoryId" to categoryId,
                        "question" to question.question,
                        "options" to question.options,
                        "correctAnswer" to question.correctAnswer,
                        "order" to index + 1
                    )
                )
            }
        }

        // ------------------------------------
        // UPLOAD ALL DOCUMENTS
        // ------------------------------------

        batch.commit()

            .addOnSuccessListener {

                Log.d(
                    "QuizDataUploader",
                    "Successfully uploaded 5 categories and 50 questions."
                )

                onSuccess()
            }

            .addOnFailureListener { exception ->

                Log.e(
                    "QuizDataUploader",
                    "Upload failed.",
                    exception
                )

                onFailure(exception)
            }
    }
}
