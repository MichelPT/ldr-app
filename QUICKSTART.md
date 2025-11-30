# LDR Connect - Quick Start Guide

## ⚡ Fast Setup (5 Minutes)

### Step 1: Firebase Setup (2 min)
1. Go to https://console.firebase.google.com
2. Click **"Add project"** → Name: "LDR Connect"
3. Enable services:
   - **Authentication** → Enable Email/Password + Google
   - **Firestore** → Create database (production mode)
   - **Storage** → Get started (production mode)
4. **Add Android app**:
   - Package: `com.ldrconnect.app`
   - Download `google-services.json` → Place in `app/` folder

### Step 2: Update Web Client ID (1 min)
1. Firebase Console → Project Settings → General
2. Copy **Web client ID** under "Your apps"
3. Open `app/src/main/java/com/ldrconnect/app/ui/auth/LoginScreen.kt`
4. Line 58: Replace `YOUR_WEB_CLIENT_ID` with your actual ID

### Step 3: Deploy Backend (1 min)
```powershell
# Login to Firebase
firebase login

# Deploy rules and functions
firebase deploy --only firestore:rules,storage:rules,functions
```

### Step 4: Build & Run (1 min)
```powershell
# In Android Studio
# Open project → Sync Gradle → Run

# Or in terminal
.\gradlew installDebug
```

## 🎯 Test the App

### Test Flow
1. **Register** two accounts (use different emails or Google accounts)
2. **Account 1**: Generate pairing code
3. **Account 2**: Enter that code
4. **Both paired!** Now you can:
   - Send messages in Chat
   - Upload photos to Moments
   - Add shared Tasks
   - Create Calendar events
   - Answer Daily Prompts
   - Send affection (hearts/hugs)

### Test Widget
1. Long-press home screen → Widgets → "LDR Connect"
2. Add "Latest Photo" widget
3. Send a photo from one account
4. Widget on other device updates automatically!

## 📋 Checklist

Before deploying to production:

- [ ] Replace `google-services.json` with production file
- [ ] Update Web Client ID in `LoginScreen.kt`
- [ ] Deploy Firestore rules: `firebase deploy --only firestore:rules`
- [ ] Deploy Storage rules: `firebase deploy --only storage:rules`
- [ ] Deploy Cloud Functions: `firebase deploy --only functions`
- [ ] Test authentication (email + Google)
- [ ] Test pairing system
- [ ] Test chat with images
- [ ] Test widget updates
- [ ] Test all features (moments, tasks, calendar, prompts)
- [ ] Generate signed APK for release
- [ ] Test on multiple devices

## 🔑 Important Files to Configure

### Must Configure:
1. **`app/google-services.json`** - Firebase config (download from console)
2. **`app/src/main/java/com/ldrconnect/app/ui/auth/LoginScreen.kt`** - Line 58: Web Client ID

### Optional Configure:
3. **`app/build.gradle.kts`** - Line 12: Change `applicationId` if needed
4. **`app/src/main/java/com/ldrconnect/app/ui/theme/Theme.kt`** - Customize colors

## 🚨 Common Issues & Fixes

### Issue: "google-services.json not found"
**Fix**: Download from Firebase Console and place in `app/` folder

### Issue: Google Sign-In fails
**Fix**: 
1. Get SHA-1 fingerprint: `.\gradlew signingReport`
2. Add to Firebase Console → Project Settings → Your app → SHA certificate fingerprints

### Issue: Widget not updating
**Fix**:
1. Ensure Cloud Functions are deployed
2. Check FCM token is saved (see README.md → FCM Token Storage)
3. Disable battery optimization for app

### Issue: Images not uploading
**Fix**: Deploy Storage rules: `firebase deploy --only storage:rules`

## 📱 Next Steps

1. **Customize UI**: Edit colors in `Theme.kt`
2. **Add more prompts**: Edit `PromptsRepository.kt`
3. **Enable voice messages**: Implement in `ChatRepository.kt`
4. **Add profile screen**: Create user settings/preferences
5. **Implement E2E encryption**: For enhanced privacy
6. **Add analytics**: Track feature usage
7. **Optimize widget**: Add thumbnail support

## 📞 Need Help?

- Read full **README.md** for detailed documentation
- Check **SETUP_VSCODE.md** for VS Code + Android setup
- Review Firebase Console for backend logs
- Check `adb logcat` for Android logs

---

**You're ready to connect! 💕**

Built with ❤️ for long-distance couples
