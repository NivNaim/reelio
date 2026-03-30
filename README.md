# Reelio — אפליקציית דירוג ושיתוף ביקורות סרטים

## תיאור
Reelio היא אפליקציית Android חברתית לדירוג ושיתוף ביקורות סרטים.
משתמשים יכולים לכתוב ביקורות, לדרג סרטים, לצרף תמונות ולשתף עם משתמשים אחרים.
האפליקציה משלבת מידע עשיר מ-TMDB API עם תוכן שנוצר על-ידי המשתמשים.

## ארכיטקטורה
- **MVVM** — Model-View-ViewModel
- **Navigation Component** עם Nav Graph ו-SafeArgs
- **Fragments** בלבד (ללא Activities מרובים)
- **LiveData** לתצפית ראקטיבית
- **Room** — Cache מקומי (אובייקטים + תמונות)
- **Coroutines** — קריאות אסינכרוניות

## טכנולוגיות
| רכיב | טכנולוגיה |
|-------|-----------|
| שפה | Kotlin |
| Auth | Firebase Authentication |
| DB מרוחק | Firebase Firestore |
| אחסון תמונות | Firebase Storage |
| DB מקומי (Cache) | Room (SQLite) |
| REST API חיצוני | TMDB API (Retrofit + Gson) |
| טעינת תמונות | Picasso |
| ניווט | Navigation Component + SafeArgs |
| עיצוב | Material Design 3 |

## מבנה הפרויקט
```
com.example.reelio/
├── ReelioApp.kt              # Application class
├── MainActivity.kt            # Single Activity
├── data/
│   ├── local/
│   │   └── AppDatabase.kt    # Room DB + DAOs
│   ├── remote/
│   │   └── TmdbApiService.kt # Retrofit TMDB API
│   ├── firebase/
│   │   └── FirebaseManagers.kt # Auth, Firestore, Storage
│   └── repository/
│       └── Repositories.kt   # ReviewRepo, MovieRepo, UserRepo
├── model/
│   ├── Review.kt             # Room Entity + Firestore model
│   ├── Movie.kt              # TMDB models + CachedMovie entity
│   └── UserProfile.kt        # User profile model
└── ui/
    ├── auth/                  # Login, Register
    ├── feed/                  # Feed, ReviewAdapter
    ├── myreviews/             # My Reviews (CRUD)
    ├── review/                # Add/Edit Review
    ├── search/                # Search movies (TMDB)
    ├── moviedetail/           # Movie details (TMDB)
    └── profile/               # Profile, Edit Profile
```

## הוראות התקנה

### 1. Firebase Setup
1. צרו פרויקט חדש ב-[Firebase Console](https://console.firebase.google.com/)
2. הוסיפו אפליקציית Android עם package name: `com.example.reelio`
3. הורידו את `google-services.json` ושימו אותו ב-`app/`
4. הפעילו את השירותים הבאים ב-Firebase Console:
   - **Authentication** → Email/Password sign-in
   - **Cloud Firestore** → צרו database
   - **Storage** → הפעילו storage

### Firestore Rules (פיתוח):
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /reviews/{reviewId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update, delete: if request.auth != null && request.auth.uid == resource.data.userId;
    }
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

### Storage Rules (פיתוח):
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
  }
}
```

### 2. TMDB API Key
1. הירשמו ב-[TMDB](https://www.themoviedb.org/signup)
2. קבלו API Key מ-[Settings > API](https://www.themoviedb.org/settings/api)
3. בקובץ `app/build.gradle`, החליפו:
   ```
   buildConfigField "String", "TMDB_API_KEY", "\"YOUR_TMDB_API_KEY_HERE\""
   ```

### 3. Build & Run
```bash
# פתחו ב-Android Studio
# Sync Gradle
# Run on emulator or device (API 26+)
```

## מסכי האפליקציה
1. **Login/Register** — רישום והתחברות עם Firebase Auth
2. **Feed** — רשימת כל הביקורות מכל המשתמשים
3. **My Reviews** — הביקורות שלי עם אפשרות עריכה ומחיקה
4. **Search** — חיפוש סרטים ב-TMDB API
5. **Movie Detail** — פרטי סרט מ-TMDB (פוסטר, תקציר, דירוג, ז'אנר)
6. **Add/Edit Review** — יצירה/עריכת ביקורת (טקסט + דירוג + תמונה)
7. **Profile** — פרופיל משתמש עם אפשרות עריכה
8. **Edit Profile** — עדכון שם ותמונת פרופיל

## קבוצה
2 סטודנטים
# Reelio
