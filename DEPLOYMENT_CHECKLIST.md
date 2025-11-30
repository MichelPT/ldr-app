# LDR Connect - Deployment Checklist

## 📋 Pre-Deployment Checklist

### Firebase Setup
- [ ] Firebase project created
- [ ] Firebase Authentication enabled (Email + Google)
- [ ] Cloud Firestore database created
- [ ] Firebase Storage enabled
- [ ] Firebase Cloud Messaging enabled
- [ ] Android app registered in Firebase
- [ ] `google-services.json` downloaded and placed in `app/`
- [ ] SHA-1 fingerprint added to Firebase Console
- [ ] Web Client ID copied to `LoginScreen.kt`

### Backend Deployment
- [ ] Firebase CLI installed (`npm install -g firebase-tools`)
- [ ] Logged into Firebase (`firebase login`)
- [ ] Firestore rules deployed (`firebase deploy --only firestore:rules`)
- [ ] Storage rules deployed (`firebase deploy --only storage:rules`)
- [ ] Firestore indexes deployed (`firebase deploy --only firestore:indexes`)
- [ ] Cloud Functions dependencies installed (`cd functions; npm install`)
- [ ] Cloud Functions deployed (`firebase deploy --only functions`)

### Code Configuration
- [ ] Web Client ID updated in `LoginScreen.kt` (line 58)
- [ ] Package name verified in `app/build.gradle.kts`
- [ ] App name verified in `strings.xml`
- [ ] Version code/name set in `app/build.gradle.kts`
- [ ] ProGuard rules reviewed

### Testing - Authentication
- [ ] Email/password registration works
- [ ] Email/password login works
- [ ] Google Sign-In works (both new and existing accounts)
- [ ] Logout works
- [ ] User document created in Firestore
- [ ] Profile data saved correctly

### Testing - Pairing
- [ ] Code generation creates unique 6-digit codes
- [ ] Generated code saved in Firestore
- [ ] Code entry validates correctly
- [ ] Invalid code shows error
- [ ] Expired code shows error
- [ ] Cannot pair with self
- [ ] Cannot pair if already paired
- [ ] Couple document created successfully
- [ ] Both users' `pairedWith` field updated
- [ ] Pairing code deleted after successful pairing

### Testing - Chat
- [ ] Text messages send successfully
- [ ] Text messages appear in real-time
- [ ] Messages sorted by timestamp
- [ ] Image upload works
- [ ] Images display correctly
- [ ] Image stored in Firebase Storage
- [ ] Heart/hug affection actions work
- [ ] Affection animations display
- [ ] Message timestamps formatted correctly
- [ ] Partner receives notification

### Testing - Moments
- [ ] Photo upload with caption works
- [ ] Photos display in grid
- [ ] Tap photo shows full view
- [ ] Caption displays correctly
- [ ] Delete works (only for uploader)
- [ ] Real-time sync between partners
- [ ] Images stored in Firebase Storage
- [ ] Timeline order correct (newest first)

### Testing - Tasks
- [ ] Add task creates document
- [ ] Task displays for both partners
- [ ] Toggle complete updates in real-time
- [ ] Delete removes task
- [ ] Empty state shows correctly
- [ ] Tasks sorted by creation date

### Testing - Calendar
- [ ] Add event creates document
- [ ] Events display for both partners
- [ ] Timezone conversion shows correctly
- [ ] Delete removes event
- [ ] Events sorted by date (ascending)
- [ ] Empty state shows correctly

### Testing - Daily Prompts
- [ ] Today's question displays
- [ ] Submit answer saves to Firestore
- [ ] Answer persists after refresh
- [ ] Partner's answer shows after both complete
- [ ] Can't see partner's answer before submitting own
- [ ] New question appears each day

### Testing - Widget
- [ ] Widget can be added to home screen
- [ ] Widget displays loading state initially
- [ ] Widget shows "No photos yet" when empty
- [ ] Widget displays partner's photo (not own)
- [ ] Widget updates when partner sends photo
- [ ] Tapping widget opens Moments screen
- [ ] Widget survives device restart
- [ ] WorkManager periodic update works
- [ ] FCM push triggers widget update

