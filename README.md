# Training Tracker

Android app to track daily training: body parts, exercises, and weight progress over time.

## Features

- **Home**: Body parts (Chest, Back, Shoulders, Arms, Legs, Abs, Others) and a **+** to add custom body parts.
- **Body part screen**: List of exercises (e.g. Chest → Bench Press, Incline Press, Cable Crossover) and **+** to add custom exercises.
- **Exercise screen**: Progress chart (date vs weight in kg), horizontal scroll, and form to add a record (date + weight).

Default exercises:
- **Chest**: Bench Press (卧推), Incline Press (上斜卧推), Cable Crossover (龙门架夹胸)
- **Back**: Lat Pulldown (高位下拉), Seated Row (坐姿划船), Pull-up (引体向上)
- **Shoulders**: Seated Dumbbell Press (坐姿哑铃推肩), Lateral Raise (侧平举), Cable Lateral Raise (绳索侧平举), Face Pull (绳索面拉)

Data is stored locally (Room database). Future: optional Google account sync.

### One-time import of historical data (no UI)

The app does **not** show an import button. For a one-time load of past data:

1. **Prepare a CSV file** named `training_tracker_import.csv` with columns:
   - `body_part` — e.g. `Chest`, `Back`, `胸`, `背`
   - `exercise` — e.g. `Bench Press`, `卧推`, `Lat Pulldown`
   - `date` — e.g. `2024-01-15` or `01/15/2024`
   - `weight_kg` — weight in kg

   Use the exact body part and exercise names as in the app (English or 中文). See `import_sample.csv` for an example.

2. **Put the file on the phone** (USB debugging required):
   ```bash
   adb push training_tracker_import.csv /sdcard/Android/data/com.trainingtracker/files/
   ```
   (If that path fails, try: `adb push training_tracker_import.csv /storage/emulated/0/Android/data/com.trainingtracker/files/`)

3. **Open the Training Tracker app.** On startup it will import the CSV into the DB and then delete the file. No UI; one-time only.

You can use the script `scripts/prepare_import.py` to convert your own table/CSV/Excel into this CSV format (see script help).

## Requirements

- **Android**: minSdk 24, targetSdk 36 (Android 16). Tested on Samsung S22, One UI 8.0, Android 16.
- **Build**: JDK 17+, Android SDK (API 36 or 35), Android Studio or command line.

## How to build the APK and install on your phone

### Option A: Using Android Studio (recommended)

1. **Install Android Studio**  
   Download and install from: https://developer.android.com/studio

2. **Open the project**  
   In Android Studio: **File → Open** → select the `training_tracker` folder (the one that contains `build.gradle.kts` and `app/`).

3. **Wait for Gradle sync**  
   Let Android Studio finish indexing and syncing. If it asks to install or update the Android SDK, accept.  
   If you see an error about SDK 36 not found, open `app/build.gradle.kts` and change both `compileSdk = 36` and `targetSdk = 36` to `35`.

4. **Build the APK**  
   Menu: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.  
   When it finishes, click **Locate** in the notification, or find the file at:
   ```text
   training_tracker/app/build/outputs/apk/debug/app-debug.apk
   ```

5. **Copy the APK to your phone**  
   - Connect your Samsung S22 with USB, or  
   - Use Google Drive / email / AirDroid etc. to send `app-debug.apk` to your phone.

6. **Install on the phone**  
   - Open the APK file on the phone (e.g. from **My Files** or the download folder).  
   - If Android says “Install blocked”: go to **Settings → Security** (or **Apps → Special access**) and allow **Install unknown apps** for the app you used to open the file (e.g. **My Files** or **Chrome**).  
   - Tap **Install**, then **Open**.

---

### Option B: Using the command line

1. **Install JDK 17**  
   Make sure Java 17 is installed. In a terminal:
   ```bash
   java -version
   ```
   You should see something like `openjdk version "17.x.x"`.

2. **Install Android SDK**  
   Either install Android Studio (which includes the SDK), or install [command-line tools only](https://developer.android.com/studio#command-tools).  
   Set the environment variable (adjust the path to your SDK location):
   ```bash
   export ANDROID_HOME=$HOME/Library/Android/sdk    # macOS
   # or on Windows: set ANDROID_HOME=C:\Users\YourName\AppData\Local\Android\Sdk
   export PATH=$PATH:$ANDROID_HOME/platform-tools
   ```

3. **Build the APK**  
   In a terminal:
   ```bash
   cd /path/to/training_tracker
   ./gradlew assembleDebug
   ```
   On Windows use `gradlew.bat assembleDebug` instead of `./gradlew assembleDebug`.

4. **Find the APK**  
   After a successful build:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```

5. **Install on the phone**  
   Same as Option A, steps 5–6: copy `app-debug.apk` to the phone and open it to install. You can also install over USB if you have `adb`:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```
   (Phone must have **USB debugging** enabled in Developer options.)

## Project structure

- `app/src/main/java/com/trainingtracker/`
  - `MainActivity.kt`, `TrainingTrackerApp.kt`
  - `data/`: Room entities, DAOs, `AppDatabase`, `DefaultDataSeeder`
  - `ui/theme/`, `ui/nav/`, `ui/screens/home/`, `ui/screens/bodypart/`, `ui/screens/exercise/`

UI: Jetpack Compose, Material 3, neutral/professional styling. Chart: custom Compose Canvas (line + dots), scrollable.
