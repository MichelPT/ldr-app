# LDR Connect - Long Distance Relationship App

A modern Android application built with Kotlin, Jetpack Compose, and Firebase to help long-distance couples stay connected.

## 🌟 Features

### Core Features
- **Authentication** - Email/Password and Google Sign-In via Firebase Auth
- **Couple Pairing** - Generate/enter 6-digit codes to connect with your partner
- **Real-Time Chat** - Text messages, photo sharing, and affection actions (hearts, hugs)
- **Moments Album** - Shared photo gallery with timeline view
- **Shared Tasks** - Real-time synchronized todo list
- **Calendar** - Event scheduling with timezone conversion
- **Daily Prompts** - Question of the day for both partners
- **Home Screen Widget** - Displays partner's latest photo with auto-updates

### Widget System
The widget automatically updates when:
- Your partner sends a photo in chat
- Your partner uploads a moment
- FCM push notification triggers update
- Periodic WorkManager refresh (every hour as fallback)

## 🛠️ Tech Stack

### Android App
- **Language**: Kotlin
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM + Clean Architecture
- **Dependency Injection**: Hilt
- **Async**: Kotlin Coroutines + Flow
- **Image Loading**: Coil
- **Background Work**: WorkManager

### Backend
- **Firebase Authentication** - Email/Google Sign-In
- **Cloud Firestore** - Real-time database
- **Firebase Storage** - Image/file storage
- **Firebase Cloud Messaging** - Push notifications
- **Cloud Functions** - Serverless backend (TypeScript/Node.js)

## 📋 Prerequisites

