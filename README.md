# Retrofit Lab — Seminar 13

A one-screen Jetpack Compose app that loads five GitHub users and displays user details on tap.

## Open and run

1. Extract the ZIP and open the `RetrofitLab` folder in Android Studio (File → Open).
2. Use Gradle JDK 17 (or Android Studio's compatible embedded JDK) and install Android SDK 35 if prompted.
3. The included bootstrap scripts download Gradle 8.9 from the official distribution server and check its SHA-256 checksum. A standard binary wrapper JAR is not included because the creation environment has no network access. On Windows, run `powershell -NoProfile -ExecutionPolicy Bypass -File gradle\bootstrap.ps1` from this project, or use Android Studio's Gradle settings to select a local Gradle 8.9 installation. To generate a conventional wrapper, run `gradlew.bat wrapper --gradle-version 8.9` after bootstrapping (or `sh gradlew wrapper --gradle-version 8.9` on Linux/macOS). Then sync the project.
4. Select an emulator or device and press Run. Internet is required for live GitHub requests.
5. Run `gradlew.bat testDebugUnitTest assembleDebug` (Windows) or `sh gradlew testDebugUnitTest assembleDebug` (Linux/macOS).

## Requirements checklist

| Item | Implementation / demonstration |
|---|---|
| 1 | Required dependencies in app/build.gradle.kts; INTERNET in manifest |
| 2 | User.kt maps avatar_url and ignores unknown JSON fields; tests cover missing values |
| 3 | GitHubService defines both suspend endpoints |
| 4 | ApiInstance has one lazy Retrofit builder, trailing slash and Gson converter |
| 5 | UsersViewModel owns network calls; StateFlow and LaunchedEffect in UI |
| 6 | per_page=5 and @Path detail request, ID and avatar URL shown |
| 7 | UiState Loading, Success and Error |
| 8 | ApiInstance.createService |
| 9 | BASIC logging in debug; NONE in release |
| 10 | safeApiCall, HTTP/network errors, three failures, Wi-Fi settings and retry recovery |

## How a request travels

```text
The screen asks the ViewModel to load users. The ViewModel calls the
GitHubService interface inside safeApiCall. Retrofit reads @GET and @Query
or @Path and creates the HTTP request. OkHttp sends the request to GitHub
and receives the response. The Gson converter changes the JSON response
body into User objects. The result goes back to the ViewModel, which updates
StateFlow. Compose observes the state and displays the users or error.
For requests with a body, the converter also serializes the body before
OkHttp sends it. Our GET endpoints do not need a request body.
```

## Demo recording checklist (not yet recorded)

Record each required demonstration yourself, maximum 40 seconds per clip. The paths below are placeholders; replace with actual links after recording. Do not claim these experiments have already run.

<details><summary>1. Dependencies and permission</summary>
Show app/build.gradle.kts and AndroidManifest.xml, then successful Gradle sync.
<!-- Add actual demo link here. -->
</details>
<details><summary>2. User serialization</summary>
Show the correct avatar URL by tapping a user. Temporarily change @SerializedName("avatar_url") to @SerializedName("avatarUrll"), rebuild, show null, restore and rebuild. Unknown fields are ignored.
<!-- Add actual demo link here. -->
</details>
<details><summary>3–4. Interface and builder</summary>
Show both suspend functions and the builder. Temporarily use a base URL with a non-slash path, such as https://api.github.com/api (a bare host may be normalized to a slash automatically), observe IllegalArgumentException, then restore the correct URL.
<!-- Add actual demo link here. -->
</details>
<details><summary>5–6. ViewModel and query/path</summary>
Show five logins and tap one to show ID and avatar URL. Temporarily remove INTERNET, run, inspect Logcat, record the actual exception and restore permission. Expected: SecurityException or an IOException with permission-denied cause depending on device/stack; safeApiCall may catch it. Use a debugger exception breakpoint if needed.
<!-- Add actual demo link here. -->
</details>
<details><summary>7–8. UI state and singleton</summary>
Show loading, success and error. Search for Retrofit.Builder in Kotlin source files; one result in production code.
<!-- Add actual demo link here. -->
</details>
<details><summary>9. Logging</summary>
In debug Logcat show GET /users?per_page=5 and status/time. Verify release build has no HTTP interceptor logs.
<!-- Add actual demo link here. -->
</details>
<details><summary>10. Happy path, failure and recovery</summary>
Load five users; tap Test 404 to show HTTP 404 if GitHub returns it. For network demo disable Wi-Fi/mobile data, restart app or refresh from success, observe No network, retry until three total failures. Retry disappears; Open Wi-Fi settings appears. Restore Wi-Fi, return and retry; counter resets and list loads. GitHub rate limits can cause HTTP 403 or 429 instead of 404/200. Keep requests small.
<!-- Add actual demo link here. -->
</details>

## Verification status

Source prepared and inspected only. Android SDK and Gradle are unavailable in the creation environment, so sync, compilation, tests, emulator checks and recordings remain unverified. No private GitHub repository has been created or uploaded. Optional Moshi and authorization logging experiments are not implemented. Review the request-flow explanation and adapt it in your own words after running the app.
