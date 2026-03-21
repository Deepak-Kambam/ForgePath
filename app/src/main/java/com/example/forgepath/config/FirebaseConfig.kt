package com.example.forgepath.config

/**
 * Firebase configuration stub for JEEPath.
 * 
 * SETUP GUIDE:
 * 1. Create Firebase project at console.firebase.google.com
 * 2. Add Android app with package: com.example.forgepath
 * 3. Download google-services.json → place in app/ directory
 * 4. Add Firebase BOM to build.gradle.kts
 * 5. Initialize in Application class
 * 
 * FIRESTORE SCHEMA:
 * 
 * users/{userId}
 *   - name: String
 *   - email: String
 *   - classLevel: String ("class_11" | "class_12")
 *   - targetExam: String ("jee_main" | "jee_advanced" | "jee")
 *   - currentStreak: Number
 *   - longestStreak: Number
 *   - lastActiveDate: String (ISO)
 *   - totalTestsCompleted: Number
 *   - totalQuestionsSolved: Number
 *   - overallAccuracy: Number
 *   - createdAt: Timestamp
 * 
 * questions/{questionId}
 *   - chapterId: String (ref to chapters)
 *   - subjectId: String
 *   - type: String ("MCQ" | "NUMERICAL" | "SHORT_ANSWER" | "LONG_ANSWER" | "FORMULA_RECALL")
 *   - difficulty: String ("EASY" | "MEDIUM" | "HARD")
 *   - text: String
 *   - options: Array<String>? (MCQ only)
 *   - correctOptionIndex: Number? (MCQ only)
 *   - correctAnswer: String? (Numerical)
 *   - idealAnswer: String? (Short/Long)
 *   - explanation: String
 *   - marks: Number
 *   - negativeMarks: Number
 *   - tags: Array<String>
 * 
 * results/{resultId}
 *   - testId: String
 *   - userId: String
 *   - subjectId: String
 *   - totalQuestions: Number
 *   - correctAnswers: Number
 *   - accuracyPercent: Number
 *   - totalTimeSeconds: Number
 *   - completedAt: Timestamp
 *   - questionResults: Array<Map>
 * 
 * progress/{userId}
 *   - subjectProgress: Map<subjectId, SubjectData>
 *   - dailyStats: Map
 *   - weeklyStats: Map
 *   - updatedAt: Timestamp
 * 
 * formulas/{formulaId}
 *   - chapterId: String
 *   - subjectId: String
 *   - title: String
 *   - formula: String
 *   - description: String
 *   - variables: Map<String, String>
 * 
 * concepts/{conceptId}
 *   - chapterId: String
 *   - subjectId: String
 *   - title: String
 *   - definition: String
 *   - keyPoints: Array<String>
 * 
 * bookmarks/{bookmarkId}
 *   - userId: String
 *   - type: String
 *   - referenceId: String
 *   - createdAt: Timestamp
 * 
 * daily_challenges/{challengeId}
 *   - userId: String
 *   - date: String (ISO)
 *   - isCompleted: Boolean
 *   - score: Number
 *   - completedAt: Timestamp
 * 
 * SECURITY RULES (Firestore):
 * 
 * service cloud.firestore {
 *   match /databases/{database}/documents {
 *     // Users can only read/write their own data
 *     match /users/{userId} {
 *       allow read, write: if request.auth != null && request.auth.uid == userId;
 *     }
 *     
 *     // Questions are readable by all authenticated users
 *     match /questions/{questionId} {
 *       allow read: if request.auth != null;
 *       allow write: if false; // Admin only via Firebase Console
 *     }
 *     
 *     // Results are user-specific
 *     match /results/{resultId} {
 *       allow read, write: if request.auth != null && resource.data.userId == request.auth.uid;
 *     }
 *     
 *     // Progress is user-specific
 *     match /progress/{userId} {
 *       allow read, write: if request.auth != null && request.auth.uid == userId;
 *     }
 *     
 *     // Bookmarks are user-specific
 *     match /bookmarks/{bookmarkId} {
 *       allow read, write: if request.auth != null && resource.data.userId == request.auth.uid;
 *     }
 *   }
 * }
 * 
 * INDEXES NEEDED:
 * - questions: chapterId ASC, difficulty ASC
 * - results: userId ASC, completedAt DESC
 * - bookmarks: userId ASC, createdAt DESC
 * - daily_challenges: userId ASC, date DESC
 */
object FirebaseConfig {

    /**
     * Initialize Firebase.
     * Call this from Application.onCreate()
     */
    fun initialize() {
        // TODO: FirebaseApp.initializeApp(context)
        // TODO: Enable Firestore offline persistence
        // FirebaseFirestore.getInstance().firestoreSettings = firestoreSettings {
        //     isPersistenceEnabled = true
        //     cacheSizeBytes = FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED
        // }
    }

    /**
     * Enable offline support.
     */
    fun enableOfflineMode() {
        // TODO: Firestore offline persistence is enabled by default on Android
        // Configure cache size for offline data
    }

    /**
     * Sync offline data when back online.
     */
    fun syncOfflineData() {
        // TODO: Firestore handles this automatically
        // But we can trigger explicit sync checks
    }
}
