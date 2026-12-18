package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.ConcurrentHashMap

@Entity(tableName = "egg_user")
data class EggUserEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String,
    val roleTitle: String,
    val businessName: String,
    val godownCases: Long,
    val godownLoosePieces: Long,
    val vanCases: Long,
    val vanLoosePieces: Long,
    val monthlyProfitTarget: Long
)

@Entity(tableName = "shops")
data class ShopEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val routeName: String,
    val phone: String,
    val dueAmount: Long,
    val distanceMeters: Long
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val txType: String,
    val shopId: String?,
    val shopName: String,
    val casesCount: Long,
    val piecesCount: Long,
    val ratePerCase: Long,
    val totalAmount: Long,
    val paidAmount: Long,
    val dueAmount: Long,
    val profitAmount: Long,
    val status: String,
    val synced: Boolean,
    val note: String?,
    val dateKey: String,
    val monthKey: String,
    val createdAtMillis: Long
)

@Entity(
    tableName = "capital_entries",
    indices = [
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["supplierId"]),
        Index(value = ["stockPurchaseId"]),
        Index(value = ["dateKey"])
    ]
)
data class CapitalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val entryType: String,
    val direction: String,
    val amount: Long,
    val sourceOrReason: String,
    val note: String,
    val paymentMethod: String,
    val supplierId: Long?,
    val supplierName: String,
    val stockPurchaseId: Long?,
    val chalanNumber: String,
    val referenceCode: String,
    val idempotencyKey: String,
    val isDeleted: Boolean = false,
    val dateKey: String,
    val timestampMillis: Long,
    val syncStatus: String = "PENDING"
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val phone: String,
    val address: String,
    val totalPurchasedAmount: Long,
    val totalPaidAmount: Long,
    val dueAmount: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "farm_stock_purchases",
    indices = [
        Index(value = ["idempotencyKey"], unique = true),
        Index(value = ["supplierId"]),
        Index(value = ["dateKey"])
    ]
)
data class FarmStockPurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val chalanNumber: String,
    val supplierId: Long,
    val supplierName: String,
    val casesCount: Long,
    val loosePieces: Long,
    val piecesPerCase: Long,
    val totalPieces: Long,
    val pricePerEggPoisha: Long,
    val totalPurchaseCost: Long,
    val paidAgainstChalan: Long,
    val dueAgainstChalan: Long,
    val note: String,
    val isDeleted: Boolean = false,
    val dateKey: String,
    val timestampMillis: Long,
    val idempotencyKey: String
)

@Entity(tableName = "capital_audit_logs")
data class CapitalAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val targetType: String,
    val targetId: Long,
    val actionType: String,
    val summary: String,
    val oldAmount: Long?,
    val newAmount: Long?,
    val timestampMillis: Long
)

@Dao
interface EggSupplyDao {
    @Query("SELECT * FROM egg_user WHERE id = 1 LIMIT 1")
    fun observeUser(): Flow<EggUserEntity?>

