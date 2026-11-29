package com.shary.app.application

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.shary.app.BuildConfig
import com.shary.app.application.session.SessionTimeoutCoordinator
import com.shary.app.infrastructure.services.clipboard.ClipboardCleanupCoordinator
import com.shary.app.infrastructure.services.email.EmailAttachmentCleanupCoordinator
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {
    @Inject lateinit var sessionTimeoutCoordinator: SessionTimeoutCoordinator
    @Inject lateinit var clipboardCleanupCoordinator: ClipboardCleanupCoordinator
    @Inject lateinit var emailAttachmentCleanupCoordinator: EmailAttachmentCleanupCoordinator

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        val appCheckFactory = if (BuildConfig.DEBUG) {
            DebugAppCheckProviderFactory.getInstance()
        } else {
            PlayIntegrityAppCheckProviderFactory.getInstance()
        }
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(appCheckFactory)
        clipboardCleanupCoordinator.start()
        emailAttachmentCleanupCoordinator.start()
        sessionTimeoutCoordinator.start()
    }
}
