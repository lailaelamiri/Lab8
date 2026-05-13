# Lab 8 — Threads & AsyncTask Android

A beginner Android lab demonstrating background threading with `Thread` + `Handler` and `AsyncTask`.

---

## Demo

<!-- Add your video here after uploading it -->


https://github.com/user-attachments/assets/774a9a32-f5ce-4660-ae88-c441b2d99f47



---

## What this lab covers

- Running background tasks with `new Thread(...).start()`
- Posting results back to the UI thread using `Handler` + `Looper.getMainLooper()`
- Using `AsyncTask` with its full lifecycle: `onPreExecute`, `doInBackground`, `onProgressUpdate`, `onPostExecute`
- Keeping the UI responsive while heavy work runs in the background

---

## Features

| Button | Action | Mechanism |
|--------|--------|-----------|
| Charger image (Thread) | Loads an image after a simulated delay | `Thread` + `Handler.post()` |
| Calcul lourd (AsyncTask) | Runs a heavy calculation with live progress | `AsyncTask` |
| Afficher Toast | Shows a Toast instantly | UI thread (always responsive) |

---

## Project structure

```
app/
├── src/main/
│   ├── java/com/example/labthreadsasynctask/
│   │   └── MainActivity.java
│   └── res/
│       └── layout/
│           └── activity_main.xml
```

---

## How to run

1. Clone the repository
   ```bash
   git clone https://github.com/lailaelamiri/Lab8.git
   ```
2. Open the project in **Android Studio**
3. Run on an emulator or physical device (API 24+)

---

## Key concepts

**Why `new Thread(...).start()` ?**
Android forbids network/heavy work on the main thread. A background thread keeps the UI smooth.

**Why `mainHandler.post(...)` ?**
Only the UI thread can modify views. `Handler.post()` safely delivers results back to it.

**Why does AsyncTask have multiple methods ?**
Each method runs on a specific thread — `doInBackground()` on the worker thread, the rest on the UI thread — making the thread boundary explicit and safe.

---

## Author

**Laila Elamiri** — Android Development Lab, 2025