    @Query("SELECT * FROM egg_user WHERE id = 1 LIMIT 1")
    suspend fun getUserOnce(): EggUserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: EggUserEntity)

    @Query("SELECT * FROM shops ORDER BY distanceMeters ASC")
    fun observeShops(): Flow<List<ShopEntity>>

    @Query("SELECT * FROM shops WHERE id = :shopId LIMIT 1")
    suspend fun getShopById(shopId: Long): ShopEntity?

    @Query("SELECT * FROM shops WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findShopByName(name: String): ShopEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShop(shop: ShopEntity): Long

    @Query("UPDATE shops SET dueAmount = :dueAmount WHERE id = :shopId")
    suspend fun updateShopDue(shopId: Long, dueAmount: Long)

    @Query("UPDATE shops SET name = :name, routeName = :routeName, phone = :phone, dueAmount = :dueAmount WHERE id = :shopId")
    suspend fun updateShopDetails(shopId: Long, name: String, routeName: String, phone: String, dueAmount: Long)

    @Query("DELETE FROM shops WHERE id = :shopId")
    suspend fun deleteShop(shopId: Long)

    @Query("SELECT * FROM transactions WHERE id = :txId LIMIT 1")
    suspend fun getTransactionById(txId: Long): TransactionEntity?

    @Query(
        """
        UPDATE transactions
        SET shopName = :shopName,
            casesCount = :casesCount,
            piecesCount = :piecesCount,
            ratePerCase = :ratePerCase,
            totalAmount = :totalAmount,
            paidAmount = :paidAmount,
            dueAmount = :dueAmount,
            profitAmount = :profitAmount,
            note = :note,
            dateKey = :dateKey,
            monthKey = :monthKey
        WHERE id = :txId
        """
    )
    suspend fun updateTransactionFields(
        txId: Long,
        shopName: String,
        casesCount: Long,
        piecesCount: Long,
        ratePerCase: Long,
        totalAmount: Long,
        paidAmount: Long,
        dueAmount: Long,
        profitAmount: Long,
        note: String?,
        dateKey: String,
        monthKey: String
    )

    @Query("DELETE FROM transactions WHERE id = :txId")
    suspend fun deleteTransaction(txId: Long)

    @Query("DELETE FROM capital_entries WHERE referenceCode = :refCode")
    suspend fun deleteCapitalEntriesByReference(refCode: String)

    @Query("UPDATE capital_entries SET amount = :amount, note = :note, dateKey = :dateKey WHERE referenceCode = :refCode")
    suspend fun updateCapitalEntryByReference(refCode: String, amount: Long, note: String, dateKey: String)

    @Query("DELETE FROM capital_entries WHERE supplierId = :supplierId")
    suspend fun deleteCapitalEntriesForSupplier(supplierId: Long)

    @Query("DELETE FROM farm_stock_purchases WHERE supplierId = :supplierId")
    suspend fun deletePurchasesForSupplier(supplierId: Long)

    @Query("DELETE FROM suppliers WHERE id = :supplierId")
    suspend fun deleteSupplier(supplierId: Long)

    @Query("SELECT * FROM transactions ORDER BY createdAtMillis DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: TransactionEntity): Long

    @Query("SELECT * FROM shops ORDER BY distanceMeters ASC")
    suspend fun getAllShopsOnce(): List<ShopEntity>

    @Query("SELECT * FROM transactions ORDER BY createdAtMillis DESC")
    suspend fun getAllTransactionsOnce(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE txType = 'ORDER' AND dueAmount > 0 AND shopId = :shopId ORDER BY createdAtMillis ASC")
    suspend fun getDueOrderTransactionsForShopId(shopId: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE txType = 'ORDER' AND dueAmount > 0 AND LOWER(TRIM(shopName)) = LOWER(TRIM(:shopName)) ORDER BY createdAtMillis ASC")
    suspend fun getDueOrderTransactionsForShopName(shopName: String): List<TransactionEntity>

    @Query("UPDATE transactions SET dueAmount = :dueAmount WHERE id = :txId")
    suspend fun updateTransactionDueAmount(txId: Long, dueAmount: Long)

    @Query("SELECT * FROM transactions WHERE synced = 0")
    suspend fun getUnsyncedTransactionsOnce(): List<TransactionEntity>

    @Query("UPDATE transactions SET status = :status, synced = 0 WHERE id = :txId")
    suspend fun updateTransactionStatus(txId: Long, status: String)

    @Query("UPDATE transactions SET synced = 1 WHERE synced = 0")
    suspend fun markAllSynced()

    @Query("UPDATE transactions SET synced = 1 WHERE id = :txId")
    suspend fun markTransactionSynced(txId: Long)

    // --- Capital, Suppliers, Farm Stock Purchases & Audit Trail ---

    @Query("SELECT * FROM capital_entries WHERE isDeleted = 0 ORDER BY dateKey DESC, timestampMillis DESC")
    fun observeCapitalEntries(): Flow<List<CapitalEntryEntity>>

    @Query("SELECT * FROM capital_entries WHERE id = :id LIMIT 1")
    suspend fun getCapitalEntryById(id: Long): CapitalEntryEntity?

    @Query("SELECT * FROM capital_entries WHERE idempotencyKey = :key LIMIT 1")
    suspend fun getCapitalEntryByIdempotencyKey(key: String): CapitalEntryEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCapitalEntry(entry: CapitalEntryEntity): Long

    @Query(
        """
        UPDATE capital_entries
        SET amount = :amount,
            sourceOrReason = :sourceOrReason,
            note = :note,
            paymentMethod = :paymentMethod,
            dateKey = :dateKey,
            syncStatus = 'PENDING'
        WHERE id = :id
        """
    )
    suspend fun updateCapitalEntryFields(
        id: Long,
        amount: Long,
        sourceOrReason: String,
        note: String,
        paymentMethod: String,
        dateKey: String
    )

    @Query("UPDATE capital_entries SET isDeleted = 1, syncStatus = 'PENDING' WHERE id = :id")
    suspend fun softDeleteCapitalEntry(id: Long)

    @Query("UPDATE capital_entries SET isDeleted = 1, syncStatus = 'PENDING' WHERE stockPurchaseId = :purchaseId")
    suspend fun softDeleteCapitalEntriesForPurchase(purchaseId: Long)

    @Query("UPDATE capital_entries SET syncStatus = 'SYNCED' WHERE syncStatus != 'SYNCED'")
    suspend fun markAllCapitalSynced()

    @Query("SELECT COALESCE(SUM(amount), 0) FROM capital_entries WHERE isDeleted = 0 AND supplierId = :supplierId AND entryType = 'FARM_PAYMENT'")
    suspend fun sumActivePaymentsForSupplier(supplierId: Long): Long

    @Query("SELECT COALESCE(SUM(amount), 0) FROM capital_entries WHERE isDeleted = 0 AND stockPurchaseId = :purchaseId AND entryType = 'FARM_PAYMENT'")
    suspend fun sumActivePaymentsForPurchase(purchaseId: Long): Long

    @Query("SELECT * FROM capital_entries WHERE syncStatus != 'SYNCED'")
    suspend fun getPendingCapitalEntriesOnce(): List<CapitalEntryEntity>

    @Query("SELECT * FROM capital_entries")
    suspend fun getAllCapitalEntriesOnce(): List<CapitalEntryEntity>

    @Query("UPDATE capital_entries SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markCapitalEntrySynced(id: Long)

    @Query("SELECT * FROM suppliers ORDER BY dueAmount DESC, updatedAtMillis DESC")
    fun observeSuppliers(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers")
    suspend fun getAllSuppliersOnce(): List<SupplierEntity>

    @Query("SELECT * FROM suppliers WHERE id = :id LIMIT 1")
    suspend fun getSupplierById(id: Long): SupplierEntity?

    @Query("SELECT * FROM suppliers WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findSupplierByName(name: String): SupplierEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSupplier(supplier: SupplierEntity): Long

    @Query(
        """
        UPDATE suppliers
        SET totalPurchasedAmount = :totalPurchased,
            totalPaidAmount = :totalPaid,
            dueAmount = :dueAmount,
            updatedAtMillis = :updatedAtMillis
        WHERE id = :supplierId
        """
    )
    suspend fun updateSupplierTotals(
        supplierId: Long,
        totalPurchased: Long,
        totalPaid: Long,
        dueAmount: Long,
        updatedAtMillis: Long
    )

    @Query("SELECT * FROM farm_stock_purchases WHERE isDeleted = 0 ORDER BY dateKey DESC, timestampMillis DESC")
    fun observeFarmStockPurchases(): Flow<List<FarmStockPurchaseEntity>>

    @Query("SELECT * FROM farm_stock_purchases WHERE id = :id LIMIT 1")
    suspend fun getFarmStockPurchaseById(id: Long): FarmStockPurchaseEntity?

    @Query("SELECT * FROM farm_stock_purchases WHERE idempotencyKey = :key LIMIT 1")
    suspend fun getFarmStockPurchaseByIdempotencyKey(key: String): FarmStockPurchaseEntity?

    @Query("SELECT * FROM farm_stock_purchases WHERE isDeleted = 0 AND supplierId = :supplierId ORDER BY timestampMillis ASC")
    suspend fun getActivePurchasesForSupplier(supplierId: Long): List<FarmStockPurchaseEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFarmStockPurchase(purchase: FarmStockPurchaseEntity): Long

    @Query(
        """
        UPDATE farm_stock_purchases
        SET chalanNumber = :chalanNumber,
            casesCount = :casesCount,
            loosePieces = :loosePieces,
            piecesPerCase = :piecesPerCase,
            totalPieces = :totalPieces,
            pricePerEggPoisha = :pricePerEggPoisha,
            totalPurchaseCost = :totalPurchaseCost,
            note = :note,
            dateKey = :dateKey
        WHERE id = :id
        """
    )
    suspend fun updateFarmStockPurchaseFields(
        id: Long,
        chalanNumber: String,
        casesCount: Long,
        loosePieces: Long,
        piecesPerCase: Long,
        totalPieces: Long,
        pricePerEggPoisha: Long,
        totalPurchaseCost: Long,
        note: String,
        dateKey: String
    )

    @Query("UPDATE farm_stock_purchases SET paidAgainstChalan = :paid, dueAgainstChalan = :due WHERE id = :purchaseId")
    suspend fun updatePurchasePaidAndDue(purchaseId: Long, paid: Long, due: Long)

    @Query("UPDATE farm_stock_purchases SET isDeleted = 1 WHERE id = :id")
    suspend fun softDeleteFarmStockPurchase(id: Long)

    @Query("SELECT COALESCE(SUM(totalPurchaseCost), 0) FROM farm_stock_purchases WHERE isDeleted = 0 AND supplierId = :supplierId")
    suspend fun sumActivePurchasesForSupplier(supplierId: Long): Long

    @Query("SELECT * FROM farm_stock_purchases")
    suspend fun getAllFarmStockPurchasesOnce(): List<FarmStockPurchaseEntity>

    @Query("SELECT * FROM capital_audit_logs ORDER BY timestampMillis DESC")
    fun observeCapitalAuditLogs(): Flow<List<CapitalAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: CapitalAuditLogEntity): Long
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `capital_entries` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `entryType` TEXT NOT NULL,
                `direction` TEXT NOT NULL,
                `amount` INTEGER NOT NULL,
                `sourceOrReason` TEXT NOT NULL,
                `note` TEXT NOT NULL,
                `paymentMethod` TEXT NOT NULL,
                `supplierId` INTEGER,
                `supplierName` TEXT NOT NULL,
                `stockPurchaseId` INTEGER,
                `chalanNumber` TEXT NOT NULL,
                `referenceCode` TEXT NOT NULL,
                `idempotencyKey` TEXT NOT NULL,
                `isDeleted` INTEGER NOT NULL DEFAULT 0,
                `dateKey` TEXT NOT NULL,
                `timestampMillis` INTEGER NOT NULL,
                `syncStatus` TEXT NOT NULL DEFAULT 'PENDING'
            )
            """.trimIndent()
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_capital_entries_idempotencyKey` ON `capital_entries` (`idempotencyKey`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_capital_entries_supplierId` ON `capital_entries` (`supplierId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_capital_entries_stockPurchaseId` ON `capital_entries` (`stockPurchaseId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_capital_entries_dateKey` ON `capital_entries` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `suppliers` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `phone` TEXT NOT NULL,
                `address` TEXT NOT NULL,
                `totalPurchasedAmount` INTEGER NOT NULL,
                `totalPaidAmount` INTEGER NOT NULL,
                `dueAmount` INTEGER NOT NULL,
                `updatedAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `farm_stock_purchases` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `chalanNumber` TEXT NOT NULL,
                `supplierId` INTEGER NOT NULL,
                `supplierName` TEXT NOT NULL,
                `casesCount` INTEGER NOT NULL,
                `loosePieces` INTEGER NOT NULL,
                `piecesPerCase` INTEGER NOT NULL,
                `totalPieces` INTEGER NOT NULL,
                `pricePerEggPoisha` INTEGER NOT NULL,
                `totalPurchaseCost` INTEGER NOT NULL,
                `paidAgainstChalan` INTEGER NOT NULL,
                `dueAgainstChalan` INTEGER NOT NULL,
                `note` TEXT NOT NULL,
                `isDeleted` INTEGER NOT NULL DEFAULT 0,
                `dateKey` TEXT NOT NULL,
                `timestampMillis` INTEGER NOT NULL,
                `idempotencyKey` TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_farm_stock_purchases_idempotencyKey` ON `farm_stock_purchases` (`idempotencyKey`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_farm_stock_purchases_supplierId` ON `farm_stock_purchases` (`supplierId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_farm_stock_purchases_dateKey` ON `farm_stock_purchases` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `capital_audit_logs` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `targetType` TEXT NOT NULL,
                `targetId` INTEGER NOT NULL,
                `actionType` TEXT NOT NULL,
                `summary` TEXT NOT NULL,
                `oldAmount` INTEGER,
                `newAmount` INTEGER,
                `timestampMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

@Database(
    entities = [
        EggUserEntity::class,
        ShopEntity::class,
        TransactionEntity::class,
        CapitalEntryEntity::class,
        SupplierEntity::class,
        FarmStockPurchaseEntity::class,
        CapitalAuditLogEntity::class,
        CatalogProductEntity::class,
        StockMovementEntity::class,
        BrokenEggEntity::class,
        DamageReturnEntity::class,
        HouseholdSaleEntity::class,
        BakiLedgerEntity::class,
        PersonalLedgerEntity::class,
        RoutePlanEntity::class,
        RoutePlanShopEntity::class,
        WorkerEntity::class,
        WorkerAttendanceEntity::class,
        ActivityLogEntity::class,
        AppSettingsEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class EggLocalDatabase : RoomDatabase() {
    abstract fun eggSupplyDao(): EggSupplyDao
    abstract fun srCompanionDao(): SrCompanionDao

    companion object {
        private val INSTANCES = ConcurrentHashMap<String, EggLocalDatabase>()

        fun getInstance(context: Context, userId: String = "default"): EggLocalDatabase {
            val safeKey = userId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "default" }
            return INSTANCES[safeKey] ?: synchronized(this) {
                INSTANCES[safeKey] ?: Room.databaseBuilder(
                    context.applicationContext,
                    EggLocalDatabase::class.java,
                    if (safeKey == "default") "milon_egg_supply.db" else "milon_egg_supply_${safeKey}.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCES[safeKey] = it }
            }
        }
    }
}
