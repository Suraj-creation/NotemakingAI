# Thought Canvas 🎨

An AI-powered note-taking Android app that transforms your raw thoughts into polished, structured content using Google's Gemini AI.

## ✨ Features

- **Dual Content Model**: Maintain both raw thoughts and AI-polished versions
- **Smart AI Enhancement**: Gemini AI transforms messy notes into structured content
- **Version History**: Track all changes with human vs AI attribution
- **Background Sync**: Automatic note enhancement every 12 hours
- **Smart Tagging**: AI-suggested tags for better organization
- **Action Items**: Automatic extraction of actionable tasks
- **Offline First**: Full functionality without internet connection

## 🏗️ Architecture

Built with modern Android development practices:

- **Clean Architecture** with clear separation of concerns
- **MVVM Pattern** with StateFlow for reactive UI
- **Jetpack Compose** for modern, declarative UI
- **Room Database** for local persistence
- **Retrofit** for API communication
- **WorkManager** for background processing

## 🛠️ Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3
- **Database**: Room (SQLite)
- **Networking**: Retrofit + Moshi
- **Background**: WorkManager
- **Navigation**: Navigation Compose
- **AI Integration**: Google Gemini API

## 📱 Screenshots

[Add screenshots here]

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 26+ (target SDK 34)
- Google Gemini API key

### Setup
1. Clone the repository
```bash
git clone https://github.com/YOUR_USERNAME/GeminiThoughtNotes.git
cd GeminiThoughtNotes
```

2. Add your Gemini API key to `local.properties`:
```properties
GEMINI_API_KEY=your_api_key_here
```

3. Build and run:
```bash
./gradlew assembleDebug
```

## 🏗️ Project Structure

```
app/src/main/java/com/factory/geminithoughtnotes/
├── domain/              # Business logic & entities
│   ├── model/          # Core data models
│   └── repository/     # Repository interfaces
├── data/               # Data layer implementation
│   ├── local/         # Room database
│   ├── remote/        # Gemini API integration
│   └── repository/    # Repository implementations
├── ui/                # Presentation layer
│   ├── screens/       # Compose screens
│   ├── components/    # Reusable UI components
│   ├── navigation/    # Navigation setup
│   └── theme/         # Material Design theme
└── work/              # Background processing
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Google Gemini AI for content enhancement
- Jetpack Compose team for the amazing UI toolkit
- Android community for continuous inspiration

## 📞 Support

If you have any questions or issues, please open an issue on GitHub.

---

Made with ❤️ by [Your Name]