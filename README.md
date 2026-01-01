# 🏥 Medical App With AI

An intelligent Android medical application powered by AI to assist users with health-related queries, symptom analysis, and medical information.

## 📋 Overview

Medical App With AI is a modern Android application built with Kotlin that leverages artificial intelligence to provide users with medical assistance. The app combines a robust Android frontend with a Python-based AI model backend to deliver intelligent health insights.

## ✨ Features

- **AI-Powered Medical Assistance** – Get intelligent responses to health-related queries
- **Symptom Analysis** – Input symptoms and receive AI-driven insights
- **Modern Android Architecture** – Built with clean architecture principles
- **Modular Design** – Feature-based modularization for scalability
- **Dependency Injection** – Powered by Koin for clean and testable code

## 🛠️ Tech Stack

### Android
- **Language:** Kotlin 100%
- **Build System:** Gradle with Kotlin DSL
- **Dependency Injection:** Koin
- **Architecture:** Clean Architecture with modular design

### AI Backend
- **Language:** Python
- **Framework:** TensorFlow / Keras
- **Training Environment:** Google Colab
- **Mobile Deployment:** TensorFlow Lite (.tflite)

## 📁 Project Structure

```
Medical-App-With-AI/
├── app/                    # Main Android application module
├── feature/                # Feature modules (UI & business logic)
├── shared/                 # Shared resources and utilities
├── koin-startup/           # Koin dependency injection setup
├── python_ai_model/        # AI model directory
│   ├── *.ipynb             # Jupyter Notebook (train on Google Colab)
│   ├── *.h5                # TensorFlow trained model
│   └── *.tflite            # TensorFlow Lite model for Android
├── gradle/                 # Gradle wrapper and configuration
├── build.gradle.kts        # Root build configuration
├── settings.gradle.kts     # Project settings
└── gradle.properties       # Gradle properties
```

## 🚀 Getting Started

### Prerequisites

- Android Studio Arctic Fox or later
- JDK 11 or higher
- Google Account (for Google Colab – optional, for model training)
- Android SDK (minimum SDK version as specified in the project)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/nzdeveloper009/Medical-App-With-AI.git
   cd Medical-App-With-AI
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory and open it

3. **Sync Gradle**
   - Android Studio will automatically prompt you to sync Gradle
   - Click "Sync Now" to download dependencies

4. **Train/Update the AI Model** (Optional)
   - Open the `.ipynb` file from `python_ai_model/` in [Google Colab](https://colab.research.google.com/)
   - Run all cells to train the model
   - Download the generated `.tflite` file
   - Place it in the appropriate Android assets folder

5. **Run the Application**
   - Connect an Android device or start an emulator
   - Click the "Run" button in Android Studio

## 🏗️ Architecture

The project follows **Clean Architecture** principles with a modular approach:

- **app** – Main application entry point and navigation
- **feature** – Contains individual feature modules, each with its own UI and business logic
- **shared** – Common utilities, extensions, and shared resources
- **koin-startup** – Centralized dependency injection configuration

## 🤖 AI Integration

The `python_ai_model` directory contains the AI model that powers the intelligent features of the app.

### Model Files

| File | Description |
|------|-------------|
| `.ipynb` | Jupyter Notebook for model training and generation (open in Google Colab) |
| `.h5` | TensorFlow model file (trained model weights) |
| `.tflite` | TensorFlow Lite model optimized for mobile deployment |

### Training the Model

1. Open the `.ipynb` file in [Google Colab](https://colab.research.google.com/)
2. Upload your dataset or connect to your data source
3. Run all cells to train the model
4. The notebook will generate:
   - `.h5` file – Full TensorFlow model
   - `.tflite` file – Converted lightweight model for Android

### Mobile Integration

The `.tflite` file is used directly in the Android app for on-device AI inference, ensuring:
- Fast response times
- Offline capability
- User privacy (data stays on device)

> ⚠️ **Disclaimer:** This app is for informational purposes only and should not be used as a substitute for professional medical advice, diagnosis, or treatment.

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is open source. Please check the repository for license details.

## 👨‍💻 Author

**nzdeveloper009**

- GitHub: [@nzdeveloper009](https://github.com/nzdeveloper009)

## 🙏 Acknowledgments

- Thanks to the open-source community for the amazing libraries and tools
- AI/ML community for medical AI research and resources

---

<p align="center">
  Made with ❤️ for better healthcare accessibility
</p>