### Testing - Notifications
- [ ] FCM token saved to Firestore
- [ ] New message notification appears
- [ ] New moment notification appears
- [ ] Notification taps open correct screen
- [ ] Notification content accurate
- [ ] Affection actions trigger notifications

### Testing - Edge Cases
- [ ] App works with slow internet
- [ ] App shows error for no internet
- [ ] Large images upload successfully
- [ ] App handles Firebase errors gracefully
- [ ] Multiple rapid actions don't crash
- [ ] Back button navigation works
- [ ] Deep links work correctly
- [ ] App state persists on rotation
- [ ] Logout clears sensitive data

### Testing - Security
- [ ] Cannot access other couples' data
- [ ] Cannot upload to other couples' storage paths
- [ ] Cannot read other users' private data
- [ ] Expired pairing codes get cleaned up
- [ ] Cloud Functions validate authentication

### Performance Testing
- [ ] Messages load quickly (<2s)
- [ ] Images load with reasonable speed
- [ ] Widget updates within 5 seconds
- [ ] App doesn't consume excessive battery
- [ ] No memory leaks detected
- [ ] Smooth scrolling in all lists
- [ ] No UI freezing during operations

## 🚀 Production Readiness

### Build Configuration
- [ ] Generate production keystore
- [ ] Configure signing config in `build.gradle.kts`
- [ ] Set `minifyEnabled = true` for release
- [ ] Test ProGuard rules with release build
- [ ] Verify app size (<50MB ideal)
- [ ] Test release APK thoroughly

### App Store Preparation
- [ ] App icon created (all sizes)
- [ ] Screenshots prepared (phone + tablet)
- [ ] Feature graphic designed
- [ ] Privacy policy created
- [ ] Terms of service created
- [ ] App description written
- [ ] Keywords/tags selected
- [ ] Target age rating determined

### Firebase Production Setup
- [ ] Review Firebase usage quotas
- [ ] Set up budget alerts
- [ ] Configure Firestore backup
- [ ] Set up Firebase Analytics (optional)
- [ ] Review security rules one final time
- [ ] Set up error monitoring
- [ ] Configure proper CORS if needed

### Documentation
- [ ] README.md reviewed and accurate
- [ ] QUICKSTART.md tested with fresh setup
- [ ] Code comments adequate
- [ ] Known issues documented
- [ ] Support contact added

### Legal & Compliance
- [ ] Privacy policy covers data collection
- [ ] GDPR compliance checked (if EU users)
- [ ] COPPA compliance (if under 13)
- [ ] Terms of service include disclaimer
- [ ] Attribution for third-party libraries

## 📊 Metrics to Monitor

### After Launch
- [ ] Monitor Firebase usage (reads/writes)
- [ ] Track Cloud Functions execution
- [ ] Monitor Storage usage
- [ ] Check FCM delivery rates
- [ ] Review crash reports
- [ ] Analyze user retention
- [ ] Monitor widget adoption rate

## 🐛 Known Issues to Address

### Optional Improvements
- [ ] Add profile picture upload
- [ ] Implement voice messages
- [ ] Add end-to-end encryption
- [ ] Create thumbnail generation
- [ ] Add relationship statistics
- [ ] Implement countdown feature
- [ ] Add more daily prompts
- [ ] Create custom notification sounds
- [ ] Implement dark mode
- [ ] Add settings screen

## ✅ Final Sign-Off

- [ ] All tests passed
- [ ] All team members reviewed
- [ ] Stakeholders approved
- [ ] Documentation complete
- [ ] Backup plan ready
- [ ] Support plan in place

### Pre-Launch
- [ ] **Final test with 2 real devices**
- [ ] **Test on different Android versions**
- [ ] **Test on different screen sizes**
- [ ] **Submit to Play Store**
- [ ] **Monitor for first 24 hours**

---

**Once all items checked, you're ready to launch! 🚀**

Good luck! 💕
