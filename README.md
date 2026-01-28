# Task Management App

An Android task management application built with Kotlin, featuring modern Android development practices.

## Features

- Create and manage tasks
- Task list with detailed view
- Location-based task management
- Clean architecture with MVVM pattern
- Dependency injection with Hilt/Dagger
- Network API integration

## Tech Stack

- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **UI**: Android Views with Navigation Component
- **Dependency Injection**: Hilt/Dagger
- **Networking**: Retrofit
- **Build System**: Gradle with Kotlin DSL

## Project Structure

```
app/src/main/java/com/example/taskappsfornexus/
├── data/
│   ├── api/          # API services and interceptors
│   ├── model/        # Data models
│   └── repository/   # Repository pattern implementation
├── di/               # Dependency injection modules
├── ui/               # UI components (Activities, Fragments, ViewModels)
│   ├── createtask/   # Create task feature
│   ├── main/         # Main activity
│   ├── taskdetail/   # Task detail view
│   └── tasklist/     # Task list feature
└── utils/            # Utility classes
```

## Getting Started

1. Clone the repository
2. Open the project in Android Studio
3. Sync the project with Gradle files
4. Run the app on an emulator or physical device

## Requirements

- Android Studio Arctic Fox or later
- Android SDK 21+
- Kotlin 1.8+

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## License

This project is open source and available under the [MIT License](LICENSE).