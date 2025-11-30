# LDR Connect - System Architecture Diagram

```
┌──────────────────────────────────────────────────────────────────────┐
│                         ANDROID CLIENT (Kotlin)                       │
├──────────────────────────────────────────────────────────────────────┤
│                                                                        │
│  ┌─────────────────────────────────────────────────────────────┐    │
│  │                    UI LAYER (Jetpack Compose)                │    │
│  ├─────────────────────────────────────────────────────────────┤    │
│  │  LoginScreen  │  ChatScreen  │  MomentsScreen  │  TasksScreen    │
│  │  RegisterScreen │ CalendarScreen │ PromptsScreen │ PairingScreen  │
│  │                    ⬇️ Navigation                              │    │
│  │                  Bottom Navigation Bar                        │    │
│  └────────────────────────────┬────────────────────────────────┘    │
│                                 │                                      │
│  ┌─────────────────────────────┴────────────────────────────────┐   │
│  │              PRESENTATION LAYER (ViewModels)                  │   │
│  ├──────────────────────────────────────────────────────────────┤   │
│  │  AuthViewModel  │  ChatViewModel  │  MomentsViewModel         │   │
│  │  TasksViewModel │  CalendarViewModel │ PromptsViewModel       │   │
│  │  PairingViewModel                                             │   │
│  └────────────────────────────┬────────────────────────────────┘   │
│                                 │                                      │
│  ┌─────────────────────────────┴────────────────────────────────┐   │
│  │                  DOMAIN LAYER (Models)                        │   │
│  ├──────────────────────────────────────────────────────────────┤   │
│  │  User  │  Couple  │  Message  │  Moment  │  Task             │   │
│  │  Event │  DailyPrompt │  PairingCode                          │   │
│  └────────────────────────────┬────────────────────────────────┘   │
│                                 │                                      │
│  ┌─────────────────────────────┴────────────────────────────────┐   │
│  │               DATA LAYER (Repositories)                       │   │
│  ├──────────────────────────────────────────────────────────────┤   │
│  │  AuthRepository  │  ChatRepository  │  MomentsRepository      │   │
│  │  TasksRepository │  CalendarRepository │ PromptsRepository    │   │
│  │  WidgetRepository │ PairingRepository │ UserRepository        │   │
│  └────────────────────────────┬────────────────────────────────┘   │
│                                 │                                      │
│  ┌─────────────────────────────┴────────────────────────────────┐   │
│  │              DEPENDENCY INJECTION (Hilt)                      │   │
│  │          FirebaseModule  │  RepositoryModule                  │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                                                                        │
│  ┌──────────────────────────────────────────────────────────────┐   │
│  │               WIDGET SYSTEM (AppWidget)                       │   │
│  ├──────────────────────────────────────────────────────────────┤   │
│  │  LatestPhotoWidgetProvider ──► WidgetRepository               │   │
│  │          │                            │                        │   │
│  │  LatestPhotoWorker (WorkManager)     │                        │   │
│  │          │                            │                        │   │
│  │  FCMService ──────► Update Widget ───┘                        │   │
│  └──────────────────────────────────────────────────────────────┘   │
│                                                                        │
└────────────────────────────┬───────────────────────────────────────┘
                             │
                    ┌────────┴────────┐
                    │  INTERNET       │
                    └────────┬────────┘
                             │
┌────────────────────────────┴───────────────────────────────────────┐
│                      FIREBASE BACKEND                                │
├─────────────────────────────────────────────────────────────────────┤
│                                                                       │
│  ┌───────────────────────────────────────────────────────────┐     │
│  │              FIREBASE AUTHENTICATION                       │     │
│  │  Email/Password  │  Google Sign-In  │  User Management    │     │
│  └───────────────────────────────────────────────────────────┘     │
│                                                                       │
│  ┌───────────────────────────────────────────────────────────┐     │
│  │              CLOUD FIRESTORE (Database)                    │     │
│  ├───────────────────────────────────────────────────────────┤     │
│  │  users/                                                     │     │
│  │    {uid} → name, email, timezone, pairedWith               │     │
│  │                                                             │     │
│  │  couples/                                                   │     │
│  │    {pairId} → userA, userB, latestPhoto                    │     │
│  │      /messages/{messageId} → text, imageUrl, timestamp     │     │
│  │      /moments/{momentId} → imageUrl, caption, timestamp    │     │
│  │      /tasks/{taskId} → text, done, assignedTo              │     │
│  │      /events/{eventId} → title, date, timezone             │     │
│  │      /prompts/{date} → question, userAAnswer, userBAnswer  │     │
│  │                                                             │     │
│  │  pairingCodes/                                              │     │
│  │    {code} → userId, userName, createdAt, expiresAt         │     │
│  │                                                             │     │
│  │  🔒 Security Rules Applied                                 │     │
│  └───────────────────────────────────────────────────────────┘     │
│                                                                       │
│  ┌───────────────────────────────────────────────────────────┐     │
│  │              FIREBASE STORAGE (Files)                      │     │
│  ├───────────────────────────────────────────────────────────┤     │
│  │  /chat_images/{pairId}/{imageId}.jpg                       │     │
│  │  /moments_images/{pairId}/{imageId}.jpg                    │     │
│  │  /voice_messages/{pairId}/{voiceId}.m4a                    │     │
│  │                                                             │     │
│  │  🔒 Security Rules Applied                                 │     │
│  └───────────────────────────────────────────────────────────┘     │
│                                                                       │
│  ┌───────────────────────────────────────────────────────────┐     │
│  │          FIREBASE CLOUD MESSAGING (FCM)                    │     │
│  │  Push Notifications  │  Data Messages  │  Topics          │     │
│  └───────────────────────────────────────────────────────────┘     │
│                                                                       │
│  ┌───────────────────────────────────────────────────────────┐     │
│  │          CLOUD FUNCTIONS (TypeScript/Node.js)              │     │
│  ├───────────────────────────────────────────────────────────┤     │
│  │                                                             │     │
│  │  📸 onImageUpload                                          │     │
│  │     Trigger: Storage file created                          │     │
│  │     Action: Update latestPhoto + Send FCM                  │     │
│  │                                                             │     │
│  │  💬 onNewMessage                                           │     │
│  │     Trigger: Firestore message created                     │     │
│  │     Action: Send notification to partner                   │     │
│  │                                                             │     │
│  │  📷 onNewMoment                                            │     │
│  │     Trigger: Firestore moment created                      │     │
│  │     Action: Send notification + trigger widget update      │     │
│  │                                                             │     │
│  │  🧹 cleanupExpiredPairingCodes                            │     │
│  │     Trigger: Scheduled (every 24h)                         │     │
│  │     Action: Delete expired pairing codes                   │     │
│  │                                                             │     │
│  └───────────────────────────────────────────────────────────┘     │
│                                                                       │
└───────────────────────────────────────────────────────────────────┘


═══════════════════════════════════════════════════════════════════════
                          DATA FLOW EXAMPLES
═══════════════════════════════════════════════════════════════════════

📤 SENDING A PHOTO IN CHAT:
────────────────────────────
User A                     Firebase                    User B
  │                          │                           │
  │ Select photo             │                           │
  │─────────────────────────►│ Upload to Storage         │
  │                          │                           │
  │                          │ ☁️  onImageUpload()       │
  │                          │   - Update latestPhoto    │
  │                          │   - Send FCM to User B    │
  │                          │                           │
  │ Create message doc       │                           │
  │─────────────────────────►│ Store in Firestore        │
  │                          │                           │
  │                          │ ☁️  onNewMessage()        │
  │                          │   - Send notification     │
  │                          │                           │
  │                          │ Real-time listener       │
  │                          │◄─────────────────────────│
  │                          │                           │
  │                          │ 📱 FCM received          │
  │                          │◄─────────────────────────│
  │                          │   - Show notification     │
  │                          │   - Update widget         │
  │                          │                           │


🖼️  WIDGET UPDATE FLOW:
────────────────────────
Photo Upload              Cloud                    Widget
  │                         │                        │
  │ Image uploaded          │                        │
  │────────────────────────►│ Trigger function       │
  │                         │                        │
  │                         │ Update latestPhoto     │
  │                         │ in Firestore           │
  │                         │                        │
  │                         │ Send FCM data message  │
  │                         │──────────────────────► │
  │                         │                        │
  │                         │                   FCMService
  │                         │                   receives message
  │                         │                        │
  │                         │                 WidgetProvider
  │                         │                 .updateWidgets()
  │                         │                        │
  │                         │ Fetch image URL        │
  │                         │◄───────────────────────│
  │                         │                        │
  │                         │ Download & cache       │
  │                         │───────────────────────►│
  │                         │                        │
  │                         │                 Update RemoteViews
  │                         │                 Widget shows photo
  │                         │                        │


🔄 REAL-TIME CHAT SYNC:
───────────────────────
User A                   Firestore               User B
  │                         │                        │
  │ Send message            │                        │
  │────────────────────────►│ Add document           │
  │                         │                        │
  │                         │ Snapshot listener      │
  │                         │◄───────────────────────│
  │                         │                        │
  │                         │ Emit new messages      │
  │                         │───────────────────────►│
  │                         │                        │
  │                         │               UI updates in
  │                         │               real-time (Flow)
  │                         │                        │


═══════════════════════════════════════════════════════════════════════
                           KEY TECHNOLOGIES
═══════════════════════════════════════════════════════════════════════

📱 ANDROID
  • Kotlin
  • Jetpack Compose
  • Material Design 3
  • Hilt (Dependency Injection)
  • Coroutines + Flow
  • WorkManager
  • Coil (Image Loading)
  • AppWidget API

☁️  FIREBASE
  • Authentication (Email, Google)
  • Cloud Firestore (NoSQL Database)
  • Cloud Storage (File Storage)
  • Cloud Messaging (Push Notifications)
  • Cloud Functions (Serverless Backend)

🏗️  ARCHITECTURE
  • MVVM (Model-View-ViewModel)
  • Clean Architecture
  • Repository Pattern
  • Reactive Streams (Flow)
  • Single Source of Truth


═══════════════════════════════════════════════════════════════════════
                         SECURITY LAYERS
═══════════════════════════════════════════════════════════════════════

🔒 Firestore Rules
  ✓ Users can only read/write their own data
  ✓ Couple members can only access their couple's collections
  ✓ Authenticated users only

🔒 Storage Rules
  ✓ Couple members can only upload/download their couple's images
  ✓ Path-based security
  ✓ Authenticated users only

🔒 Cloud Functions
  ✓ Server-side validation
  ✓ Secure token handling
  ✓ Input sanitization

🔒 App Security
  ✓ ProGuard obfuscation ready
  ✓ SSL/TLS for all connections
  ✓ No hardcoded secrets


═══════════════════════════════════════════════════════════════════════

Built with ❤️ for long-distance couples
```
