## parallel-joke-fetcher

This is a small Kotlin console app that **races three joke APIs in parallel** and prints whichever joke arrives first.

Along the way it shows:

- **async/await style** concurrency with coroutines
- **structured concurrency** via `coroutineScope`
- **cancellation** of the "losing" requests
- **timeouts** with `withTimeout`
- **dispatcher usage** (`Dispatchers.IO` for network calls)
- **error handling & retries**
- **HTTP calls with Ktor client**

---

### What’s in here?

- **`settings.gradle.kts`** – declares the `app` module
- **`app/build.gradle.kts`** – dependencies (Ktor, coroutines) and app configuration
- **`Joke.kt`** – tiny `Joke` data class
- **`JokeProviders.kt`** – three HTTP-based joke providers (one per API)
- **`JokeFetcher.kt`** – the coroutine "race" with timeout, cancellation, and retry
- **`Main.kt`** – starts the race and prints the winner + timing

---

### Joke APIs

We hit three real public joke APIs:

- **Official Joke API** – `https://official-joke-api.appspot.com/random_joke`
- **JokeAPI (Programming)** – `https://v2.jokeapi.dev/joke/Programming?type=single`
- **Chuck Norris API** – `https://api.chucknorris.io/jokes/random`

Each provider:

- runs on **`Dispatchers.IO`**
- adds a small random delay (50–200 ms) so they don’t all finish at exactly the same time
- uses **Ktor client** to fetch JSON
- parses the JSON into a simple `Joke(text: String)`
- throws on HTTP / parsing errors so upstream code can decide what to do

---

### How the race works (plain English)

Inside `JokeFetcher.kt`:

- We start three coroutines at the same time, one per provider.
- Each coroutine tries to fetch a joke and reports back through a `Channel`.
- As soon as the **first successful** result comes in, we:
  - remember which provider won,
  - **cancel** the two slower coroutines,
  - and return that joke.
- The whole thing is wrapped in `withTimeout(1500)` so we never wait more than 1.5 seconds.
- If everything fails, we **retry the whole race once** before giving up.

---

### How to Run

From the project root (`parallel-joke-fetcher/`):

```bash
./gradlew :app:run
```

Gradle will:

- download Kotlin, coroutines, and Ktor
- compile the `app` module
- run `parallel.jokefetcher.MainKt`

You can also import the project into IntelliJ IDEA / Android Studio and run `Main.kt` directly.

---

### Example output

You might see something like:

```text
Winner: JokeAPI 🎉
Joke: To understand recursion, you must first understand recursion.
Total time taken: 312 ms
```

Because of the random delay and real network calls, **the winner and timing will change between runs**.

If all providers fail even after the retry, an exception will be printed.  
In a real app you’d more likely call `fetchFastestJokeSafe()` and handle the `Result` yourself instead of letting it throw.