1. **Android Studio** - Hedgehog (2023.1.1) or later
2. **Firebase Project** - Create at [Firebase Console](https://console.firebase.google.com)
3. **Node.js** - v18 or later (for Cloud Functions)
4. **Firebase CLI** - Install via `npm install -g firebase-tools`

## 🚀 Setup Instructions

### Step 1: Clone the Repository
```powershell
cd C:\Projects
git clone <your-repo-url> ldr
cd ldr
```

### Step 2: Firebase Project Setup

#### 2.1 Create Firebase Project
1. Go to [Firebase Console](https://console.firebase.google.com)
2. Click "Add project"
3. Name it "LDR Connect"
4. Enable Google Analytics (optional)

#### 2.2 Enable Firebase Services
1. **Authentication**:
   - Go to Authentication → Sign-in method
   - Enable "Email/Password"
   - Enable "Google" (add support email)

2. **Firestore Database**:
   - Go to Firestore Database
   - Click "Create database"
   - Start in **production mode**
   - Choose location closest to your users

3. **Storage**:
   - Go to Storage
   - Click "Get started"
   - Start in **production mode**

4. **Cloud Messaging**:
   - Already enabled by default

#### 2.3 Add Android App
1. Go to Project Settings → General
2. Click "Add app" → Android
3. Register app with package name: `com.ldrconnect.app`
4. Download `google-services.json`
5. Place it in: `app/google-services.json`

#### 2.4 Get Google Sign-In Web Client ID
1. In Firebase Console → Project Settings → General
2. Scroll to "Your apps" → Android app
3. Copy the "Web client ID" (OAuth 2.0 client)
4. Open `app/src/main/java/com/ldrconnect/app/ui/auth/LoginScreen.kt`
5. Replace `YOUR_WEB_CLIENT_ID` with your actual Web Client ID (line 58)

### Step 3: Deploy Firebase Security Rules

```powershell
# Login to Firebase
firebase login

# Initialize Firebase in project directory
firebase init

# Select:
# - Firestore
# - Storage
# - Functions

# Deploy security rules
firebase deploy --only firestore:rules
firebase deploy --only storage:rules
```

### Step 4: Deploy Cloud Functions

```powershell
cd functions
npm install
npm run build
firebase deploy --only functions
```

### Step 5: Build Android App

```powershell
# Open in Android Studio
# File → Open → Select C:\Projects\ldr

# Sync Gradle
# Build → Make Project

# Run on device/emulator
# Run → Run 'app'
```

## 📱 Widget Setup

### Adding Widget to Home Screen
1. Long-press on home screen
2. Tap "Widgets"
3. Find "LDR Connect"
4. Drag "Latest Photo" widget to home screen
5. Widget will display partner's latest photo automatically

### Widget Behavior
- Shows only photos sent BY your partner (not yours)
- Updates instantly via FCM when partner sends photo
- Falls back to WorkManager hourly refresh
- Tapping widget opens Moments screen

## 🗂️ Project Structure

```
ldr/
├── app/
│   ├── src/main/
│   │   ├── java/com/ldrconnect/app/
│   │   │   ├── data/
│   │   │   │   ├── fcm/           # FCM service
│   │   │   │   └── repository/    # Data repositories
│   │   │   ├── domain/model/      # Data models
│   │   │   ├── ui/                # Compose screens
│   │   │   │   ├── auth/
│   │   │   │   ├── chat/
│   │   │   │   ├── moments/
│   │   │   │   ├── tasks/
│   │   │   │   ├── calendar/
│   │   │   │   ├── prompts/
│   │   │   │   ├── pairing/
│   │   │   │   ├── navigation/
│   │   │   │   └── theme/
│   │   │   ├── widgets/           # Widget provider
│   │   │   ├── di/                # Hilt modules
│   │   │   └── utils/             # Helpers
│   │   └── res/                   # Resources
│   ├── build.gradle.kts
│   └── google-services.json       # Firebase config
├── functions/
│   ├── src/index.ts               # Cloud Functions
│   ├── package.json
│   └── tsconfig.json
├── firebase.json
├── firestore.rules
├── firestore.indexes.json
└── storage.rules
```

## 🔐 Firestore Data Structure

```
users/{uid}
  - name: string
  - email: string
  - photoUrl: string?
  - timezone: string
  - pairedWith: string?
  - fcmToken: string?

couples/{pairId}
  - userA: string
  - userB: string
  - createdAt: timestamp
  - latestPhoto:
      url: string
      sender: string
      timestamp: timestamp

couples/{pairId}/messages/{messageId}
  - senderId: string
  - text: string
  - imageUrl: string?
  - timestamp: timestamp
  - type: enum (TEXT, IMAGE, VOICE, AFFECTION)

couples/{pairId}/moments/{momentId}
  - imageUrl: string
  - caption: string
  - uploadedBy: string
  - timestamp: timestamp

couples/{pairId}/tasks/{taskId}
  - text: string
  - done: boolean
  - assignedTo: string?
  - createdBy: string
  - createdAt: timestamp

couples/{pairId}/events/{eventId}
  - title: string
  - date: timestamp
  - timezone: string
  - createdBy: string
  - description: string

couples/{pairId}/prompts/{date}
  - question: string
  - date: string (YYYY-MM-DD)
  - userAAnswer: string?
  - userBAnswer: string?
  - userAAnsweredAt: timestamp?
  - userBAnsweredAt: timestamp?

pairingCodes/{code}
  - code: string
  - userId: string
  - userName: string
  - createdAt: timestamp
  - expiresAt: timestamp
```

## 🔧 Configuration

### Update App Package Name (Optional)
If you want a different package name:
1. Update in `app/build.gradle.kts` → `applicationId`
2. Refactor package in Android Studio
3. Update in Firebase Console
4. Download new `google-services.json`

### FCM Token Storage
To enable push notifications, add FCM token storage:
1. In `AuthRepository.kt`, after user creation/login:
```kotlin
// Get FCM token
FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
    // Save to Firestore
    firestore.collection("users").document(uid).update("fcmToken", token)
}
```

## 🎨 Customization

### Theme Colors
Edit `app/src/main/java/com/ldrconnect/app/ui/theme/Theme.kt`:
```kotlin
primary = Color(0xFFE91E63),  // Pink
secondary = Color(0xFF9C27B0) // Purple
```

### Daily Prompts Questions
Edit `PromptsRepository.kt` → `getQuestionForDate()` function

## 📝 Usage Flow

### First Time Setup
1. **Register** → Create account with email/password or Google
2. **Pair** → Generate code or enter partner's code
3. **Connected** → Access all features

### Daily Use
1. **Chat** → Send messages, photos, hearts
2. **Moments** → Upload shared memories
3. **Tasks** → Add todos together
4. **Calendar** → Schedule important dates
5. **Prompts** → Answer daily questions

## 🐛 Troubleshooting

### Build Errors

**Google Services Error**:
```
Execution failed for task ':app:processDebugGoogleServices'
```
**Fix**: Make sure `google-services.json` is in `app/` directory

**Hilt Error**:
```
Unresolved reference: Hilt
```
**Fix**: Clean and rebuild project

### Runtime Issues

**Widget Not Updating**:
- Check FCM token is stored in Firestore
- Verify Cloud Functions are deployed
- Check Android battery optimization settings

**Images Not Loading**:
- Verify Storage rules are deployed
- Check internet permission in manifest
- Ensure Firebase Storage is enabled

**Authentication Failed**:
- Verify SHA-1/SHA-256 fingerprints in Firebase Console
- Check Google Sign-In is enabled in Firebase Auth

## 📄 License

This project is for educational purposes.

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Open Pull Request

## 📧 Support

For issues or questions, please open a GitHub issue.

---

**Built with ❤️ for long-distance couples**
