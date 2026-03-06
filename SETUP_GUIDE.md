# Quick Setup Guide

## Step 1: Get Fitbit API Credentials

1. Visit https://dev.fitbit.com/apps
2. Click "Register a New App"
3. Fill in:
   - **Callback URL**: `stepsgoaltracker://fitbit-callback` (IMPORTANT!)
   - **OAuth 2.0 Application Type**: Personal
   - **Default Access Type**: Read-Only
4. Save and copy your **Client ID**

## Step 2: Configure the App

Open `app/build.gradle.kts` and replace:

```kotlin
buildConfigField("String", "FITBIT_CLIENT_ID", "\"YOUR_FITBIT_CLIENT_ID\"")
```

With your actual Client ID:

```kotlin
buildConfigField("String", "FITBIT_CLIENT_ID", "\"23ABCD\"")
```

## Step 3: Build & Run

```bash
./gradlew installDebug
```

Or click the "Run" button in Android Studio.

## Step 4: Connect Fitbit

1. Open the app
2. Tap "Connect Fitbit"
3. Login with your Fitbit account
4. Authorize the app

## Step 5: Add Widget

1. Long press on home screen
2. Select "Widgets"
3. Find "Steps Goal Tracker"
4. Drag to home screen

## Done! 🎉

Your streak will update automatically every 6 hours, or tap "Sync Steps" to update manually.

## Common Issues

**"Authentication failed"**
- Check your Client ID is correct
- Verify callback URL is exactly: `stepsgoaltracker://fitbit-callback`

**"Widget not updating"**
- Open the app and tap "Sync Steps"
- Check internet connection
- Remove and re-add widget

**"No steps showing"**
- Ensure you have steps recorded in Fitbit app
- Wait a few minutes after syncing
- Check Fitbit app is synced with your device
