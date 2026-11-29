package com.shary.app.infrastructure.di


import android.content.Context
import androidx.datastore.core.DataStore
import com.google.firebase.auth.FirebaseAuth
import com.shary.app.FieldList
import com.shary.app.RequestList
import com.shary.app.UserList
import com.shary.app.core.domain.interfaces.repositories.FieldRepository
import com.shary.app.core.domain.interfaces.repositories.FieldValueHistoryRepository
import com.shary.app.core.domain.interfaces.repositories.ConnectorRepository
import com.shary.app.core.domain.interfaces.repositories.ContactTagRepository
import com.shary.app.core.domain.interfaces.repositories.RequestRepository
import com.shary.app.core.domain.interfaces.repositories.SettingsRepository
import com.shary.app.core.domain.interfaces.repositories.TagRepository
import com.shary.app.core.domain.interfaces.repositories.ThemeRepository
import com.shary.app.core.domain.interfaces.persistance.CredentialsStore
import com.shary.app.core.domain.interfaces.repositories.UserRepository
import com.shary.app.core.domain.interfaces.services.CacheService
import com.shary.app.core.domain.interfaces.services.ClipboardService
import com.shary.app.core.domain.interfaces.security.CryptographyManager
import com.shary.app.core.domain.interfaces.security.FieldCodec
import com.shary.app.core.domain.interfaces.security.VaultKdfMigrator
import com.shary.app.core.domain.interfaces.services.CloudService
import com.shary.app.core.domain.interfaces.services.EmailService
import com.shary.app.core.domain.interfaces.services.JsonFileService
import com.shary.app.infrastructure.persistance.datastore.fieldListDataStore
import com.shary.app.infrastructure.persistance.datastore.requestListDataStore
import com.shary.app.infrastructure.persistance.datastore.userListDataStore
import com.shary.app.infrastructure.persistance.repositories.FieldRepositoryImpl
import com.shary.app.infrastructure.persistance.repositories.FieldValueHistoryRepositoryImpl
import com.shary.app.infrastructure.persistance.repositories.ConnectorRepositoryImpl
import com.shary.app.infrastructure.persistance.repositories.ContactTagRepositoryImpl
import com.shary.app.infrastructure.persistance.repositories.RequestRepositoryImpl
import com.shary.app.infrastructure.persistance.repositories.SettingsRepositoryImpl
import com.shary.app.infrastructure.persistance.repositories.TagRepositoryImpl
import com.shary.app.infrastructure.persistance.repositories.ThemeRepositoryImpl
import com.shary.app.infrastructure.persistance.repositories.UserRepositoryImpl
import com.shary.app.infrastructure.services.cache.SelectionCacheService
import com.shary.app.infrastructure.services.cloud.CloudServiceImpl
import com.shary.app.infrastructure.services.clipboard.ClipboardCleanupCoordinator
import com.shary.app.infrastructure.services.email.EmailAttachmentCleanupCoordinator
import com.shary.app.infrastructure.services.email.EmailAttachmentStore
import com.shary.app.infrastructure.services.email.EmailServiceImpl
import com.shary.app.infrastructure.services.file.JsonFileServiceImpl
import com.shary.app.infrastructure.security.local.LocalVault
import com.shary.app.infrastructure.security.migration.VaultKdfMigratorImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DependenciesContainer {

    // ======== Repositories ========

    @Provides @Singleton
    fun provideFieldListDataStore(
        @ApplicationContext context: Context
    ): DataStore<FieldList> = context.fieldListDataStore


    @Provides @Singleton
    fun provideUserListDataStore(
        @ApplicationContext context: Context
    ): DataStore<UserList> = context.userListDataStore


    @Provides @Singleton
    fun provideRequestListDataStore(
        @ApplicationContext context: Context
    ): DataStore<RequestList> = context.requestListDataStore

    @Provides @Singleton
    fun provideVaultKdfMigrator(
        crypto: CryptographyManager,
        vault: LocalVault,
        credentialsStore: CredentialsStore,
        fieldDataStore: DataStore<FieldList>,
        requestDataStore: DataStore<RequestList>
    ): VaultKdfMigrator = VaultKdfMigratorImpl(
        crypto = crypto,
        vault = vault,
        credentialsStore = credentialsStore,
        fieldDataStore = fieldDataStore,
        requestDataStore = requestDataStore
    )

    @Provides @Singleton
    fun provideFieldRepository(
        datastore: DataStore<FieldList>,
        codec: FieldCodec
    ): FieldRepository = FieldRepositoryImpl(datastore, codec)

    @Provides @Singleton
    fun provideFieldValueHistoryRepository(
        @ApplicationContext context: Context,
        codec: FieldCodec
    ): FieldValueHistoryRepository = FieldValueHistoryRepositoryImpl(context, codec)

    @Provides @Singleton fun provideUserRepository(
        datastore: DataStore<UserList>,
    ): UserRepository = UserRepositoryImpl(datastore)

    @Provides @Singleton fun provideRequestRepository(
        datastore: DataStore<RequestList>,
        codec: FieldCodec
    ): RequestRepository = RequestRepositoryImpl(datastore, codec)

    @Provides @Singleton fun provideTagRepository(
        @ApplicationContext context: Context
    ): TagRepository = TagRepositoryImpl(context)

    @Provides @Singleton fun provideContactTagRepository(
        @ApplicationContext context: Context
    ): ContactTagRepository = ContactTagRepositoryImpl(context)

    @Provides @Singleton fun provideThemeRepository(
        @ApplicationContext context: Context
    ): ThemeRepository = ThemeRepositoryImpl(context)

    @Provides @Singleton fun provideSettingsRepository(
        @ApplicationContext context: Context
    ): SettingsRepository = SettingsRepositoryImpl(context)

    @Provides @Singleton
    fun provideConnectorRepository(
        @ApplicationContext context: Context
    ): ConnectorRepository = ConnectorRepositoryImpl(context)

    // ======== Services ========

    @Provides @Singleton
    fun provideEmailService(
        @ApplicationContext context: Context,
        jsonFileService: JsonFileService,
        attachmentStore: EmailAttachmentStore,
        cleanupCoordinator: EmailAttachmentCleanupCoordinator
    ): EmailService = EmailServiceImpl(
        context = context,
        jsonFileService = jsonFileService,
        attachmentStore = attachmentStore,
        cleanupCoordinator = cleanupCoordinator
    )

    @Provides @Singleton
    fun provideEmailAttachmentStore(
        @ApplicationContext context: Context
    ): EmailAttachmentStore = EmailAttachmentStore(context)

    @Provides @Singleton
    fun provideEmailAttachmentCleanupCoordinator(
        attachmentStore: EmailAttachmentStore
    ): EmailAttachmentCleanupCoordinator = EmailAttachmentCleanupCoordinator(attachmentStore)

    @Provides @Singleton fun provideCloudService(
        crypto: CryptographyManager,
        firebaseAuth: FirebaseAuth
    ): CloudService = CloudServiceImpl(crypto, firebaseAuth)

    @Provides @Singleton fun provideFileService(
        @ApplicationContext context: Context
    ): JsonFileService = JsonFileServiceImpl(context)

    @Provides @Singleton fun provideSelectionCacheService(
    ): CacheService = SelectionCacheService()

    @Provides @Singleton
    fun provideClipboardService(
        coordinator: ClipboardCleanupCoordinator
    ): ClipboardService = coordinator


    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
}
