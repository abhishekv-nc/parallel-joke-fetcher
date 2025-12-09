package parallel.jokefetcher

import kotlinx.coroutines.*
import kotlin.system.measureTimeMillis

/**
 * Entry point of the application.
 *
 * Runs a single "race" between three joke providers and prints:
 *  - which provider won
 *  - the joke text
 *  - how long the whole race took
 */
fun main() = runBlocking {
    val elapsed = measureTimeMillis {
        val joke = fetchFastestJoke()

        val winner = lastWinnerProvider ?: "Unknown provider"
        println("Winner: $winner 🎉")
        println("Joke: ${joke.text}")
    }

    println("Total time taken: ${elapsed} ms")
}


