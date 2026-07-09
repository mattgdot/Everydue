package com.app.dailytodo.di

import android.content.Context
import android.content.SharedPreferences
import com.app.dailytodo.data.repository.ListsRepositoryImpl
import com.app.dailytodo.data.repository.SharedPreferencesRepositoryImpl
import com.app.dailytodo.data.repository.UsersRepositoryImpl
import com.app.dailytodo.domain.repository.ListsRepository
import com.app.dailytodo.domain.repository.SharedPreferencesRepository
import com.app.dailytodo.domain.repository.UsersRepository
import com.app.dailytodo.utils.Constants.LISTS_COLLECTION
import com.app.dailytodo.utils.Constants.USERS_COLLECTION
import com.app.dailytodo.utils.Constants.SHARED_PREFERENCES_NAME
import com.google.firebase.Firebase
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.firestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Named("users_ref")
    fun provideUsersRef() = Firebase.firestore.collection(USERS_COLLECTION)

    @Provides
    @Named("lists_ref")
    fun provideListsRef() = Firebase.firestore.collection(LISTS_COLLECTION)

    @Provides
    fun provideSharedPreferences(
        @ApplicationContext context: Context
    ): SharedPreferences = context.applicationContext.getSharedPreferences(
        SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE
    )

    @Provides
    fun provideSharedPreferencesRepository(
        sharedPreferences: SharedPreferences
    ): SharedPreferencesRepository = SharedPreferencesRepositoryImpl(sharedPreferences)

    @Provides
    fun provideUsersRepository(
        @Named("users_ref") usersRef: CollectionReference
    ): UsersRepository = UsersRepositoryImpl(usersRef)

    @Provides
    fun provideListsRepository(
        @Named("lists_ref") listsRef: CollectionReference
    ): ListsRepository = ListsRepositoryImpl(listsRef)
}