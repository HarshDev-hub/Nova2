Nova2 — Speech to Text (STT) Android App

This project was made just to try out real-time speech to text using Deepgram API.
It records your voice, sends it to Deepgram through a WebSocket, and shows the live transcript on screen.

⚙️ Tech Stack

Kotlin + Jetpack Compose

MVVM Architecture

Hilt (Dependency Injection)

Coroutines & Flow

Deepgram WebSocket API

✨ Features

🎙️ Live speech recognition

🧍 Speaker diarization

🕒 Timestamps

▶️ Start / Stop / Clear recording

⚡ Real-time updates in Compose UI

📁 Project Structure
com.neuralbits.nova2/
├── data/
│   ├── audio/        → AudioRecorder  
│   ├── network/      → Deepgram WebSocket client  
│   ├── repository/   → SttRepository  
│   └── model/        → ApiConfig, Models  
├── presentation/
│   ├── ui/           → SttScreen  
│   └── viewmodel/    → SttViewModel  
├── MainActivity.kt  
└── SttApplication.kt

🚀 How to Run

Clone the project and run.
