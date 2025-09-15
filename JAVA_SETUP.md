# Java 17 Setup for Personal AI Android App

## ✅ **Quick Fix for Android Studio**

### **Option 1: Let Android Studio Handle Java (Recommended)**

1. **Open Android Studio**
2. **Go to File → Project Structure** (or Ctrl+Alt+Shift+S)
3. **In "Project" section:**
   - Set "Gradle JDK" to "17" or "Embedded JDK (17)"
   - Android Studio will automatically use its bundled JDK 17
4. **Click "Apply" and "OK"**
5. **Sync project** (Gradle sync should work now)

### **Option 2: Manual Java 17 Setup**

If you need to specify a custom Java 17 installation:

1. **Check your Java installation:**
   ```bash
   java -version
   javac -version
   ```

2. **Find your Java 17 path on Windows:**
   - Usually: `C:\Program Files\Java\jdk-17`
   - Or: `C:\Program Files\Eclipse Adoptium\jdk-17.x.x.x-hotspot`
   - Or: `C:\Users\{username}\.jdks\openjdk-17.x.x`

3. **Update gradle.properties:**
   ```properties
   # Add this line with your actual Java 17 path
   org.gradle.java.home=C:\\Program Files\\Java\\jdk-17
   ```

### **Option 3: Install Java 17 (if needed)**

If you don't have Java 17 installed:

1. **Download Java 17:**
   - [Eclipse Temurin JDK 17](https://adoptium.net/temurin/releases/?version=17)
   - [Oracle JDK 17](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)

2. **Install and note the installation path**

3. **Set JAVA_HOME environment variable:**
   - Windows Search → "Environment Variables"
   - Add new System Variable:
     - Name: `JAVA_HOME`
     - Value: `C:\Program Files\Java\jdk-17` (your actual path)

## 🔧 **Current Project Configuration**

The project is already configured for Java 17:

```kotlin
// All build.gradle.kts files have:
compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
kotlinOptions {
    jvmTarget = "17"
}
```

## 🚀 **After Java Setup**

1. **Restart Android Studio** (if needed)
2. **Open the project:** `/mnt/c/Users/mathe/Programming/personalai/android`
3. **Let Gradle sync** - it should work now!
4. **Run the app** on an emulator or device

## 🛠️ **Troubleshooting**

### "Gradle JDK not found"
- In Android Studio: **File → Settings → Build → Gradle**
- Set "Gradle JDK" to "17" or use "Download JDK"

### "Unsupported Java version"
- Ensure both compile and runtime use Java 17
- Check: **File → Project Structure → Project → Gradle JDK**

### "Build failed"
- Clean and rebuild: **Build → Clean Project** then **Build → Rebuild Project**

## ✅ **Verification**

Once working, you should see:
- Gradle sync successful
- App builds without Java version errors
- Can run on emulator/device
- Backend API running on http://localhost:8000

The Android app will now properly use Java 17 and work with the modern Android development stack!