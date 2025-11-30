package com.ldrconnect.app.di

import android.content.Context
import com.ldrconnect.app.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        auth: FirebaseAuth,
        firestore: FirebaseFirestore
    ): AuthRepository = AuthRepository(auth, firestore)

    @Provides
    @Singleton
    fun provideUserRepository(
        firestore: FirebaseFirestore
    ): UserRepository = UserRepository(firestore)

    @Provides
    @Singleton
    fun providePairingRepository(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ): PairingRepository = PairingRepository(firestore, auth)

    @Provides
    @Singleton
    fun provideChatRepository(
        firestore: FirebaseFirestore,
        storage: FirebaseStorage,
        auth: FirebaseAuth
    ): ChatRepository = ChatRepository(firestore, storage, auth)

    @Provides
    @Singleton
    fun provideMomentsRepository(
        firestore: FirebaseFirestore,
        storage: FirebaseStorage,
        auth: FirebaseAuth
    ): MomentsRepository = MomentsRepository(firestore, storage, auth)

    @Provides
    @Singleton
    fun provideTasksRepository(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ): TasksRepository = TasksRepository(firestore, auth)

    @Provides
    @Singleton
    fun provideCalendarRepository(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ): CalendarRepository = CalendarRepository(firestore, auth)

    @Provides
    @Singleton
    fun providePromptsRepository(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ): PromptsRepository = PromptsRepository(firestore, auth)

    @Provides
    @Singleton
    fun provideWidgetRepository(
        @ApplicationContext context: Context,
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ): WidgetRepository = WidgetRepository(context, firestore, auth)
}
