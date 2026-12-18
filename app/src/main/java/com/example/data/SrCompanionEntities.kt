package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "catalog_products")
data class CatalogProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val eggSize: String = "",
    val eggQuality: String = "",
    val imagePath: String = "",
    val unitLabel: String = "পিস",
    val cartonSize: Long = 30L,
    val purchasePricePerCase: Long = 290L,
    val wholesalePricePerCase: Long = 310L,
    val retailPricePerCase: Long = 325L,
    val stockPieces: Long = 0L,
    val lowStockThreshold: Long = 150L,
    val offerText: String = "",
    val isActive: Boolean = true
)

@Entity(
    tableName = "stock_movements",
    indices = [Index(value = ["dateKey"]), Index(value = ["productId"])]
)
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productId: Long? = null,
    val productName: String,
    val movementType: String,
    val piecesDelta: Long,
    val note: String = "",
    val dateKey: String,
    val createdAtMillis: Long
)

@Entity(
    tableName = "broken_eggs",
    indices = [Index(value = ["dateKey"])]
)
data class BrokenEggEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productId: Long? = null,
    val productName: String,
    val quantity: Long,
    val costLoss: Long,
    val soldQuantity: Long = 0L,
    val recoveryAmount: Long = 0L,
    val status: String = "UNSOLD",
    val note: String = "",
    val dateKey: String,
    val createdAtMillis: Long
)

@Entity(
    tableName = "damage_returns",
    indices = [Index(value = ["dateKey"])]
)
data class DamageReturnEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val damageType: String,
    val productId: Long? = null,
    val productName: String,
    val shopName: String = "",
    val quantity: Long,
    val lossAmount: Long,
    val note: String = "",
    val dateKey: String,
    val createdAtMillis: Long
)

@Entity(
    tableName = "household_sales",
    indices = [Index(value = ["dateKey"])]
)
data class HouseholdSaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val customerName: String,
    val phone: String = "",
    val productId: Long? = null,
    val productName: String,
    val quantity: Long,
    val unitRate: Long,
    val totalAmount: Long,
    val paidAmount: Long,
    val dueAmount: Long,
    val profitAmount: Long,
    val note: String = "",
    val dateKey: String,
    val createdAtMillis: Long
)

@Entity(
    tableName = "baki_ledger_entries",
    indices = [Index(value = ["shopId"]), Index(value = ["dateKey"])]
)
data class BakiLedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val shopId: Long? = null,
    val shopName: String,
    val dateKey: String,
    val casesCount: Long,
    val piecesCount: Long,
    val ratePerCase: Long,
    val totalAmount: Long,
    val paidAmount: Long = 0L,
    val note: String = "",
    val createdAtMillis: Long
)

@Entity(
    tableName = "personal_ledger_entries",
    indices = [Index(value = ["dateKey"])]
)
data class PersonalLedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val direction: String,
    val personName: String,
    val phone: String = "",
    val amount: Long,
    val settledAmount: Long = 0L,
    val isSettled: Boolean = false,
    val note: String = "",
    val dateKey: String,
    val createdAtMillis: Long
)

@Entity(tableName = "route_plans")
data class RoutePlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val area: String,
    val dateKey: String,
    val createdAtMillis: Long
)

@Entity(
    tableName = "route_plan_shops",
    indices = [Index(value = ["routePlanId"])]
)
data class RoutePlanShopEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val routePlanId: Long,
    val shopId: Long,
    val shopName: String,
    val phone: String = "",
    val areaName: String = "",
    val visited: Boolean = false,
    val visitedAtMillis: Long? = null,
    val sequenceOrder: Int = 0
)

@Entity(tableName = "workers")
data class WorkerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val designation: String = "ডেলিভারি সহকারী",
    val phone: String = "",
    val address: String = "",
    val startDateKey: String = "",
    val monthlySalary: Long = 0L,
    val allowance: Long = 0L,
    val advanceTaken: Long = 0L,
    val deduction: Long = 0L,
    val isActive: Boolean = true
)

@Entity(
    tableName = "worker_attendance",
    indices = [
        Index(value = ["workerId", "dateKey"], unique = true),
        Index(value = ["monthKey"])
    ]
)
data class WorkerAttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val workerId: Long,
    val dateKey: String,
    val monthKey: String,
    val status: String,
    val note: String = ""
)

