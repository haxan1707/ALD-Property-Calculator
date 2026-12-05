ALD PROPERTY CALCULATOR - ANDROID APK SOURCE

This is a native Android WebView app. The calculator files are bundled inside the APK,
so the calculator itself works offline and does not depend on Netlify or PWABuilder.
The Share button opens Android's native chooser and also offers Save to Gallery.

BUILD (cloud, using GitHub Actions):
1. Create a new empty GitHub repository named ALD-Property-Calculator.
2. Upload the CONTENTS of this folder to the repository root (including the hidden .github folder).
3. Open the repository's Actions tab. The workflow "Build ALD Android APK" starts after upload.
4. Open the completed workflow run and download the artifact named
   ALD-Property-Calculator-APK. It contains app-debug.apk.
5. Transfer app-debug.apk to the Android phone and install it.

The GitHub workflow compiles the APK using Android SDK 35, Java 17 and Gradle 8.9.
No PWABuilder, Netlify, Node.js, Android Studio or local coding is needed.

Package ID: com.ald.propertycalculator
Minimum Android version: Android 7.0 (API 24)
