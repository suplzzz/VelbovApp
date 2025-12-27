package com.suplz.velbovapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.suplz.velbovapp.data.local.AppDatabase
import com.suplz.velbovapp.data.local.dao.BookingDao
import com.suplz.velbovapp.data.local.dao.ServiceDao
import com.suplz.velbovapp.data.local.dao.UserDao
import com.suplz.velbovapp.data.local.entity.CategoryEntity
import com.suplz.velbovapp.data.local.entity.MasterEntity
import com.suplz.velbovapp.data.local.entity.ServiceEntity
import com.suplz.velbovapp.data.repository.AuthRepositoryImpl
import com.suplz.velbovapp.data.repository.BookingRepositoryImpl
import com.suplz.velbovapp.data.repository.CatalogRepositoryImpl
import com.suplz.velbovapp.data.repository.UserRepositoryImpl
import com.suplz.velbovapp.domain.repository.AuthRepository
import com.suplz.velbovapp.domain.repository.BookingRepository
import com.suplz.velbovapp.domain.repository.CatalogRepository
import com.suplz.velbovapp.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindBookingRepository(impl: BookingRepositoryImpl): BookingRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    companion object {
        @Provides
        @Singleton
        fun provideDatabase(
            @ApplicationContext context: Context,
            serviceDaoProvider: Provider<ServiceDao>
        ): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "beauty_app.db"
            )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            populateDatabase(serviceDaoProvider.get())
                        }
                    }
                })
                .build()
        }

        @Provides
        fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

        @Provides
        fun provideServiceDao(db: AppDatabase): ServiceDao = db.serviceDao()

        @Provides
        fun provideBookingDao(db: AppDatabase): BookingDao = db.bookingDao()

        private suspend fun populateDatabase(dao: ServiceDao) {
            val categories = listOf(
                CategoryEntity(1, "Парикмахерские услуги"),
                CategoryEntity(2, "Маникюр и педикюр"),
                CategoryEntity(3, "Косметология"),
                CategoryEntity(4, "Массаж")
            )
            dao.insertCategories(categories)

            val masters = listOf(
                MasterEntity(1, "Елена Смирнова", 1),
                MasterEntity(2, "Ольга Иванова", 1),
                MasterEntity(3, "Мария Петрова", 2),
                MasterEntity(4, "Анна Сидорова", 3),
                MasterEntity(5, "Дмитрий Волков", 4)
            )
            dao.insertMasters(masters)

            val services = listOf(
                ServiceEntity(0, 1, "Женская стрижка", "Классическая стрижка", "Полный комплекс: мытье, стрижка, укладка.", 1500.0, 60),
                ServiceEntity(0, 1, "Мужская стрижка", "Модельная стрижка", "Мытье головы и модельная стрижка машинкой и ножницами.", 1000.0, 45),
                ServiceEntity(0, 2, "Маникюр с покрытием", "Аппаратный маникюр", "Обработка кутикулы и покрытие гель-лаком.", 2000.0, 90),
                ServiceEntity(0, 3, "Чистка лица", "Ультразвуковая чистка", "Глубокое очищение пор с использованием ультразвука.", 3000.0, 60),
                ServiceEntity(0, 4, "Массаж спины", "Лечебный массаж", "Снятие напряжения и болей в спине.", 2500.0, 45)
            )
            dao.insertServices(services)
        }
    }
}