package de.robnice.homeshoplist.data.history

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import de.robnice.homeshoplist.data.product.ItemProductLinkEntity
import de.robnice.homeshoplist.data.product.ProductAliasEntity
import de.robnice.homeshoplist.data.product.ScannedProductDao
import de.robnice.homeshoplist.data.product.ScannedProductEntity

@Database(
    entities = [
        ProductHistoryEntity::class,
        ScannedProductEntity::class,
        ProductAliasEntity::class,
        ItemProductLinkEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class ProductHistoryDatabase : RoomDatabase() {

    abstract fun productHistoryDao(): ProductHistoryDao

    abstract fun scannedProductDao(): ScannedProductDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE product_history ADD COLUMN areaKey TEXT")
            }
        }

        /** Barcode scan: products, aliases and links of items to products. */
        internal val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `scanned_product` (" +
                        "`barcode` TEXT NOT NULL, `offName` TEXT, `offBrand` TEXT, `offQuantity` TEXT, " +
                        "`categoryTags` TEXT, `imageUrl` TEXT, `imagePath` TEXT, `fetchedAt` INTEGER NOT NULL, " +
                        "`notFound` INTEGER NOT NULL, `userAreaKey` TEXT, `lastScannedAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`barcode`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `product_alias` (" +
                        "`barcode` TEXT NOT NULL, `normalized` TEXT NOT NULL, `text` TEXT NOT NULL, " +
                        "`useCount` INTEGER NOT NULL, `lastUsedAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`barcode`, `normalized`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `item_product_link` (" +
                        "`itemUid` TEXT NOT NULL, `listEntityId` TEXT NOT NULL, `barcode` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`itemUid`))"
                )
            }
        }

        /** Uncropped photo of a scanned product. */
        internal val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `scanned_product` ADD COLUMN `photoUrl` TEXT")
            }
        }

        /** The database of the association that has a scanned product (non-food products). */
        internal val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `scanned_product` ADD COLUMN `productType` TEXT")
            }
        }

        @Volatile
        private var instance: ProductHistoryDatabase? = null

        fun getInstance(context: Context): ProductHistoryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProductHistoryDatabase::class.java,
                    "product_history.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { instance = it }
            }
    }
}
