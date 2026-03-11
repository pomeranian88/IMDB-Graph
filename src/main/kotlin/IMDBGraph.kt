import kotlin.collections.emptyList
import java.io.File

class IMDBGraph {

    /***************** Constructor (plus helper method) *****************/

    // Our graph is represented by a pair of maps
    val performersToMovies = HashMap<String, MutableList<String>>()
    val moviesToPerformers = HashMap<String, MutableList<String>>()

    // These two maps just connect performer ID to name and movie ID to name; it
    // might make playing around with the data more pleasant to have access to them
    val movieIdsToTitles = HashMap<String, String>()
    val performerIdsToNames = HashMap<String, String>()

    // In the constructor, read in all of the data from the .tsv files
    init {
        // Read in performer IDs and names
        var reader = File("src/main/resources/performer-names.tsv").bufferedReader()
        while (reader.ready()) {
            val (nameid, name) = reader.readLine().split("\t")
            performerIdsToNames[nameid] = name
        }
        reader.close()

        // Read in titles
        println("Reading titles")
        reader = File("src/main/resources/movie-titles.tsv").bufferedReader()
        while (reader.ready()) {
            val (titleid, title) = reader.readLine().split("\t")
            movieIdsToTitles[titleid] = title
        }
        reader.close()

        // Read in actual performances (a performer appearing in a movie)
        reader = File("src/main/resources/performances.tsv").bufferedReader()
        while (reader.ready()) {
            val (titleid, nameid) = reader.readLine().split("\t")
            addEntry(nameid, titleid)
        }
        reader.close()
    }

    /* This function adds a performer ID and a movie title ID to both maps. */
    fun addEntry(performerId: String, movieId: String) {
        var titles = performersToMovies[performerId]
        if (titles == null) {
            titles = mutableListOf<String>()
            performersToMovies[performerId] = titles
        }
        titles.add(movieId)

        var names = moviesToPerformers[movieId]
        if (names == null) {
            names = mutableListOf()
            moviesToPerformers[movieId] = names
        }
        names.add(performerId)
    }
    
    /***************** Part A: Find connected performers *****************/

    /*  This function returns a list of all performers that are at and up to 
        a certain specified depth, maxDistance, from the performer at performerId.

        For example, if the starting performer is Catherine Keener, and the specified
        max depth is 2, we will return a list containing all performers that have acted 
        in a movie with Catherine Keener, and all performers that have acted in a movie
        with all of those performers.
        
        If a person appears multiple time (i.e. if a person appears in a movie with Keener,
        and also in a movie with one of Keener's depth 1 co-performers), they only appear
        once in the list at their minimum depth from Keener.
     */
    fun connectedPerformers(performerId: String, maxDistance: Int): Set<String> {

        val visited: MutableSet<String> = mutableSetOf()            // Set to contain all previous visited performers. Set b/c O(1) runtime for searching
        val queue: ArrayDeque<Pair<String, Int>> = ArrayDeque()     // Queue of Pairs to keep track of depth of performers when moving down.
        val totalPerformers: MutableSet<String> = mutableSetOf()    // Final set of performers to contain every unique performer we see as we go along.
        var parentPerformer: Pair<String, Int>                      // Current performer variable, contains performer & its depth.

        // Add the first thing to the queue, soon to be popped off.
        visited.add(performerId)
        queue.addLast(Pair(performerId, 0))

        // While we still have children to loop through...
        while(queue.size>0){

            // Remove the first performer & its depth from the queue. Save it, so we can iterate through all its children, and then its siblings' children, so BFS happens.
            parentPerformer = queue.removeFirst()

            if(parentPerformer.second == maxDistance){  // if anything within the queue has max depth, everything past it will, so we're
                continue                                // at the end -- just run through deleting until queue is empty
            }

            // The theory behind this is to look through all movies a performer has acted in, and then all performers for those movies,
            // and basically disregard all the movies -- we only care about actors and their depths.
            for(movie in performersToMovies[parentPerformer.first]!!){
                for(performer in moviesToPerformers[movie]!!){

                    // Add all the children to the totalPerformers set for the end, and also all the children + their depth to the queue.
                    // All siblings underneath a certain parent performer will be next to each other in the queue.
                    if(visited.contains(performer)==false){
                        visited.add(performer)              // we have visited this person in general, don't mark them again
                        totalPerformers.add(performer)      // we have visited this person for the first time, and must return them in the end
                        queue.addLast(Pair(performer, parentPerformer.second + 1))  // add them to the queue, & let's later loop through their children
                    }
                }
            }
        }
        
        return totalPerformers
    }
    
