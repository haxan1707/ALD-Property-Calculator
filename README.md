# ALD Property Calculator (Android)

An offline Android property transfer calculator. The app calculates property value, seller gain tax, purchaser stamp duty, registration fee, advance tax, and totals. Filer and Non-Filer selections are independent. It can export a clean JPEG calculation sheet, open Android's share sheet, and save a copy in Pictures/ALD Property Calculator.

## Build

Open this folder as an Android Gradle project in Android Studio, or run `gradle assembleDebug` with Android SDK Platform 35 and Java 17 installed.

GitHub Actions builds a debug APK automatically on pushes to `main`, or manually from the Actions tab. Download the `ALD-Property-Calculator-APK` artifact from a successful run.

## Calculation rules implemented

- Total Property Value = DC Rate × Marla
- Seller Filer Gain Tax = 2.75% of Total Property Value
- Seller Non-Filer Gain Tax = 11.5% of Total Property Value
- Purchaser Stamp Duty = 1% of Total Property Value
- Registration Fee = PKR 1,000
- Purchaser Filer Advance Tax = 1.25% of Total Property Value
- Purchaser Non-Filer Advance Tax = 10.5% of Total Property Value
- Inteqal Fee, Service Charges, and additional seller charges are manual inputs
- Blank numeric fields are treated as zero

This first working source package uses a clean, mobile-friendly layout. The exact original Excel artwork/logo cannot be reproduced without the original sheet image being available in this chat.