@Entity(
    tableName = "activity_logs",
    indices = [Index(value = ["dateKey"])]
)
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String,
    val title: String,
    val detail: String = "",
    val phone: String = "",
    val dateKey: String,
    val createdAtMillis: Long
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val caseCommissionRate: Long = 0L,
    val caseCommissionThreshold: Long = 100L,
    val manualCasesToday: Long = -1L,
    val manualCasesDateKey: String = "",
    val businessPhone: String = "01610340207",
    val businessAddress: String = "ঢাকা ডিস্ট্রিবিউশন পয়েন্ট",
    val catalogSeeded: Boolean = false,
    val archivedMemoIdsCsv: String = ""
)

@Dao
interface SrCompanionDao {
    // App Settings
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    // Catalog Products
    @Query("SELECT * FROM catalog_products ORDER BY id ASC")
    fun observeCatalogProducts(): Flow<List<CatalogProductEntity>>

    @Query("SELECT * FROM catalog_products ORDER BY id ASC")
    suspend fun getAllCatalogProductsOnce(): List<CatalogProductEntity>

    @Query("SELECT * FROM catalog_products WHERE id = :id LIMIT 1")
    suspend fun getCatalogProductById(id: Long): CatalogProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCatalogProduct(product: CatalogProductEntity): Long

    @Query("UPDATE catalog_products SET stockPieces = :newStockPieces WHERE id = :productId")
    suspend fun updateProductStock(productId: Long, newStockPieces: Long)

    @Query("DELETE FROM catalog_products WHERE id = :id")
    suspend fun deleteCatalogProduct(id: Long)

    // Stock Movements
    @Query("SELECT * FROM stock_movements ORDER BY createdAtMillis DESC")
    fun observeStockMovements(): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movements ORDER BY createdAtMillis DESC")
    suspend fun getAllStockMovementsOnce(): List<StockMovementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockMovement(movement: StockMovementEntity): Long

    // Broken Eggs
    @Query("SELECT * FROM broken_eggs ORDER BY createdAtMillis DESC")
    fun observeBrokenEggs(): Flow<List<BrokenEggEntity>>

    @Query("SELECT * FROM broken_eggs ORDER BY createdAtMillis DESC")
    suspend fun getAllBrokenEggsOnce(): List<BrokenEggEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrokenEgg(item: BrokenEggEntity): Long

    @Query("UPDATE broken_eggs SET soldQuantity = :soldQty, recoveryAmount = :recoveryAmt, status = :status WHERE id = :id")
    suspend fun updateBrokenEggSale(id: Long, soldQty: Long, recoveryAmt: Long, status: String)

    @Query("SELECT * FROM broken_eggs WHERE id = :id LIMIT 1")
    suspend fun getBrokenEggById(id: Long): BrokenEggEntity?

    @Query("DELETE FROM broken_eggs WHERE id = :id")
    suspend fun deleteBrokenEgg(id: Long)

    // Damage & Returns
    @Query("SELECT * FROM damage_returns ORDER BY createdAtMillis DESC")
    fun observeDamageReturns(): Flow<List<DamageReturnEntity>>

    @Query("SELECT * FROM damage_returns ORDER BY createdAtMillis DESC")
    suspend fun getAllDamageReturnsOnce(): List<DamageReturnEntity>

    @Query("SELECT * FROM damage_returns WHERE id = :id LIMIT 1")
    suspend fun getDamageReturnById(id: Long): DamageReturnEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDamageReturn(item: DamageReturnEntity): Long

    @Query("DELETE FROM damage_returns WHERE id = :id")
    suspend fun deleteDamageReturn(id: Long)

    // Household Sales
    @Query("SELECT * FROM household_sales ORDER BY createdAtMillis DESC")
    fun observeHouseholdSales(): Flow<List<HouseholdSaleEntity>>

    @Query("SELECT * FROM household_sales ORDER BY createdAtMillis DESC")
    suspend fun getAllHouseholdSalesOnce(): List<HouseholdSaleEntity>

