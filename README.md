# PokeDex - Android Pokemon Collection App

PokeDex is an Android application developed as a school project. It allows users to maintain a personal Pokemon collection with local persistence, filtering, detail views, and image selection.

## Features

- Create and edit Pokemon records
- Store level, gender, type, region, notes, and status
- Mark entries as favorites or legendary
- Search and filter the collection
- View recent and random entries
- Persist data locally with Room
- Select images from the device

## Technology

- Kotlin
- Jetpack Compose
- Navigation Compose
- Room database
- Lifecycle ViewModel
- Coil image loading
- Material 3 theming

## Getting Started

1. Open the repository in Android Studio.
2. Allow Gradle to synchronize the project.
3. Select an emulator or connected Android device.
4. Build and run the `app` module.

## Project Structure

```text
app/src/main/java/com/example/pokedex/
├── data/
├── ui/
│   ├── components/
│   ├── screens/
│   └── theme/
└── viewmodel/
```
