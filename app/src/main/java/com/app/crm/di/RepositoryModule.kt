package com.app.crm.di

import com.app.crm.data.repository.AppointmentRepositoryImpl
import com.app.crm.data.repository.AuthRepositoryImpl
import com.app.crm.data.repository.ClientRepositoryImpl
import com.app.crm.domain.repository.AppointmentRepository
import com.app.crm.domain.repository.AuthRepository
import com.app.crm.domain.repository.ClientRepository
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
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindClientRepository(impl: ClientRepositoryImpl): ClientRepository

    @Binds
    @Singleton
    abstract fun bindAppointmentRepository(impl: AppointmentRepositoryImpl): AppointmentRepository
}