    @Query("SELECT * FROM household_sales WHERE id = :id LIMIT 1")
    suspend fun getHouseholdSaleById(id: Long): HouseholdSaleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHouseholdSale(sale: HouseholdSaleEntity): Long

    @Query("UPDATE household_sales SET paidAmount = :paid, dueAmount = :due WHERE id = :id")
    suspend fun updateHouseholdSalePayment(id: Long, paid: Long, due: Long)

    @Query("DELETE FROM household_sales WHERE id = :id")
    suspend fun deleteHouseholdSale(id: Long)

    // Baki Ledger
    @Query("SELECT * FROM baki_ledger_entries ORDER BY createdAtMillis DESC")
    fun observeBakiEntries(): Flow<List<BakiLedgerEntity>>

    @Query("SELECT * FROM baki_ledger_entries ORDER BY createdAtMillis DESC")
    suspend fun getAllBakiEntriesOnce(): List<BakiLedgerEntity>

    @Query("SELECT * FROM baki_ledger_entries WHERE paidAmount < totalAmount AND shopId = :shopId ORDER BY createdAtMillis ASC")
    suspend fun getOpenBakiEntriesForShopId(shopId: Long): List<BakiLedgerEntity>

    @Query("SELECT * FROM baki_ledger_entries WHERE paidAmount < totalAmount AND LOWER(TRIM(shopName)) = LOWER(TRIM(:shopName)) ORDER BY createdAtMillis ASC")
    suspend fun getOpenBakiEntriesForShopName(shopName: String): List<BakiLedgerEntity>

