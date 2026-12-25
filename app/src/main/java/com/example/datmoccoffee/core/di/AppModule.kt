/* Thành viên 2 (Phạm Quốc Đạt): Cấu hình Hilt DI, khởi tạo Room Database (dat_moc_coffee.db) và Migration v1 -> v2 -> v3. */
package com.example.datmoccoffee.core.di

import android.content.Context
import androidx.room.Room
import com.example.datmoccoffee.data.local.dao.DatMocDao
import com.example.datmoccoffee.data.local.database.DatMocDatabase
import com.example.datmoccoffee.data.repository.DatMocRepositoryImpl
import com.example.datmoccoffee.domain.repository.DatMocRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatMocDatabase(@ApplicationContext context: Context): DatMocDatabase {
        return Room.databaseBuilder(
            context,
            DatMocDatabase::class.java,
            "dat_moc_coffee.db"
        ).addMigrations(object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                for (column in listOf("customerId", "deliveryAddress", "contactPhone", "linesJson")) {
                    db.execSQL("ALTER TABLE orders ADD COLUMN $column TEXT")
                }
                db.execSQL("ALTER TABLE orders ADD COLUMN createdMillis INTEGER")
                db.execSQL("ALTER TABLE orders ADD COLUMN paidMillis INTEGER")
            }
        }, object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE bookings (id TEXT NOT NULL PRIMARY KEY, tableId TEXT NOT NULL, owner TEXT NOT NULL, name TEXT NOT NULL, start INTEGER NOT NULL, guests INTEGER NOT NULL, state TEXT NOT NULL)")
                db.execSQL("CREATE TABLE shop_rules (id TEXT NOT NULL PRIMARY KEY, value TEXT NOT NULL)")
                db.execSQL("UPDATE cafe_tables SET currentOrderTotal = COALESCE((SELECT SUM(totalAmount) FROM orders WHERE tableId=cafe_tables.id AND paidMillis IS NULL AND status NOT IN ('CANCELLED','COMPLETED')),0) WHERE status='OCCUPIED'")
                db.execSQL("UPDATE cafe_tables SET status='PAID' WHERE status='OCCUPIED' AND currentOrderTotal=0")
            }
        }).build()
    }

    @Provides
    fun provideDatMocDao(db: DatMocDatabase): DatMocDao = db.datMocDao()

    @Provides
    @Singleton
    fun provideDatMocRepository(impl: DatMocRepositoryImpl): DatMocRepository = impl
}