    /***************** Part B: Find a path between performers *****************/

    /* This data class represents a performer-movie pair. */
    data class Connection(val performerId: String, val movieId: String)

    /* This function returns a list of connections from the startPerformer to
       the endPerformer.

       For example, consider a possible shortest path from Jack Nicholson to
       Elizabeth Olsen:

       nm0000197 Jack Nicholson
         tt0082934 The Postman Always Rings Twice
       nm0001448 Jessica Lange
         tt0409379 In Secret
       nm0647634 Elizabeth Olsen

       If this function were called with nm0000197 and nm0647634, the return value
       could be this list of Connections:
       [Connection(nm0000197, tt0082934), Connection(nm0001448, tt0409379)]

       (It is possible the code might find a different set of connections between
       the two performers, but the length must be the same as the above, as the
       above is a shortest path.)

       The endPerformer is not included in the connections returned.

       If there is no connection between the two, return an empty list.
     */
    fun shortestPath(startPerformer: String, endPerformer: String): List<Connection> {
        val visited: MutableSet<String> = mutableSetOf()    // Set to contain all previous visited performers. Set b/c O(1) runtime for searching
        val queue: ArrayDeque<String> = ArrayDeque()        // Queue of strings to keep track of all performers to search through. Depth not needed.
        val totalLinksMap: MutableMap<String, Connection> = mutableMapOf()  // Map that keeps track of the path from a certain performer back up.
                                                                            // String = performer; Pair: .first = performer two above, .second = movie one above
        val formattedLinks: MutableList<Connection> = mutableListOf()       // List of final path of Connections to return.

        var parent: String = ""         // Current performer variable.

        // Add the first performer to the queue, soon to be popped off
        visited.add(startPerformer) 
        queue.addLast(startPerformer)
        
        // While we still have children to loop through... or the endPerformer hasn't been found...
        while(queue.size>0){
            parent = queue.removeFirst()

            // If we find the person, evacuate BFS, end! Then, parent will equal the endPerformer, and we can find path back up.
            if(parent == endPerformer){
                break
            }

            // Special case: if the performer hasn't acted in any movies, return empty list (one case w/in GraphTest.kt involves this)
            if(performersToMovies[parent]==null){return formattedLinks}

            // The theory behind this is to look through all movies a performer has acted in, and then all performers for those movies,
            // and basically disregard all the movies -- we only care about actors and their parent performers/movies.
            for(movie in performersToMovies[parent]!!){
                for(performer in moviesToPerformers[movie]!!){
                    // Here: performer = current child, 
                    //       movie = the movie that links it to its parent,
                    //       and parent = the parent that was also in that movie.

                    // Using this, we can encode into the map a key-value pair, where the key is the child, and the value is a
                    // Connection between its parent performer and its parent movie. This will used to backtrack up a path later.
                    if(visited.contains(performer)==false){
                        visited.add(performer)
                        totalLinksMap[performer] = Connection(parent, movie)
                        queue.addLast(performer)
                    }
                }
            }
        }

        // We're now outside the loop, meaning endPerformer is saved in parent, and either 1. something went wrong and they don't have
        // a path up OR 2. they do have a path up, and we will return it.

        // 1. something went wrong, there's no path up, return an empty list.
        if(totalLinksMap[parent]==null){return formattedLinks}

        // 2. now we know there is a path up, so we link up through the map, linking through key value pairs associated with performers,
        //    and adding them to that final list, until we end up back at the start performer. Then return that final list yo.
        while(parent != startPerformer){
            formattedLinks.add(0, totalLinksMap[parent]!!)
            parent = totalLinksMap[parent]!!.performerId
        }

        return formattedLinks
    }
}
