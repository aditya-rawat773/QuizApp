# Quiz App

Timed quiz application for students built with **Jetpack Compose** and **Clean Architecture**.

## Features
- **Timed Questions**: 10-second timer per question.
- **Offline Support**: Caches questions locally using Room; works without internet.
- **Resumable**: Quiz state survives screen rotation.

## Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose (Material3)
- **Architecture**: MVI + Clean Architecture (Domain/Data/UI layers)
- **Dependency Injection**: Hilt
- **Persistence**: Room Database
- **Networking**: Retrofit
- **Concurrency**: Coroutines & Flow


## Screenshots
<p align="center">
  <img src="screenshots/start_screen.png" width="200" />
  <img src="screenshots/active_quiz_1.png" width="200" />
  <img src="screenshots/active_quiz_2.png" width="200" />
  <img src="screenshots/result_screen.png" width="200" />
</p>
