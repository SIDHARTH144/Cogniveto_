# 🧠 Cognivento

**Cognivento** is a rule-based behavioral analysis tool that transforms passive activity tracking into real-time intervention.

Instead of just monitoring user behavior, Cognivento actively detects distractions and enforces corrective actions to improve focus and productivity.

---

## 🚀 Features

### 📱 Real-Time App Detection
Monitors the currently active application using native Android services.

### 🧠 Rule-Based Decision Engine
Classifies apps as productive or distracting using predefined rules.

### ⚡ Focus Mode
Allows users to enable or disable continuous behavioral monitoring.

### 🚨 Multi-Level Intervention System
Applies escalating interventions based on user behavior:
- ⚠️ Warning alert
- 🌫️ Visual overlay (screen disruption)
- 🔒 Lock screen enforcement

### 🔄 Continuous Monitoring
Checks user activity every few seconds to ensure real-time response.

### 🔗 Flutter + Kotlin Integration
Uses Flutter for UI and Kotlin for system-level app detection via platform channels.

---

## 🏗️ Project Structure

cognivento/
│
├── lib/
│   ├── main.dart
│   ├── home.dart
│   ├── native_bridge.dart
│   ├── rule_engine.dart
│   ├── focus_engine.dart
│   ├── lock_screen.dart
│
├── android/
│   └── app/src/main/kotlin/com/example/cognivento/MainActivity.kt
│
├── pubspec.yaml

---

## ⚙️ Tech Stack

- Flutter (Dart) – UI and application logic  
- Kotlin (Android) – App usage detection  
- Platform Channels – Communication bridge  

---

## 📲 Setup Instructions

### 1. Clone the repository

git clone https://github.com/your-username/cognivento.git
cd cognivento

---

### 2. Install dependencies

flutter pub get

---

### 3. Run the app

flutter run

---

## 🔐 Permissions Required

Enable Usage Access Permission:

Settings → Apps → Special App Access → Usage Access → Enable for Cognivento

---

## 🎬 Demo Flow

1. Enable Focus Mode  
2. Open a distracting app (Instagram / YouTube)  
3. System detects usage  
4. Interventions trigger:
   - Warning ⚠️  
   - Overlay 🌫️  
   - Lock screen 🔒  

---

## 🎯 Objective

Cognivento aims to:
- Reduce digital distractions  
- Improve productivity  
- Encourage mindful device usage  

---

## 🏆 Hackathon Value

- Real-time intervention (not just tracking)
- Lightweight rule-based system
- Native + cross-platform integration
- Strong UX impact

---

## 🔮 Future Enhancements

- AI-based behavior prediction  
- Custom rule builder  
- Full app blocking system  
- Gamification and rewards  

---

## 👨‍💻 Author

Developed as part of a hackathon project.

---

## 📄 License

This project is open-source and available under the MIT License.
