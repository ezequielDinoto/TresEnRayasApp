package com.example.tresenrayas.di

import com.example.tresenrayas.data.repository.AuthRepository
import com.example.tresenrayas.data.repository.AuthRepositoryImpl
import com.example.tresenrayas.data.repository.GameRepository
import com.example.tresenrayas.data.repository.GameRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindGameRepository(
        impl: GameRepositoryImpl
    ): GameRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository
}