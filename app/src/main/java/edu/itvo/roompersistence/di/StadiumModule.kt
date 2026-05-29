package edu.itvo.roompersistence.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import edu.itvo.roompersistence.data.local.dao.StadiumDao
import edu.itvo.roompersistence.data.local.database.AppDatabase
import edu.itvo.roompersistence.data.repository.StadiumRepositoryImpl
import edu.itvo.roompersistence.domain.repository.StadiumRepository
import edu.itvo.roompersistence.domain.usecase.*
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StadiumDaoModule {

    @Provides
    @Singleton
    fun provideStadiumDao(database: AppDatabase): StadiumDao {
        return database.stadiumDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class StadiumRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindStadiumRepository(
        impl: StadiumRepositoryImpl
    ): StadiumRepository
}

@Module
@InstallIn(SingletonComponent::class)
object StadiumUseCaseModule {

    @Provides
    fun provideStadiumUseCases(
        repository: StadiumRepository
    ): StadiumUseCases {
        return StadiumUseCases(
            addStadium = AddStadiumUseCase(repository),
            getStadiums = GetStadiumsUseCase(repository),
            getStadiumById = GetStadiumByIdUseCase(repository),
            updateStadium = UpdateStadiumUseCase(repository),
            deleteStadium = DeleteStadiumUseCase(repository)
        )
    }
}