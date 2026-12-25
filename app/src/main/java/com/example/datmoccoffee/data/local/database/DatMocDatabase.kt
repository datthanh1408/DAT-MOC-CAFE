/* Thành viên 2 (Phạm Quốc Đạt): Khai báo Room Database phiên bản 3 với 6 bảng thực thể của Đạt Mộc Coffee. */
package com.example.datmoccoffee.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.datmoccoffee.data.local.dao.DatMocDao
import com.example.datmoccoffee.data.local.entity.*

@Database(
    entities = [
        ProductEntity::class,
        TableEntity::class,
        OrderEntity::class,
        IngredientEntity::class, Booking::class, ShopRule::class
    ],
    version = 3,
    exportSchema = false
)
abstract class DatMocDatabase : RoomDatabase() {
    abstract fun datMocDao(): DatMocDao
}