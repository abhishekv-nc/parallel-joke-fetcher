package parallel.jokefetcher.providers

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import parallel.jokefetcher.model.Joke
import kotlin.random.Random

/**
 * Shared HTTP client for all joke providers.
 *
 * In a real application this should be closed when the process shuts down,
 * but for this small sample we keep a single global instance.
 */
val httpClient: HttpClient = HttpClient(CIO)

private val json = Json {
    ignoreUnknownKeys = true
}

/**
 * Fetches a joke from the "Official Joke API".
 *
 * API: https://official-joke-api.appspot.com/random_joke
 */
suspend fun fetchFromOfficialJokeApi(): Joke = withContext(Dispatchers.IO) {
    // Small random delay (50–200 ms) to simulate network variance
    delay(Random.nextLong(from = 50L, until = 201L))

    val responseText = httpClient.get("https://official-joke-api.appspot.com/random_joke").bodyAsText()

    // Example payload:
    // { "setup": "Setup text", "punchline": "Punchline text", ... }
    val root = json.parseToJsonElement(responseText).jsonObject
    val setup = root["setup"]?.jsonPrimitive?.content
        ?: throw IllegalStateException("Missing 'setup' field in Official Joke API response")
    val punchline = root["punchline"]?.jsonPrimitive?.content
        ?: throw IllegalStateException("Missing 'punchline' field in Official Joke API response")

    Joke(text = "$setup — $punchline")
}

/**
 * Fetches a programming joke from "JokeAPI".
 *
 * API: https://v2.jokeapi.dev/joke/Programming?type=single
 */
suspend fun fetchFromJokeApi(): Joke = withContext(Dispatchers.IO) {
    // Small random delay (50–200 ms) to simulate network variance
    delay(Random.nextLong(from = 50L, until = 201L))

    val responseText =
        httpClient.get("https://v2.jokeapi.dev/joke/Programming?type=single").bodyAsText()

    // Example payload:
    // { "joke": "To understand recursion, you must first understand recursion.", ... }
    val root = json.parseToJsonElement(responseText).jsonObject
    val joke = root["joke"]?.jsonPrimitive?.content
        ?: throw IllegalStateException("Missing 'joke' field in JokeAPI response")

    Joke(text = joke)
}

/**
 * Fetches a joke from the "Chuck Norris" API.
 *
 * API: https://api.chucknorris.io/jokes/random
 */
suspend fun fetchFromChuckNorrisApi(): Joke = withContext(Dispatchers.IO) {
    // Small random delay (50–200 ms) to simulate network variance
    delay(Random.nextLong(from = 50L, until = 201L))

    val responseText = httpClient.get("https://api.chucknorris.io/jokes/random").bodyAsText()

    // Example payload:
    // { "value": "Chuck Norris joke text", ... }
    val root = json.parseToJsonElement(responseText).jsonObject
    val joke = root["value"]?.jsonPrimitive?.content
        ?: throw IllegalStateException("Missing 'value' field in Chuck Norris API response")

    Joke(text = joke)
}


