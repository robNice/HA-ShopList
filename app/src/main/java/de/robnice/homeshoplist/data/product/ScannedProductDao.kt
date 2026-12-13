package de.robnice.homeshoplist.data.product

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface ScannedProductDao {

    @Query("SELECT * FROM scanned_product WHERE barcode = :barcode LIMIT 1")
    suspend fun getProduct(barcode: String): ScannedProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(entity: ScannedProductEntity)

    @Query("SELECT * FROM scanned_product")
    suspend fun getAllProducts(): List<ScannedProductEntity>

    @Query("UPDATE scanned_product SET lastScannedAt = :timestamp WHERE barcode = :barcode")
    suspend fun markScanned(barcode: String, timestamp: Long)

    @Query("UPDATE scanned_product SET userAreaKey = :areaKey WHERE barcode = :barcode")
    suspend fun updateUserArea(barcode: String, areaKey: String?)

    @Query(
        """
        SELECT * FROM product_alias
        WHERE barcode = :barcode
        ORDER BY lastUsedAt DESC, useCount DESC
        """
    )
    suspend fun getAliases(barcode: String): List<ProductAliasEntity>

    @Query("SELECT * FROM product_alias WHERE barcode = :barcode AND normalized = :normalized LIMIT 1")
    suspend fun getAlias(barcode: String, normalized: String): ProductAliasEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlias(entity: ProductAliasEntity)

    @Query("DELETE FROM product_alias WHERE barcode = :barcode AND normalized = :normalized")
    suspend fun deleteAlias(barcode: String, normalized: String)

    /** Products that have [normalized] as an alias, the most recently used alias first. */
    @Query("SELECT * FROM product_alias WHERE normalized = :normalized ORDER BY lastUsedAt DESC")
    suspend fun findAliases(normalized: String): List<ProductAliasEntity>

    @Query("SELECT COUNT(*) FROM product_alias WHERE barcode = :barcode")
    suspend fun countAliases(barcode: String): Int

    @Query("SELECT * FROM item_product_link WHERE itemUid = :itemUid LIMIT 1")
    suspend fun getLink(itemUid: String): ItemProductLinkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLink(entity: ItemProductLinkEntity)

    @Query("DELETE FROM item_product_link WHERE itemUid = :itemUid")
    suspend fun deleteLink(itemUid: String)

    @Query("SELECT COUNT(*) FROM item_product_link WHERE barcode = :barcode")
    suspend fun countLinks(barcode: String): Int

    @Query("DELETE FROM scanned_product WHERE barcode = :barcode")
    suspend fun deleteProductRow(barcode: String)

    @Query("DELETE FROM product_alias WHERE barcode = :barcode")
    suspend fun deleteAliasesOf(barcode: String)

    @Query("DELETE FROM item_product_link WHERE barcode = :barcode")
    suspend fun deleteLinksOf(barcode: String)

    /** Removes a product with its aliases and links. */
    @Transaction
    suspend fun deleteProduct(barcode: String) {
        deleteAliasesOf(barcode)
        deleteLinksOf(barcode)
        deleteProductRow(barcode)
    }
}
