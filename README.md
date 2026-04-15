<<<<<<< HEAD
# chat-app
=======
# 💬 Chat App

A multi-user chat application built with **JavaFX** and **Maven**, featuring a **TCP Socket Server** and a **SQLite** database for persistent message storage.

## ✨ Features

- **Multi-user Support**: Connect multiple clients to a single server.
- **SQL Database**: Stores chat history using SQLite.
- **Modern UI**: Styled with CSS and JavaFX animations.
- **Real-time Communication**: Low-latency messaging via TCP sockets.

## 🚀 Prerequisites

- **Java 17+** (JDK)
- **Maven 3.9+** (auto-downloaded by `run.ps1` if not present)

## ▶️ How to Run

### Option 1: One-Click Script (Windows PowerShell)

```powershell
.\run.ps1
```

This script will:
1. Download Maven if not found locally
2. Compile the project
3. Start the **Chat Server** in a new window
4. Launch the **Chat Client** GUI

### Option 2: Manual Steps

**1. Compile the project:**
```bash
mvn clean compile
```

**2. Start the server** (in a separate terminal):
```bash
mvn exec:java -Dexec.mainClass=com.chatapp.server.ChatServer
```

**3. Start the client:**
```bash
mvn javafx:run
```

> 💡 You can open multiple client windows to simulate a multi-user chat.

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| Language  | Java 17   |
| GUI       | JavaFX 17 |
| Build     | Maven     |
| Database  | SQLite    |
| Networking| TCP Sockets |

## 📝 License

This project is open source and available under the [MIT License](LICENSE).
>>>>>>> 003d74e (Initial commit: Chat App with JavaFX and SQLite)
