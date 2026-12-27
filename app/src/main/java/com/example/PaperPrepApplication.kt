package com.example

import android.app.Application
import com.example.data.local.PreferencesManager
import com.example.data.repository.QuestionRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

class AppContainer(application: Application) {
    val databaseId: String = application.getString(R.string.firestore_database_id)

    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(databaseId).apply {
            firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                        .build()
                )
                .build()
        }
    }

    val preferencesManager: PreferencesManager by lazy {
        PreferencesManager(application)
    }

    val questionRepository: QuestionRepository by lazy {
        QuestionRepository(firestore)
    }
}

class PaperPrepApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
