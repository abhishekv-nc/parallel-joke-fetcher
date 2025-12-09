package parallel.jokefetcher

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.coroutineContext
import parallel.jokefetcher.model.Joke
import parallel.jokefetcher.providers.fetchFromChuckNorrisApi
import parallel.jokefetcher.providers.fetchFromJokeApi
import parallel.jokefetcher.providers.fetchFromOfficialJokeApi

/**
 * Holds the name of the last provider that won the race.
 * This is updated by [fetchFastestJoke] and read from `Main.kt`
 * to produce a human-friendly log line.
 */
@Volatile
var lastWinnerProvider: String? = null
    private set

private data class JokeRaceResult(
    val providerName: String,
    val joke: Joke
)

/**
 * Runs a single race between all three providers.
 *
 * Uses structured concurrency: every provider runs as a child coroutine
 * inside a parent [coroutineScope]. Results (including failures) are
 * funneled through a [Channel] so we can pick the first success and
 * cancel the losers immediately.
 */
private suspend fun raceOnce(): JokeRaceResult = coroutineScope {
    val resultChannel = Channel<Result<JokeRaceResult>>(capacity = 3)

    val providers: List<Pair<String, suspend () -> Joke>> = listOf(
        "Official Joke API" to ::fetchFromOfficialJokeApi,
        "JokeAPI" to ::fetchFromJokeApi,
        "Chuck Norris API" to ::fetchFromChuckNorrisApi
    )

    // Launch each provider in parallel.
    for ((name, fetcher) in providers) {
        launch {
            try {
                val joke = fetcher()
                resultChannel.send(Result.success(JokeRaceResult(name, joke)))
            } catch (t: Throwable) {
                // Propagate failures as Result.failure so we can decide
                // what to do based on all providers, not just the first exception.
                resultChannel.send(Result.failure(t))
            }
        }
    }

    var lastError: Throwable? = null

    repeat(providers.size) {
        val result = resultChannel.receive()

        if (result.isSuccess) {
            val raceResult = result.getOrThrow()
            // Cancel all still-running children: we got our winner.
            coroutineContext.cancelChildren()
            return@coroutineScope raceResult
        } else {
            lastError = result.exceptionOrNull()
        }
    }

    throw lastError ?: IllegalStateException("All providers failed, but no error was captured.")
}

/**
 * Fetches the fastest joke by racing all providers in parallel.
 *
 * - Uses [withTimeout] to cap execution time at 1500 ms.
 * - If all providers fail, retries the whole race once before giving up.
 * - Updates [lastWinnerProvider] when a provider wins.
 */
suspend fun fetchFastestJoke(): Joke {
    var lastError: Throwable? = null

    repeat(2) {
        try {
            val result = withTimeout(1500L) {
                raceOnce()
            }
            lastWinnerProvider = result.providerName
            return result.joke
        } catch (e: TimeoutCancellationException) {
            // Timeout: record and retry once more if we still have attempts left.
            lastError = e
        } catch (e: CancellationException) {
            // Propagate cooperative cancellation from the outside.
            throw e
        } catch (e: Throwable) {
            // Any other failure — record and potentially retry.
            lastError = e
        }
    }

    throw lastError ?: IllegalStateException("Failed to fetch a joke after retries.")
}



