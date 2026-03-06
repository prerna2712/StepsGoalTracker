# Steps Goal Tracker 🔥

An Android app that integrates with Fitbit to track your daily 10,000 steps goal and maintains a streak counter displayed on your home screen widget. Stay accountable and motivated to reach your daily fitness goals!

## Features

- **Fitbit Integration**: Securely connects to your Fitbit account via OAuth2
- **Streak Tracking**: Automatically tracks consecutive days of achieving 10,000+ steps
- **Home Screen Widget**: Beautiful widget displaying your current streak at a glance
- **Automatic Sync**: Background service syncs your steps data every 6 hours
- **Beautiful UI**: Modern Material 3 design with Jetpack Compose
- **Persistent Storage**: Local Room database keeps your streak history safe

## Screenshots

The app includes:
- Main screen showing current streak, longest streak, and total goal days
- Recent activity list with daily step counts
- Home screen widget with fire emoji and streak count
- Fitbit connection flow

## Prerequisites

Before you begin, ensure you have:

1. **Android Studio** (Arctic Fox or later)
2. **Android SDK** (API level 26 or higher)
3. **Fitbit Developer Account** - [Register here](https://dev.fitbit.com/)

## Setup Instructions

### 1. Register Your Fitbit Application

1. Go to [Fitbit Developer Portal](https://dev.fitbit.com/apps)
2. Click "Register a New App"
3. Fill in the application details:
   - **Application Name**: Steps Goal Tracker
   - **Description**: Track daily steps streak
   - **Application Website**: Your website or GitHub repo
   - **Organization**: Your name or organization
   - **OAuth 2.0 Application Type**: Personal
   - **Callback URL**: `stepsgoaltracker://fitbit-callback`
   - **Default Access Type**: Read-Only
4. Click "Save"
5. Note down your **OAuth 2.0 Client ID**

### 2. Configure the App

1. Clone this repository:
   ```bash
   git clone <your-repo-url>
   cd StepsGoalTracker
   ```

2. Open the project in Android Studio

3. Update the Fitbit credentials in `app/build.gradle.kts`:
   ```kotlin
   buildConfigField("String", "FITBIT_CLIENT_ID", "\"YOUR_FITBIT_CLIENT_ID\"")
   ```
   Replace `YOUR_FITBIT_CLIENT_ID` with your actual Client ID from step 1.

### 3. Build and Run

1. Connect your Android device or start an emulator (API 26+)
2. Click "Run" in Android Studio or use:
   ```bash
   ./gradlew installDebug
   ```

### 4. Using the App

1. **First Launch**: 
   - Open the app
   - Tap "Connect Fitbit"
   - Login with your Fitbit credentials
   - Authorize the app

2. **Sync Steps**:
   - Tap "Sync Steps" to manually fetch today's step count
   - The app automatically syncs every 6 hours in the background

3. **Add Widget**:
   - Long press on your home screen
   - Select "Widgets"
   - Find "Steps Goal Tracker"
   - Drag the widget to your home screen
   - The widget updates automatically when steps are synced

## How It Works

### Streak Logic

- **Goal**: 10,000 steps per day
- **Streak Increment**: Completing 10,000+ steps adds 1 to your streak
- **Streak Break**: Missing a day (less than 10,000 steps) resets the current streak to 0
- **Grace Period**: Today and yesterday count toward the current streak calculation

### Data Sync

- **Automatic**: WorkManager schedules periodic syncs every 6 hours
- **Manual**: Tap "Sync Steps" button in the app
- **Widget Update**: Widget refreshes after each successful sync

### Data Storage

- **Local Database**: Room database stores daily step records
- **Preferences**: DataStore saves Fitbit authentication tokens
- **Privacy**: All data stored locally on your device

## Project Structure

```
app/src/main/java/com/stepsgoaltracker/
├── data/
│   ├── local/              # Room database and DAOs
│   ├── model/              # Data models
│   ├── preferences/        # DataStore preferences
│   ├── remote/             # Retrofit API service
│   └── repository/         # Repository layer
├── ui/                     # Compose UI screens
│   ├── theme/              # Material 3 theme
│   ├── MainActivity.kt     # Main app screen
│   └── FitbitAuthActivity.kt # OAuth callback handler
├── widget/                 # Glance widget components
│   ├── StreakWidget.kt     # Widget UI
│   └── StreakWidgetReceiver.kt # Widget provider
├── worker/                 # Background sync worker
└── StepsGoalTrackerApplication.kt # Application class
```

## Dependencies

- **Jetpack Compose**: Modern UI toolkit
- **Material 3**: Latest Material Design components
- **Room**: Local database
- **DataStore**: Preferences storage
- **Retrofit**: HTTP client for Fitbit API
- **WorkManager**: Background task scheduling
- **Glance**: Jetpack widget library
- **Coroutines**: Asynchronous programming

## API Endpoints Used

The app uses the following Fitbit API endpoints:

- `POST /oauth2/token` - Authentication
- `GET /1/user/-/profile.json` - User profile
- `GET /1/user/-/activities/date/{date}.json` - Daily activity data

## Permissions

The app requires:

- `INTERNET` - Connect to Fitbit API
- `ACCESS_NETWORK_STATE` - Check network connectivity
- `POST_NOTIFICATIONS` - Show sync notifications (Android 13+)
- `SCHEDULE_EXACT_ALARM` - Schedule periodic syncs

## Troubleshooting

### Authentication Issues

- Verify your Fitbit Client ID is correct in `build.gradle.kts`
- Check that the callback URL matches: `stepsgoaltracker://fitbit-callback`
- Ensure your Fitbit app is set to "Personal" type

### Widget Not Updating

- Check internet connectivity
- Manually sync steps in the app
- Remove and re-add the widget
- Check that background data is enabled for the app

### Steps Not Syncing

- Verify Fitbit connection in the app
- Check that you have steps data in your Fitbit app
- Try disconnecting and reconnecting Fitbit
- Check app permissions in device settings

## Privacy & Security

- **OAuth 2.0**: Secure authentication flow
- **Local Storage**: All data stored on device
- **No Analytics**: No third-party tracking
- **Token Refresh**: Automatic token renewal
- **Secure Storage**: Encrypted DataStore preferences

## Future Enhancements

Potential features for future versions:

- [ ] Notifications when streak is at risk
- [ ] Weekly/monthly statistics
- [ ] Share streak achievements
- [ ] Multiple goal types (distance, calories)
- [ ] Dark/light theme toggle
- [ ] Widget customization options
- [ ] Export streak history

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgments

- Fitbit API for providing health data access
- Material Design for UI guidelines
- Jetpack Compose team for modern Android UI

## Support

For issues, questions, or suggestions:
- Open an issue on GitHub
- Check existing issues for solutions
- Review Fitbit API documentation

---

**Note**: This app requires a Fitbit device or the Fitbit mobile app to track steps. The app syncs data from Fitbit's servers, not directly from the device.

**Disclaimer**: This is an independent project and is not affiliated with or endorsed by Fitbit, Inc.
