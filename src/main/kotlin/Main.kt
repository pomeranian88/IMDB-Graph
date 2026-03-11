/* 
    Author: Zev Thompson

    Collab statement: I brainstormed through the queue usage on the first function with Ian, and coded the whole first part myself,
                        getting the base logic for first function from the Kotlin implementation for BFS that was once linked to us, 
                        made by Dave Musicant. I brainstormed through queue & Triple usage for the second function by myself, then 
                        honed it with Ian and coded it all myself. I explained a whole lot of the logic for the second function to
                        Sadie, Ben, Drew, and Seraphina while I was coding it, explaining queue usage to them on the whiteboard.
    
    Reflection: This project was super satisfying to do, as it was basically just pseudocoding it out and then translating that code
                straight into real code, without too much debugging beyond syntactical errors. I thought I hit on a really good idea
                with Queue and Map usage, and was quite satisfied to see it work and to explain it out on the whiteboard -- felt like 
                a culmination of a lot of what we've learned in Data Structures being tied together.
                Overall this project probably took around 4 hours, 1.5 hours coding and 2.5 thinking passively & explaining.
    
 */

import java.io.File

fun main() {

    // Names are not unique, so maintain a list of names for each id
    val performerNamesToIds = mutableMapOf<String, MutableList<String>>()
    val graph = IMDBGraph()

    // Read in names
    println("Reading names")
    var reader = File("src/main/resources/performer-names.tsv").bufferedReader()
    var rowNum = 0
    while (reader.ready()) {
        val (nameid, name) = reader.readLine().split("\t")
        var ids = performerNamesToIds.getOrDefault(name, mutableListOf<String>())
        ids.add(nameid)
        performerNamesToIds[name] = ids
        if (++rowNum % 100000 == 0) {
            print("$rowNum...")
        }
    }
    println()
    reader.close()

    while (true) {
        print("Start [or type 'quit']? ")
        val startPerformer = readln()
        if (startPerformer=="quit") {
            break
        }

        print("End? ")
        val endPerformer = readln()
        val startPerformerIds = performerNamesToIds[startPerformer]
        if (startPerformerIds == null) {
            println("Start performer not in data. Try again.")
            continue
        }
        val endPerformerIds = performerNamesToIds[endPerformer]
        if (endPerformerIds == null) {
            println("End performer not in data. Try again.")
            continue
        }
        val results = graph.shortestPath(startPerformerIds[0],
                                         endPerformerIds[0])

        if (results.size > 0) {
            results.forEach { connection ->
                println(connection.performerId + " " + graph.performerIdsToNames[connection.performerId])
                println("    " + connection.movieId + " " + graph.movieIdsToTitles[connection.movieId])
            }
            println("" + performerNamesToIds[endPerformer]!![0] + " " + endPerformer)
        } else {
            println("No connections found.")
        }
    }
}