    @Query("UPDATE baki_ledger_entries SET paidAmount = :paidAmount WHERE id = :id")
    suspend fun updateBakiPaidAmount(id: Long, paidAmount: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBakiEntry(entry: BakiLedgerEntity): Long

    @Query("SELECT * FROM baki_ledger_entries WHERE id = :id LIMIT 1")
    suspend fun getBakiEntryById(id: Long): BakiLedgerEntity?

    @Query("DELETE FROM baki_ledger_entries WHERE id = :id")
    suspend fun deleteBakiEntry(id: Long)

    @Query("DELETE FROM baki_ledger_entries WHERE shopId = :shopId OR LOWER(TRIM(shopName)) = LOWER(TRIM(:shopName))")
    suspend fun deleteBakiEntriesForShop(shopId: Long, shopName: String)

    // Personal Ledger
    @Query("SELECT * FROM personal_ledger_entries ORDER BY createdAtMillis DESC")
    fun observePersonalEntries(): Flow<List<PersonalLedgerEntity>>

    @Query("SELECT * FROM personal_ledger_entries ORDER BY createdAtMillis DESC")
    suspend fun getAllPersonalEntriesOnce(): List<PersonalLedgerEntity>

    @Query("SELECT * FROM personal_ledger_entries WHERE id = :id LIMIT 1")
    suspend fun getPersonalEntryById(id: Long): PersonalLedgerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalEntry(entry: PersonalLedgerEntity): Long

    @Query("DELETE FROM personal_ledger_entries WHERE id = :id")
    suspend fun deletePersonalEntry(id: Long)

    // Route Planner
    @Query("SELECT * FROM route_plans ORDER BY createdAtMillis DESC")
    fun observeRoutePlans(): Flow<List<RoutePlanEntity>>

    @Query("SELECT * FROM route_plan_shops ORDER BY sequenceOrder ASC, id ASC")
    fun observeRoutePlanShops(): Flow<List<RoutePlanShopEntity>>

    @Query("SELECT * FROM route_plans ORDER BY createdAtMillis DESC")
    suspend fun getAllRoutePlansOnce(): List<RoutePlanEntity>

    @Query("SELECT * FROM route_plan_shops")
    suspend fun getAllRoutePlanShopsOnce(): List<RoutePlanShopEntity>

    @Query("SELECT * FROM route_plan_shops WHERE id = :id LIMIT 1")
    suspend fun getRoutePlanShopById(id: Long): RoutePlanShopEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutePlan(plan: RoutePlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutePlanShop(shop: RoutePlanShopEntity): Long

    @Query("UPDATE route_plan_shops SET visited = :visited, visitedAtMillis = :visitedAtMillis WHERE id = :id")
    suspend fun updateRoutePlanShopVisited(id: Long, visited: Boolean, visitedAtMillis: Long?)

    @Query("DELETE FROM route_plan_shops WHERE routePlanId = :planId")
    suspend fun deleteRoutePlanShopsForPlan(planId: Long)

    @Query("DELETE FROM route_plans WHERE id = :planId")
    suspend fun deleteRoutePlan(planId: Long)

    // Workers & Attendance
    @Query("SELECT * FROM workers ORDER BY id ASC")
    fun observeWorkers(): Flow<List<WorkerEntity>>

    @Query("SELECT * FROM worker_attendance ORDER BY dateKey DESC")
    fun observeWorkerAttendance(): Flow<List<WorkerAttendanceEntity>>

    @Query("SELECT * FROM workers ORDER BY id ASC")
    suspend fun getAllWorkersOnce(): List<WorkerEntity>

    @Query("SELECT * FROM worker_attendance")
    suspend fun getAllWorkerAttendanceOnce(): List<WorkerAttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorker(worker: WorkerEntity): Long

    @Query("DELETE FROM worker_attendance WHERE workerId = :workerId")
    suspend fun deleteAttendanceForWorker(workerId: Long)

    @Query("DELETE FROM workers WHERE id = :workerId")
    suspend fun deleteWorker(workerId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(attendance: WorkerAttendanceEntity): Long

    // Activity Logs
    @Query("SELECT * FROM activity_logs ORDER BY createdAtMillis DESC")
    fun observeActivityLogs(): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs ORDER BY createdAtMillis DESC")
    suspend fun getAllActivityLogsOnce(): List<ActivityLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity): Long

    @Query("DELETE FROM activity_logs WHERE id = :id")
    suspend fun deleteActivityLog(id: Long)
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `catalog_products` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `unitLabel` TEXT NOT NULL DEFAULT 'পিস',
                `cartonSize` INTEGER NOT NULL DEFAULT 30,
                `purchasePricePerCase` INTEGER NOT NULL DEFAULT 290,
                `wholesalePricePerCase` INTEGER NOT NULL DEFAULT 310,
                `retailPricePerCase` INTEGER NOT NULL DEFAULT 325,
                `stockPieces` INTEGER NOT NULL DEFAULT 0,
                `lowStockThreshold` INTEGER NOT NULL DEFAULT 150,
                `offerText` TEXT NOT NULL DEFAULT '',
                `isActive` INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `stock_movements` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `productId` INTEGER,
                `productName` TEXT NOT NULL,
                `movementType` TEXT NOT NULL,
                `piecesDelta` INTEGER NOT NULL,
                `note` TEXT NOT NULL DEFAULT '',
                `dateKey` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_dateKey` ON `stock_movements` (`dateKey`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_productId` ON `stock_movements` (`productId`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `broken_eggs` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `productId` INTEGER,
                `productName` TEXT NOT NULL,
                `quantity` INTEGER NOT NULL,
                `costLoss` INTEGER NOT NULL,
                `soldQuantity` INTEGER NOT NULL DEFAULT 0,
                `recoveryAmount` INTEGER NOT NULL DEFAULT 0,
                `status` TEXT NOT NULL DEFAULT 'UNSOLD',
                `note` TEXT NOT NULL DEFAULT '',
                `dateKey` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_broken_eggs_dateKey` ON `broken_eggs` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `damage_returns` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `damageType` TEXT NOT NULL,
                `productId` INTEGER,
                `productName` TEXT NOT NULL,
                `shopName` TEXT NOT NULL DEFAULT '',
                `quantity` INTEGER NOT NULL,
                `lossAmount` INTEGER NOT NULL,
                `note` TEXT NOT NULL DEFAULT '',
                `dateKey` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_damage_returns_dateKey` ON `damage_returns` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `household_sales` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `customerName` TEXT NOT NULL,
                `phone` TEXT NOT NULL DEFAULT '',
                `productId` INTEGER,
                `productName` TEXT NOT NULL,
                `quantity` INTEGER NOT NULL,
                `unitRate` INTEGER NOT NULL,
                `totalAmount` INTEGER NOT NULL,
                `paidAmount` INTEGER NOT NULL,
                `dueAmount` INTEGER NOT NULL,
                `profitAmount` INTEGER NOT NULL,
                `note` TEXT NOT NULL DEFAULT '',
                `dateKey` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_household_sales_dateKey` ON `household_sales` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `baki_ledger_entries` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `shopId` INTEGER,
                `shopName` TEXT NOT NULL,
                `dateKey` TEXT NOT NULL,
                `casesCount` INTEGER NOT NULL,
                `piecesCount` INTEGER NOT NULL,
                `ratePerCase` INTEGER NOT NULL,
                `totalAmount` INTEGER NOT NULL,
                `paidAmount` INTEGER NOT NULL DEFAULT 0,
                `note` TEXT NOT NULL DEFAULT '',
                `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_baki_ledger_entries_shopId` ON `baki_ledger_entries` (`shopId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_baki_ledger_entries_dateKey` ON `baki_ledger_entries` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `personal_ledger_entries` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `direction` TEXT NOT NULL,
                `personName` TEXT NOT NULL,
                `phone` TEXT NOT NULL DEFAULT '',
                `amount` INTEGER NOT NULL,
                `settledAmount` INTEGER NOT NULL DEFAULT 0,
                `isSettled` INTEGER NOT NULL DEFAULT 0,
                `note` TEXT NOT NULL DEFAULT '',
                `dateKey` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_ledger_entries_dateKey` ON `personal_ledger_entries` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `route_plans` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `area` TEXT NOT NULL,
                `dateKey` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `route_plan_shops` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `routePlanId` INTEGER NOT NULL,
                `shopId` INTEGER NOT NULL,
                `shopName` TEXT NOT NULL,
                `phone` TEXT NOT NULL DEFAULT '',
                `areaName` TEXT NOT NULL DEFAULT '',
                `visited` INTEGER NOT NULL DEFAULT 0,
                `visitedAtMillis` INTEGER,
                `sequenceOrder` INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_route_plan_shops_routePlanId` ON `route_plan_shops` (`routePlanId`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `workers` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `designation` TEXT NOT NULL DEFAULT 'ডেলিভারি সহকারী',
                `phone` TEXT NOT NULL DEFAULT '',
                `address` TEXT NOT NULL DEFAULT '',
                `startDateKey` TEXT NOT NULL DEFAULT '',
                `monthlySalary` INTEGER NOT NULL DEFAULT 0,
                `allowance` INTEGER NOT NULL DEFAULT 0,
                `advanceTaken` INTEGER NOT NULL DEFAULT 0,
                `deduction` INTEGER NOT NULL DEFAULT 0,
                `isActive` INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `worker_attendance` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `workerId` INTEGER NOT NULL,
                `dateKey` TEXT NOT NULL,
                `monthKey` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `note` TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_worker_attendance_workerId_dateKey` ON `worker_attendance` (`workerId`, `dateKey`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_worker_attendance_monthKey` ON `worker_attendance` (`monthKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `activity_logs` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `category` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `detail` TEXT NOT NULL DEFAULT '',
                `phone` TEXT NOT NULL DEFAULT '',
                `dateKey` TEXT NOT NULL,
                `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_logs_dateKey` ON `activity_logs` (`dateKey`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `app_settings` (
                `id` INTEGER PRIMARY KEY NOT NULL,
                `caseCommissionRate` INTEGER NOT NULL DEFAULT 0,
                `caseCommissionThreshold` INTEGER NOT NULL DEFAULT 100,
                `manualCasesToday` INTEGER NOT NULL DEFAULT -1,
                `manualCasesDateKey` TEXT NOT NULL DEFAULT '',
                `businessPhone` TEXT NOT NULL DEFAULT '01610340207',
                `businessAddress` TEXT NOT NULL DEFAULT 'ঢাকা ডিস্ট্রিবিউশন পয়েন্ট',
                `catalogSeeded` INTEGER NOT NULL DEFAULT 0,
                `archivedMemoIdsCsv` TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `catalog_products` ADD COLUMN `eggSize` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `catalog_products` ADD COLUMN `eggQuality` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `catalog_products` ADD COLUMN `imagePath` TEXT NOT NULL DEFAULT ''")
        db.execSQL("DELETE FROM `catalog_products` WHERE `stockPieces` = 0")
    }
}
