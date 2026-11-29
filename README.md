<p align="center">
  <img src="docs/readme/project-art.webp" alt="Open notebook showing an original thought beside an AI revision" width="220">
</p>

<h1 align="center">Thought Canvas for Android</h1>

<p align="center"><strong>Keep the original thought beside each AI revision so the writer can see exactly what changed.</strong></p>

A native Kotlin and Jetpack Compose prototype that stores original notes, AI suggestions, and note versions separately. Room handles local persistence. A Gemini integration supplies suggestions and WorkManager schedules background refresh.

## Read the Android implementation

The [domain repository](app/src/main/java/com/factory/geminithoughtnotes/domain/repository/NoteRepository.kt) defines the note operations. The [view model](app/src/main/java/com/factory/geminithoughtnotes/ui/NoteViewModel.kt) drives the list and editor, and [Room](app/src/main/java/com/factory/geminithoughtnotes/data/local/AppDatabase.kt) stores notes and their history.

## Build a local development copy

Open the repository in Android Studio and sync the Gradle project. [The app build configuration](app/build.gradle.kts) reads `GEMINI_API_KEY` from a local, untracked `local.properties` file. Use a restricted development key and keep release readiness tied to the [release checklist](RELEASE_CHECKLIST.md).

## Author

[Suraj Kumar](https://github.com/Suraj-creation) maintains the Android app repository. See [the license](LICENSE) and the original Android and Google library attributions.

## License

See the [repository license](LICENSE).
