package com.example

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CapitalRepository
import com.example.data.EggLocalDatabase
import com.example.data.EggSupplyRepository
import com.example.data.SrCompanionRepository
import com.example.model.CapitalEntryType
import com.example.model.CatalogProduct
import com.example.model.EggSupplyUser
import com.example.model.ShopRecord
import com.example.model.StockMovementType
import com.example.model.TxStatus
import com.example.ui.screens.CatalogAndGodownScreen
import com.example.ui.screens.CatalogProductDialog
import com.example.ui.screens.EggHomeScreen
import com.example.ui.screens.QuickOrderFlowScreen
import com.example.ui.theme.EggSupplyTheme
import com.example.ui.viewmodel.HomeDashboardMetrics
import com.example.util.ProductPhotoStorage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EggVerificationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: EggLocalDatabase
    private lateinit var supplyRepository: EggSupplyRepository
    private lateinit var capitalRepository: CapitalRepository
    private lateinit var srRepository: SrCompanionRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, EggLocalDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        supplyRepository = EggSupplyRepository(db.eggSupplyDao())
        capitalRepository = CapitalRepository(db)
        srRepository = SrCompanionRepository(db)
    }

    @After
    fun teardown() {
        db.close()
    }

    private suspend fun computeRemainingCapital(): Long {
        val entries = capitalRepository.observeCapitalEntries().first().filter { !it.isDeleted }
        val inTotal = entries
            .filter { it.entryType == CapitalEntryType.INITIAL || it.entryType == CapitalEntryType.ADDITION }
            .sumOf { it.amount }
        val outTotal = entries
            .filter { it.entryType == CapitalEntryType.FARM_PAYMENT || it.entryType == CapitalEntryType.OTHER_EXPENSE }
            .sumOf { it.amount }
        return inTotal - outTotal
    }

    @Test
    fun `home and quick order screens never show unsent or pending account text`() {
        composeRule.setContent {
            EggSupplyTheme {
                EggHomeScreen(
                    user = EggSupplyUser(id = "1", displayName = "Md Milon Mia", roleTitle = "এসআর", businessName = "Egg Supply"),
                    metrics = HomeDashboardMetrics(),
                    remainingCapital = 9_000L,
                    totalSupplierDue = 0L,
                    darkTheme = false,
                    onToggleTheme = {},
                    onOpenNotifications = {},
                    onOpenNewOrder = {},
                    onOpenDealerStock = {},
                    onOpenCapital = {},
                    onOpenFarmStock = {},
                    onOpenSupplierLedger = {},
                    onOpenCashbook = {},
                    onOpenShopsRoute = {},
                    onOpenProfitTab = {},
                    onOpenOrdersTab = {},
                    onOpenCollectionDialog = {},
                    onOpenQuickAction = {},
                    onEditMonthlyTarget = {},
                    onOpenNearbyShops = {}
                )
            }
        }

        assertEquals(0, composeRule.onAllNodesWithText("হিসাব পাঠানো বাকি", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("পেন্ডিং অর্ডার", substring = true).fetchSemanticsNodes().size)
    }

    @Test
    fun `quick order flow screen never shows unsent or pending banner`() {
        composeRule.setContent {
            EggSupplyTheme {
                QuickOrderFlowScreen(
                    user = EggSupplyUser(id = "1", displayName = "Md Milon Mia", roleTitle = "এসআর", businessName = "Egg Supply"),
                    shops = emptyList(),
                    transactions = emptyList(),
                    catalogProducts = emptyList(),
                    remainingCapital = 9_000L,
                    startInProductStep = true,
                    onOpenMonthlyReport = {},
                    onOpenAddShop = {},
                    onSubmitOrder = { _, _, _, _, _, _, _, _, _, _ -> },
                    onClose = {}
                )
            }
        }

        assertEquals(0, composeRule.onAllNodesWithText("হিসাব পাঠানো বাকি", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("পেন্ডিং অর্ডার", substring = true).fetchSemanticsNodes().size)
    }

    @Test
    fun `product photo upload copies picked image uri to internal storage and loads bitmap`() = runTest {
        val bmp = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(android.graphics.Color.rgb(210, 140, 70))
        val baos = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
        val pngBytes = baos.toByteArray()

        val testUri = Uri.parse("content://com.example.test.photos/picked_egg.png")
        shadowOf(context.contentResolver).registerInputStream(testUri, ByteArrayInputStream(pngBytes))

        val savedPath = ProductPhotoStorage.copyPickedImageToInternal(context, testUri)
        assertNotNull("Copied egg photo path should not be null", savedPath)
        val savedFile = File(savedPath!!)
        assertTrue("Saved photo file must exist", savedFile.exists() && savedFile.length() > 0L)

        val loadedBitmap = ProductPhotoStorage.loadBitmapFromPath(savedPath)
        assertNotNull("Loaded ImageBitmap from saved path should not be null", loadedBitmap)
    }

    @Test
    fun `catalog dialog blocks 167 cases at 9_50 when capital is 9000 and shows exact cost and profits`() {
        composeRule.setContent {
            EggSupplyTheme {
                CatalogProductDialog(
                    initial = null,
                    remainingCapital = 9_000L,
                    onOpenCapital = {},
                    onSave = { _, _ -> },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("catalog_product_name_input").performTextReplacement("বয়লার ডিম লাল")
        composeRule.onNodeWithTag("catalog_stock_cases_input").performTextReplacement("167")
        composeRule.onNodeWithTag("catalog_buy_per_piece_input").performTextReplacement("9.50")
        composeRule.onNodeWithTag("catalog_sell_per_piece_input").performTextReplacement("10")

        // 167 * 30 = 5,010 pcs @ 9.50 = ৳47,595; selling @ ৳10/pc (300/case) = profit ৳2,505
        composeRule.onNodeWithText("মোট ক্রয় খরচ: ৳৪৭,৫৯৫", substring = true).assertExists()
        composeRule.onNodeWithText("অপর্যাপ্ত মূলধন (প্রয়োজন ৳৪৭,৫৯৫", substring = true).assertExists()
        composeRule.onNodeWithText("৳২,৫০৫", substring = true).assertExists()
        // Capital is only ৳9,000 so save MUST be disabled
        composeRule.onNodeWithTag("save_catalog_product_button").assertIsNotEnabled()

        // Switch sell price to ৳310/case -> profit ৳4,175
        composeRule.onNodeWithTag("catalog_sell_per_case_input").performTextReplacement("310")
        composeRule.onNodeWithText("৳৪,১৭৫", substring = true).assertExists()
    }

    @Test
    fun `catalog dialog enables saving and calculates remaining capital when capital is 90000`() {
        composeRule.setContent {
            EggSupplyTheme {
                CatalogProductDialog(
                    initial = null,
                    remainingCapital = 90_000L,
                    onOpenCapital = {},
                    onSave = { _, _ -> },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("catalog_product_name_input").performTextReplacement("বয়লার ডিম লাল")
        composeRule.onNodeWithTag("catalog_stock_cases_input").performTextReplacement("167")
        composeRule.onNodeWithTag("catalog_buy_per_piece_input").performTextReplacement("9.50")
        composeRule.onNodeWithTag("catalog_sell_per_case_input").performTextReplacement("310")

        // 90,000 - 47,595 = ৳42,405 remaining
        composeRule.onNodeWithText("৳৪৭,৫৯৫", substring = true).assertExists()
        composeRule.onNodeWithText("৳৪২,৪০৫", substring = true).assertExists()
        composeRule.onNodeWithText("৳৪,১৭৫", substring = true).assertExists()
        composeRule.onNodeWithTag("save_catalog_product_button").assertIsEnabled()
    }

    @Test
    fun `end to end 9000 capital block then stock 167 cases at 9_50 and cash sell at 310 updates capital and profit`() = runTest {
        supplyRepository.ensureUserInitialized()

        // 1. Add ৳9,000 capital
        capitalRepository.addCapitalEntry(
            isInitial = true,
            amount = 9_000L,
            dateKey = "2026-12-17",
            sourceOrReason = "প্রাথমিক মূলধন"
        ).getOrThrow()
        assertEquals(9_000L, computeRemainingCapital())

        // 2. Attempt stocking 167 cases (5,010 pcs) at ৳9.50/pc = ৳47,595 -> MUST FAIL because 47,595 > 9,000
        val blockedResult = srRepository.upsertCatalogProduct(
            product = CatalogProduct(
                name = "বয়লার ডিম (লাল)",
                eggSize = "বড়",
                eggQuality = "এ-গ্রেড",
                imagePath = "/tmp/test_egg.jpg",
                purchasePricePerCase = 285L,
                wholesalePricePerCase = 310L,
                retailPricePerCase = 325L,
                stockPieces = 5_010L
            ),
            exactAddedCost = 47_595L
        )
        assertTrue("Stocking exceeding ৳9,000 capital must fail", blockedResult.isFailure)
        assertEquals(9_000L, computeRemainingCapital())

        // 3. Add ৳81,000 more capital -> total ৳90,000
        capitalRepository.addCapitalEntry(
            isInitial = false,
            amount = 81_000L,
            dateKey = "2026-12-17",
            sourceOrReason = "অতিরিক্ত মূলধন"
        ).getOrThrow()
        assertEquals(90_000L, computeRemainingCapital())

        // 4. Stock 167 cases (5,010 pcs) @ ৳9.50/pc (৳285/case, sell ৳310/case) -> costs ৳47,595
        srRepository.upsertCatalogProduct(
            product = CatalogProduct(
                name = "বয়লার ডিম (লাল)",
                eggSize = "বড়",
                eggQuality = "এ-গ্রেড",
                imagePath = "/tmp/test_egg.jpg",
                purchasePricePerCase = 285L,
                wholesalePricePerCase = 310L,
                retailPricePerCase = 325L,
                stockPieces = 5_010L
            ),
            exactAddedCost = 47_595L
        ).getOrThrow()

        assertEquals(42_405L, computeRemainingCapital())
        val savedProduct = srRepository.observeCatalogProducts().first().single()
        assertEquals(5_010L, savedProduct.stockPieces)
        assertEquals(285L, savedProduct.purchasePricePerCase)
        assertEquals(310L, savedProduct.wholesalePricePerCase)

        // 5. Sell all 167 cases in cash @ ৳310/case (revenue = 51,770, profit = 4,175) -> immediately COMPLETED, never pending
        supplyRepository.createOrder(
            shop = null,
            shopNameInput = "অজ্ঞাত দোকান (Walk-in)",
            cases = 167L,
            loosePieces = 0L,
            ratePerCase = 310L,
            paidAmount = 51_770L,
            profitAmount = 4_175L,
            isPendingOrder = false,
            note = "167 কেস নগদ বিক্রি"
        ).getOrThrow()
        srRepository.adjustProductStock(
            productId = savedProduct.id,
            addPieces = -5_010L,
            movementType = StockMovementType.OUT,
            note = "167 কেস বিক্রি"
        ).getOrThrow()

        val tx = supplyRepository.observeTransactions().first().single()
        assertEquals(TxStatus.COMPLETED.name, tx.status)
        assertTrue(tx.synced)
        assertEquals(51_770L, tx.totalAmount)
        assertEquals(4_175L, tx.profitAmount)

        // Final capital = 42,405 + 51,770 = 94,175 (৳90,000 + ৳4,175 profit!)
        assertEquals(94_175L, computeRemainingCapital())
        assertEquals(0L, srRepository.observeCatalogProducts().first().single().stockPieces)
    }

    @Test
    fun `two step quick order supports inline total edit, payment confirm screen, and automatic baki`() {
        var submittedCustomTotal: Long? = null
        var submittedPaid = -1L
        var submittedCases = -1L
        var submittedShopName = ""
        var submittedPaymentMethod = ""

        val sampleProduct = CatalogProduct(
            id = 1L,
            name = "বয়লার ডিম (লাল)",
            eggSize = "বড়",
            eggQuality = "এ-গ্রেড",
            purchasePricePerCase = 285L,
            wholesalePricePerCase = 310L,
            retailPricePerCase = 325L,
            stockPieces = 9_000L,
            isActive = true
        )

        composeRule.setContent {
            EggSupplyTheme {
                QuickOrderFlowScreen(
                    user = EggSupplyUser(id = "1", displayName = "Md Milon Mia", roleTitle = "এসআর", businessName = "Egg Supply"),
                    shops = emptyList(),
                    transactions = emptyList(),
                    catalogProducts = listOf(sampleProduct),
                    remainingCapital = 90_000L,
                    startInProductStep = true,
                    onOpenMonthlyReport = {},
                    onOpenAddShop = {},
                    onSubmitOrder = { _, _, _, _, _, _, _, _, _, _ -> },
                    onSubmitFullOrder = { _, shopNameInput, cases, _, _, customTotal, paid, _, paymentMethod, _, _, _ ->
                        submittedShopName = shopNameInput
                        submittedCases = cases
                        submittedCustomTotal = customTotal
                        submittedPaid = paid
                        submittedPaymentMethod = paymentMethod
                    },
                    onClose = {}
                )
            }
        }

        // 1. Scroll LazyColumn to product card and add 10 cases (+১০ কেস) -> total ৳৩,১০০ and 300 pieces
        composeRule.onNodeWithTag("quick_order_product_list")
            .performScrollToNode(hasText("+১০ কেস"))
        composeRule.onNodeWithText("+১০ কেস").performScrollTo().performClick()
        composeRule.onNodeWithTag("edit_order_total_pill_cat_1").performScrollTo()
        composeRule.onNodeWithText("৩০০ পিস • ১০ কেস", substring = true).assertExists()
        composeRule.onNodeWithText("মোট ৳৩,১০০", substring = true).assertExists()

        // 2. Edit total inline via pencil pill to 3050
        composeRule.onNodeWithTag("edit_order_total_pill_cat_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("edit_total_input").performTextReplacement("3050")
        composeRule.onNodeWithText("সংরক্ষণ করুন").performClick()
        composeRule.onNodeWithTag("edit_order_total_pill_cat_1").performScrollTo()
        composeRule.onNodeWithText("মোট ৳৩,০৫০", substring = true).assertExists()

        // 3. Proceed to Step 2: full-screen "পেমেন্ট ও কনফার্ম"
        composeRule.onNodeWithTag("submit_quick_order_button").performClick()
        composeRule.onNodeWithText("পেমেন্ট ও কনফার্ম", substring = true).assertExists()
        composeRule.onNodeWithTag("pay_method_cash").assertExists()
        composeRule.onNodeWithTag("pay_method_full_baki").assertExists()
        composeRule.onNodeWithTag("pay_method_bkash").assertExists()
        composeRule.onNodeWithTag("pay_method_rocket").assertExists()
        composeRule.onNodeWithTag("pay_method_nagad").assertExists()
        assertEquals(0, composeRule.onAllNodesWithText("হিসাব পাঠানো বাকি", substring = true).fetchSemanticsNodes().size)

        // 4. Enter partial cash payment 2050 -> due ৳১,০০০ auto-routes to বাকির খাতা
        composeRule.onNodeWithTag("confirm_paid_amount_input").performScrollTo().performTextReplacement("2050")
        composeRule.onNodeWithText("অটোমেটিক বাকির খাতায় যোগ হবে", substring = true).performScrollTo().assertExists()
        composeRule.onNodeWithText("৳১,০০০", substring = true).assertExists()
        composeRule.onNodeWithTag("walkin_baki_name_input").performScrollTo().performTextReplacement("করিম স্টোর")

        // 5. Confirm order
        composeRule.onNodeWithTag("confirm_final_order_button").performClick()
        assertEquals(10L, submittedCases)
        assertEquals(3_050L, submittedCustomTotal)
        assertEquals(2_050L, submittedPaid)
        assertEquals("করিম স্টোর", submittedShopName)
        assertEquals("ক্যাশ", submittedPaymentMethod)
    }

    @Test
    fun `edited order total and partial due automatically update shop due and baki ledger`() = runTest {
        supplyRepository.ensureUserInitialized()
        capitalRepository.addCapitalEntry(
            isInitial = true,
            amount = 50_000L,
            dateKey = "2026-12-17",
            sourceOrReason = "প্রাথমিক মূলধন"
        ).getOrThrow()

        supplyRepository.createOrder(
            shop = null,
            shopNameInput = "করিম স্টোর",
            cases = 10L,
            loosePieces = 0L,
            ratePerCase = 310L,
            paidAmount = 2_050L,
            profitAmount = 200L,
            isPendingOrder = false,
            note = "বয়লার ডিম • ক্যাশ",
            customTotalAmount = 3_050L,
            dateKey = "2026-12-17",
            paymentMethod = "ক্যাশ"
        ).getOrThrow()

        srRepository.recordOrderDueInBakiLedger(
            shop = null,
            shopName = "করিম স্টোর",
            dateKey = "2026-12-17",
            casesCount = 10L,
            loosePieces = 0L,
            ratePerCase = 310L,
            totalAmount = 3_050L,
            paidAmount = 2_050L,
            note = "বয়লার ডিম • ক্যাশ"
        ).getOrThrow()

        val tx = supplyRepository.observeTransactions().first().single()
        assertEquals(3_050L, tx.totalAmount)
        assertEquals(2_050L, tx.paidAmount)
        assertEquals(1_000L, tx.dueAmount)
        assertEquals(TxStatus.COMPLETED.name, tx.status)

        val shop = supplyRepository.observeShops().first().single { it.name == "করিম স্টোর" }
        assertEquals(1_000L, shop.dueAmount)

        val bakiEntry = srRepository.observeBakiEntries().first().single()
        assertEquals("করিম স্টোর", bakiEntry.shopName)
        assertEquals(3_050L, bakiEntry.totalAmount)
        assertEquals(2_050L, bakiEntry.paidAmount)
        assertEquals(1_000L, bakiEntry.totalAmount - bakiEntry.paidAmount)
    }

    @Test
    fun `catalog product dialog exposes gallery and photo picker buttons and saves without requiring name input`() {
        var savedProduct: CatalogProduct? = null
        composeRule.setContent {
            EggSupplyTheme {
                CatalogProductDialog(
                    initial = null,
                    remainingCapital = 10_000L,
                    onOpenCapital = {},
                    onSave = { prod, _ -> savedProduct = prod },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("pick_egg_photo_button").assertExists()
        composeRule.onNodeWithTag("open_camera_photo_button").assertExists()
        composeRule.onNodeWithTag("open_gallery_photo_button").assertExists()
        composeRule.onNodeWithTag("open_files_media_photo_button").assertExists()

        // Even without manually typing product name, save button is enabled if capital covers stock
        composeRule.onNodeWithTag("save_catalog_product_button").assertIsEnabled()
        composeRule.onNodeWithTag("save_catalog_product_button").performClick()
        assertNotNull(savedProduct)
        assertEquals("এ-গ্রেড ডিম (বড়)", savedProduct?.name)
    }

    @Test
    fun `camera FileProvider target creates content uri and saves captured photo to internal storage`() = runTest {
        val target = ProductPhotoStorage.createCameraCaptureTarget(context)
        assertNotNull("FileProvider camera target should be created", target)
        val (uri, tempPath) = target!!
        assertEquals("content", uri.scheme)

        // Simulate camera writing JPEG bytes to tempPath
        val bmp = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(android.graphics.Color.rgb(240, 190, 120))
        File(tempPath).outputStream().use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }

        val savedInternal = ProductPhotoStorage.copyCameraFileToInternal(context, tempPath)
        assertNotNull("Captured camera photo must be copied to internal egg_photos", savedInternal)
        assertTrue(File(savedInternal!!).exists() && File(savedInternal).length() > 0L)
        assertNotNull(ProductPhotoStorage.loadBitmapFromPath(savedInternal))
    }

    @Test
    fun `tapping catalog photo thumbnail opens edit dialog and updates imagePath in room`() = runTest {
        supplyRepository.ensureUserInitialized()
        capitalRepository.addCapitalEntry(
            isInitial = true,
            amount = 20_000L,
            dateKey = "2026-12-17",
            sourceOrReason = "প্রাথমিক মূলধন"
        ).getOrThrow()

        srRepository.upsertCatalogProduct(
            product = CatalogProduct(
                name = "বয়লার ডিম (লাল)",
                eggSize = "বড়",
                eggQuality = "এ-গ্রেড",
                imagePath = "",
                purchasePricePerCase = 285L,
                wholesalePricePerCase = 310L,
                retailPricePerCase = 325L,
                stockPieces = 300L
            ),
            exactAddedCost = 2_850L
        ).getOrThrow()

        val created = srRepository.observeCatalogProducts().first().single()
        assertEquals("", created.imagePath)

        // Update product photo with copied file path
        val bmp = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(android.graphics.Color.rgb(220, 150, 80))
        val baos = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
        val uri = Uri.parse("content://com.example.test.photos/updated_egg.png")
        shadowOf(context.contentResolver).registerInputStream(uri, ByteArrayInputStream(baos.toByteArray()))
        val newSavedPath = ProductPhotoStorage.copyPickedImageToInternal(context, uri)!!

        srRepository.upsertCatalogProduct(
            product = created.copy(imagePath = newSavedPath),
            deductCapitalForAddedStock = true,
            exactAddedCost = null
        ).getOrThrow()

        val updated = srRepository.observeCatalogProducts().first().single()
        assertEquals(newSavedPath, updated.imagePath)
        assertNotNull(ProductPhotoStorage.loadBitmapFromPath(updated.imagePath))

        composeRule.setContent {
            EggSupplyTheme {
                CatalogAndGodownScreen(
                    user = EggSupplyUser(id = "1", displayName = "Md Milon Mia", roleTitle = "এসআর", businessName = "Egg Supply"),
                    products = listOf(updated),
                    movements = emptyList(),
                    remainingCapital = 17_150L,
                    onBack = {},
                    onSaveProduct = { _, _ -> },
                    onDeleteProduct = {},
                    onAdjustProductStock = { _, _, _, _ -> },
                    onTransferGodownVan = { _, _, _, _ -> }
                )
            }
        }

        // Tapping the egg photo thumbnail opens edit dialog directly
        composeRule.onNodeWithTag("catalog_item_photo_${updated.id}").performClick()
        composeRule.onNodeWithText("ডিম এডিট ও স্টক আপডেট").assertExists()
        composeRule.onNodeWithTag("open_gallery_photo_button").assertExists()
    }

    @Test
    fun `tapping product photo on quick order grid opens photo editor`() {
        var editedProductId = -1L
        val sampleProduct = CatalogProduct(
            id = 42L,
            name = "সাদা ডিম",
            eggSize = "বড়",
            eggQuality = "এ-গ্রেড",
            purchasePricePerCase = 285L,
            wholesalePricePerCase = 310L,
            retailPricePerCase = 325L,
            stockPieces = 600L,
            isActive = true
        )

        composeRule.setContent {
            EggSupplyTheme {
                QuickOrderFlowScreen(
                    user = EggSupplyUser(id = "1", displayName = "Md Milon Mia", roleTitle = "এসআর", businessName = "Egg Supply"),
                    shops = emptyList(),
                    transactions = emptyList(),
                    catalogProducts = listOf(sampleProduct),
                    remainingCapital = 20_000L,
                    startInProductStep = true,
                    onEditCatalogProduct = { editedProductId = it },
                    onOpenMonthlyReport = {},
                    onOpenAddShop = {},
                    onSubmitOrder = { _, _, _, _, _, _, _, _, _, _ -> },
                    onClose = {}
                )
            }
        }

        composeRule.onNodeWithTag("quick_order_product_list")
            .performScrollToNode(hasText("সাদা ডিম"))
        composeRule.onNodeWithTag("order_card_photo_cat_42").performScrollTo().performClick()
        assertEquals(42L, editedProductId)
    }

    @Test
    fun `home metrics isolates todayCollection to COLLECTION transactions only`() {
        val today = "2026-12-18"
        val month = "2026-12"
        val cashOrderTx = com.example.model.EggTransaction(
            id = "tx_1",
            txType = com.example.model.TxType.ORDER.name,
            shopName = "অজ্ঞাত দোকান (Walk-in)",
            casesCount = 10L,
            piecesCount = 300L,
            ratePerCase = 310L,
            totalAmount = 3_100L,
            paidAmount = 3_100L,
            dueAmount = 0L,
            profitAmount = 250L,
            dateKey = today,
            monthKey = month,
            status = TxStatus.COMPLETED.name
        )

        val afterOrderMetrics = com.example.ui.viewmodel.EggDashboardViewModel.computeHomeMetrics(
            shops = emptyList(),
            txs = listOf(cashOrderTx),
            todayKey = today,
            monthKey = month
        )
        assertEquals(3_100L, afterOrderMetrics.todaySales)
        assertEquals(250L, afterOrderMetrics.todayProfit)
        assertEquals(0L, afterOrderMetrics.todayCollection)

        val collectionTx = com.example.model.EggTransaction(
            id = "tx_2",
            txType = com.example.model.TxType.COLLECTION.name,
            shopName = "করিম স্টোর",
            paidAmount = 500L,
            dateKey = today,
            monthKey = month,
            status = TxStatus.COMPLETED.name
        )

        val afterCollectionMetrics = com.example.ui.viewmodel.EggDashboardViewModel.computeHomeMetrics(
            shops = emptyList(),
            txs = listOf(cashOrderTx, collectionTx),
            todayKey = today,
            monthKey = month
        )
        assertEquals(3_100L, afterCollectionMetrics.todaySales)
        assertEquals(500L, afterCollectionMetrics.todayCollection)
    }

    @Test
    fun `farm stock blocks zero or insufficient capital and generates sequential chalan numbers`() = runTest {
        val blockedZero = capitalRepository.createFarmStockPurchase(
            supplierName = "রহিম ফার্ম",
            casesCount = 10L,
            pricePerEggPoisha = 950L,
            paidNowAmount = 2_850L,
            dateKey = "2026-12-18"
        )
        assertTrue("Stocking without capital must fail", blockedZero.isFailure)

        capitalRepository.addCapitalEntry(
            isInitial = true,
            amount = 5_000L,
            dateKey = "2026-12-18",
            sourceOrReason = "প্রাথমিক মূলধন"
        ).getOrThrow()

        val blockedOverCap = capitalRepository.createFarmStockPurchase(
            supplierName = "রহিম ফার্ম",
            casesCount = 30L,
            pricePerEggPoisha = 950L,
            paidNowAmount = 8_550L,
            dateKey = "2026-12-18"
        )
        assertTrue("Stocking exceeding remaining capital must fail", blockedOverCap.isFailure)

        capitalRepository.createFarmStockPurchase(
            supplierName = "রহিম ফার্ম",
            casesCount = 10L,
            pricePerEggPoisha = 950L,
            paidNowAmount = 2_850L,
            dateKey = "2026-12-18"
        ).getOrThrow()

        capitalRepository.createFarmStockPurchase(
            supplierName = "করিম ফার্ম",
            casesCount = 5L,
            pricePerEggPoisha = 950L,
            paidNowAmount = 1_000L,
            dateKey = "2026-12-18"
        ).getOrThrow()

        val purchases = capitalRepository.observeFarmStockPurchases().first()
        val chalanNumbers = purchases.map { it.chalanNumber }.toSet()
        assertTrue("Expected CH-0001 in $chalanNumbers", chalanNumbers.contains("CH-0001"))
        assertTrue("Expected CH-0002 in $chalanNumbers", chalanNumbers.contains("CH-0002"))
    }

    @Test
    fun `supplier 4 day payment schedule computes due date and urgency accurately`() {
        val basePurchase = com.example.model.FarmStockPurchase(
            id = 1L,
            chalanNumber = "CH-0001",
            supplierId = 10L,
            supplierName = "রহিম ফার্ম",
            casesCount = 10L,
            totalPieces = 300L,
            totalPurchaseCost = 2_850L,
            paidAgainstChalan = 1_000L,
            dueAgainstChalan = 1_850L,
            dateKey = "2026-12-14"
        )
        assertEquals("2026-12-18", com.example.model.SupplierPaymentScheduleHelper.computeDueDateKey("2026-12-14", 4))

        val dueToday = com.example.model.SupplierPaymentScheduleHelper.computeScheduleForPurchase(
            purchase = basePurchase,
            todayKey = "2026-12-18"
        )
        assertEquals(com.example.model.ScheduleUrgency.DUE_TODAY, dueToday.urgency)
        assertEquals(0L, dueToday.daysRemaining)

        val upcoming = com.example.model.SupplierPaymentScheduleHelper.computeScheduleForPurchase(
            purchase = basePurchase,
            todayKey = "2026-12-16"
        )
        assertEquals(com.example.model.ScheduleUrgency.UPCOMING, upcoming.urgency)
        assertEquals(2L, upcoming.daysRemaining)

        val overdue = com.example.model.SupplierPaymentScheduleHelper.computeScheduleForPurchase(
            purchase = basePurchase,
            todayKey = "2026-12-20"
        )
        assertEquals(com.example.model.ScheduleUrgency.OVERDUE, overdue.urgency)
        assertEquals(-2L, overdue.daysRemaining)
    }

    @Test
    fun `farm stock dialog shows auto chalan serial, per case sell price, 4 day schedule, and blocks zero capital`() {
        composeRule.setContent {
            EggSupplyTheme {
                com.example.ui.screens.FarmStockPurchaseDialog(
                    suppliers = emptyList(),
                    purchases = emptyList(),
                    remainingCapital = 0L,
                    onSave = { _, _, _, _, _, _, _, _, _, _ -> },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("auto_chalan_serial_badge").assertExists()
        assertTrue(composeRule.onAllNodesWithText("CH-0001", substring = true).fetchSemanticsNodes().size >= 2)
        composeRule.onNodeWithTag("farm_sell_per_case_input").performScrollTo().assertExists()
        assertEquals(0, composeRule.onAllNodesWithText("বিক্রয়/পিস", substring = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithText("৪ দিনের পেমেন্ট শিডিউল", substring = true).performScrollTo().assertExists()
        composeRule.onNodeWithTag("save_farm_stock_button").assertIsNotEnabled()
    }

    @Test
    fun `partial and full baki collection clears todayDue, shop due, order due, and baki ledger entries to zero`() = runTest {
        supplyRepository.ensureUserInitialized()
        capitalRepository.addCapitalEntry(
            isInitial = true,
            amount = 50_000L,
            dateKey = "2026-12-18",
            sourceOrReason = "প্রাথমিক মূলধন"
        ).getOrThrow()

        val todayKey = com.example.model.BengaliFormatters.todayDateKey()
        val monthKey = com.example.model.BengaliFormatters.currentMonthKey()

        // 1. Create a 10-case full baki order for ৳3,100
        supplyRepository.createOrder(
            shop = null,
            shopNameInput = "জামাল স্টোর",
            cases = 10L,
            loosePieces = 0L,
            ratePerCase = 310L,
            paidAmount = 0L,
            profitAmount = 250L,
            isPendingOrder = false,
            note = "বয়লার ডিম (লাল) • বাকি",
            customTotalAmount = 3_100L,
            dateKey = todayKey,
            paymentMethod = "বাকি",
            shopRouteInput = "নরসিংদী বাজার"
        ).getOrThrow()
        srRepository.recordOrderDueInBakiLedger(
            shop = null,
            shopName = "জামাল স্টোর",
            dateKey = todayKey,
            casesCount = 10L,
            loosePieces = 0L,
            ratePerCase = 310L,
            totalAmount = 3_100L,
            paidAmount = 0L,
            note = "বয়লার ডিম (লাল) • বাকি"
        ).getOrThrow()

        val initialShops = supplyRepository.observeShops().first()
        val initialTxs = supplyRepository.observeTransactions().first()
        val initialMetrics = com.example.ui.viewmodel.EggDashboardViewModel.computeHomeMetrics(
            shops = initialShops,
            txs = initialTxs,
            todayKey = todayKey,
            monthKey = monthKey
        )
        assertEquals(3_100L, initialMetrics.todayDue)
        assertEquals(0L, initialMetrics.todayCollection)
        assertEquals(3_100L, initialShops.single { it.name == "জামাল স্টোর" }.dueAmount)

        // 2. Collect partial ৳1,100 -> ৳2,000 must remain across all views
        val targetShop = com.example.model.ShopRecord(
            id = initialShops.single { it.name == "জামাল স্টোর" }.id,
            name = "জামাল স্টোর",
            routeName = "নরসিংদী বাজার",
            dueAmount = 3_100L
        )
        supplyRepository.recordCollection(targetShop, "জামাল স্টোর", 1_100L, "আংশিক আদায়").getOrThrow()
        srRepository.settleBakiEntriesForCollection(targetShop.id.toLongOrNull(), "জামাল স্টোর", 1_100L).getOrThrow()

        val partialShops = supplyRepository.observeShops().first()
        val partialTxs = supplyRepository.observeTransactions().first()
        val partialBaki = srRepository.observeBakiEntries().first().single()
        val partialMetrics = com.example.ui.viewmodel.EggDashboardViewModel.computeHomeMetrics(
            shops = partialShops,
            txs = partialTxs,
            todayKey = todayKey,
            monthKey = monthKey
        )
        assertEquals(2_000L, partialMetrics.todayDue)
        assertEquals(1_100L, partialMetrics.todayCollection)
        assertEquals(2_000L, partialShops.single { it.name == "জামাল স্টোর" }.dueAmount)
        assertEquals(2_000L, partialBaki.totalAmount - partialBaki.paidAmount)

        // 3. Collect remaining ৳2,000 -> ALL due counters MUST clear to 0
        supplyRepository.recordCollection(targetShop, "জামাল স্টোর", 2_000L, "সম্পূর্ণ পরিশোধ").getOrThrow()
        srRepository.settleBakiEntriesForCollection(targetShop.id.toLongOrNull(), "জামাল স্টোর", 2_000L).getOrThrow()

        val finalShops = supplyRepository.observeShops().first()
        val finalTxs = supplyRepository.observeTransactions().first()
        val finalBaki = srRepository.observeBakiEntries().first().single()
        val finalMetrics = com.example.ui.viewmodel.EggDashboardViewModel.computeHomeMetrics(
            shops = finalShops,
            txs = finalTxs,
            todayKey = todayKey,
            monthKey = monthKey
        )
        assertEquals(0L, finalMetrics.todayDue)
        assertEquals(3_100L, finalMetrics.todayCollection)
        assertEquals(0, finalMetrics.pendingCollectionCount)
        assertEquals(0L, finalMetrics.pendingCollectionDueTotal)
        assertEquals(0L, finalShops.single { it.name == "জামাল স্টোর" }.dueAmount)
        assertEquals(0L, finalTxs.first { it.txType == com.example.model.TxType.ORDER.name }.dueAmount)
        assertEquals(0L, finalBaki.totalAmount - finalBaki.paidAmount)
        assertEquals(53_100L, computeRemainingCapital())
    }

    @Test
    fun `dealer sale dialog computes per-piece rate, total, profit, blocks overstock, and submits dealer sale`() {
        var soldDealer = ""
        var soldAddress = ""
        var soldCases = -1L
        var soldRatePerCase = -1L
        var soldTotal = -1L
        var soldPaid = -1L
        var soldProfit = -1L

        val stockedEgg = CatalogProduct(
            id = 5L,
            name = "বয়লার ডিম (লাল)",
            eggSize = "বড়",
            eggQuality = "খামারি ফ্রেশ",
            purchasePricePerCase = 285L, // 9.50 per piece
            wholesalePricePerCase = 310L,
            retailPricePerCase = 325L,
            stockPieces = 6_000L // 200 cases
        )

        composeRule.setContent {
            EggSupplyTheme {
                com.example.ui.components.DealerSaleDialog(
                    products = listOf(stockedEgg),
                    godownTotalPieces = 6_000L,
                    onConfirmSale = { dealer, address, _, cases, _, ratePerCase, total, paid, profit, _ ->
                        soldDealer = dealer
                        soldAddress = address
                        soldCases = cases
                        soldRatePerCase = ratePerCase
                        soldTotal = total
                        soldPaid = paid
                        soldProfit = profit
                    },
                    onDismiss = {}
                )
            }
        }

        // Enter dealer info: 10 cases @ 10.50/pc = ৳315/case, 300 pcs, total ৳3,150, cost ৳2,850, profit ৳300
        composeRule.onNodeWithTag("dealer_sale_name_input").performScrollTo().performTextReplacement("জামাল ডিলার")
        composeRule.onNodeWithTag("dealer_sale_address_input").performScrollTo().performTextReplacement("নরসিংদী")
        composeRule.onNodeWithTag("dealer_sale_cases_input").performScrollTo().performTextReplacement("10")
        composeRule.onNodeWithTag("dealer_sale_per_piece_input").performScrollTo().performTextReplacement("10.50")

        composeRule.onNodeWithText("প্রতি কেস (৩০ পিস): ৳৩১৫ টাকা", substring = true).performScrollTo().assertExists()
        composeRule.onNodeWithText("মোট বিক্রয় বিল: ৳৩,১৫০ টাকা • লাভ: ৳৩০০ টাকা", substring = true).assertExists()

        // Overstock (250 > 200 cases) disables submission
        composeRule.onNodeWithTag("dealer_sale_cases_input").performScrollTo().performTextReplacement("250")
        composeRule.onNodeWithTag("dealer_sale_submit_button").assertIsNotEnabled()

        // Restore 10 cases, pay partial ৳1,150 (৳2,000 baki) and confirm
        composeRule.onNodeWithTag("dealer_sale_cases_input").performScrollTo().performTextReplacement("10")
        composeRule.onNodeWithTag("dealer_sale_paid_input").performScrollTo().performTextReplacement("1150")
        composeRule.onNodeWithText("বাকি: ৳২,০০০ টাকা", substring = true).performScrollTo().assertExists()
        composeRule.onNodeWithTag("dealer_sale_submit_button").assertIsEnabled().performClick()

        assertEquals("জামাল ডিলার", soldDealer)
        assertEquals("নরসিংদী", soldAddress)
        assertEquals(10L, soldCases)
        assertEquals(315L, soldRatePerCase)
        assertEquals(3_150L, soldTotal)
        assertEquals(1_150L, soldPaid)
        assertEquals(300L, soldProfit)
    }

    @Test
    fun `home dealer card triggers dealer sale callback`() {
        var dealerClicked = false
        composeRule.setContent {
            EggSupplyTheme {
                EggHomeScreen(
                    user = EggSupplyUser(id = "1", displayName = "Md Milon Mia", roleTitle = "এসআর", businessName = "Egg Supply"),
                    metrics = HomeDashboardMetrics(),
                    remainingCapital = 20_000L,
                    totalSupplierDue = 0L,
                    darkTheme = false,
                    onToggleTheme = {},
                    onOpenNotifications = {},
                    onOpenNewOrder = {},
                    onOpenDealerStock = { dealerClicked = true },
                    onOpenCapital = {},
                    onOpenFarmStock = {},
                    onOpenSupplierLedger = {},
                    onOpenCashbook = {},
                    onOpenShopsRoute = {},
                    onOpenProfitTab = {},
                    onOpenOrdersTab = {},
                    onOpenCollectionDialog = {},
                    onOpenQuickAction = {},
                    onEditMonthlyTarget = {},
                    onOpenNearbyShops = {}
                )
            }
        }

        composeRule.onNodeWithText("ডিম বিক্রি • ডিলার", substring = true).assertExists()
        composeRule.onNodeWithTag("dealer_sale_card_button").performClick()
        assertTrue("Expected home dealer card click to trigger dealer sale flow", dealerClicked)
    }

    @Test
    fun `excel monthly report computes multi-month carry-forward due and csv accurately`() {
        val shop = ShopRecord(id = "10", name = "সেলিম স্টোর", routeName = "বটটেকির একটু ভিতরে", phone = "+880 1735-771569", dueAmount = 3_230L)
        val txs = listOf(
            com.example.model.EggTransaction(
                id = "1", txType = com.example.model.TxType.ORDER.name, shopId = "10", shopName = "সেলিম স্টোর",
                casesCount = 5L, piecesCount = 150L, ratePerCase = 270L,
                totalAmount = 1_350L, paidAmount = 0L, dueAmount = 1_350L,
                dateKey = "2026-07-05", monthKey = "2026-07", createdAtMillis = 1L
            ),
            com.example.model.EggTransaction(
                id = "2", txType = com.example.model.TxType.COLLECTION.name, shopId = "10", shopName = "সেলিম স্টোর",
                totalAmount = 1_350L, paidAmount = 1_350L, dueAmount = 0L,
                dateKey = "2026-07-08", monthKey = "2026-07", createdAtMillis = 2L
            ),
            com.example.model.EggTransaction(
                id = "3", txType = com.example.model.TxType.ORDER.name, shopId = "10", shopName = "সেলিম স্টোর",
                casesCount = 10L, piecesCount = 300L, ratePerCase = 315L,
                totalAmount = 3_150L, paidAmount = 0L, dueAmount = 3_150L,
                dateKey = "2026-07-25", monthKey = "2026-07", createdAtMillis = 3L
            ),
            com.example.model.EggTransaction(
                id = "4", txType = com.example.model.TxType.ORDER.name, shopId = "10", shopName = "সেলিম স্টোর",
                casesCount = 5L, piecesCount = 150L, ratePerCase = 336L,
                totalAmount = 1_680L, paidAmount = 1_510L, dueAmount = 170L,
                dateKey = "2026-08-06", monthKey = "2026-08", createdAtMillis = 4L
            ),
            // Different shop should be excluded when filtering by shop 10
            com.example.model.EggTransaction(
                id = "5", txType = com.example.model.TxType.ORDER.name, shopId = "99", shopName = "অন্য দোকান",
                casesCount = 2L, piecesCount = 60L, ratePerCase = 300L,
                totalAmount = 600L, paidAmount = 0L, dueAmount = 600L,
                dateKey = "2026-08-09", monthKey = "2026-08", createdAtMillis = 5L
            )
        )

        val shopBlocks = com.example.ui.screens.MonthlyExcelReportBuilder.buildExcelMonthBlocks(txs, shop)
        assertEquals(2, shopBlocks.size)
        assertEquals("জুলাই ২০২৬", shopBlocks[0].monthTitleBn)
        assertEquals(0L, shopBlocks[0].openingDue)
        assertEquals(15.0, shopBlocks[0].totalCases, 0.01)
        assertEquals(4_500L, shopBlocks[0].totalPrice)
        assertEquals(1_350L, shopBlocks[0].totalDeposit)
        assertEquals(3_150L, shopBlocks[0].closingDue)

        assertEquals("আগস্ট ২০২৬", shopBlocks[1].monthTitleBn)
        assertEquals(3_150L, shopBlocks[1].openingDue)
        assertEquals(3_320L, shopBlocks[1].closingDue)

        // All shops mode includes shop 99 as well
        val allBlocks = com.example.ui.screens.MonthlyExcelReportBuilder.buildExcelMonthBlocks(txs, null)
        assertEquals(3_920L, allBlocks[1].closingDue)

        val csv = com.example.ui.screens.MonthlyExcelReportBuilder.formatExcelCsv(
            businessName = "Milon Fresh Egg Supply",
            businessAddress = "মির্জাপুর টাঙ্গাইল",
            headerShopName = shop.name,
            headerPhone = shop.phone,
            headerAddress = shop.routeName,
            blocks = shopBlocks
        )
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("সেলিম স্টোর"))
        assertTrue(csv.contains("জুলাই ২০২৬"))
        assertTrue(csv.contains("আগের মাসের বাকি"))
        assertTrue(csv.contains("জমা"))
        assertTrue(csv.contains("মাসের মোট"))
    }

    @Test
    fun `edit and permanent delete transaction restore stock, shop due, and capital`() = runTest {
        capitalRepository.addCapitalEntry(true, 10_000L, "2026-12-18", "প্রাথমিক মূলধন").getOrThrow()
        capitalRepository.createFarmStockPurchase(
            supplierName = "খামারি ক",
            casesCount = 10L,
            pricePerEggPoisha = 900L,
            paidNowAmount = 2_700L,
            dateKey = "2026-12-18"
        ).getOrThrow()

        supplyRepository.addShop("করিম স্টোর", "মেইন বাজার", "01711", 0L, 100L).getOrThrow()
        val shop = supplyRepository.observeShops().first().single { it.name == "করিম স্টোর" }
        val shopId = shop.id

        supplyRepository.createOrder(
            shop = shop,
            shopNameInput = shop.name,
            cases = 2L,
            loosePieces = 0L,
            ratePerCase = 310L,
            paidAmount = 200L,
            profitAmount = 80L,
            isPendingOrder = false,
            note = "টেস্ট অর্ডার"
        ).getOrThrow()

        val orderTxId = supplyRepository.observeTransactions().first().single().id.toLong()
        val afterOrderShop = supplyRepository.observeShops().first().single { it.id == shopId }
        assertEquals(420L, afterOrderShop.dueAmount)

        // Edit order paid amount from 200 -> 400 (due becomes 220)
        supplyRepository.editTransaction(
            txId = orderTxId,
            shopName = shop.name,
            cases = 2L,
            loosePieces = 0L,
            ratePerCase = 310L,
            totalAmount = 620L,
            paidAmount = 400L,
            profitAmount = 80L,
            note = "আপডেট",
            dateKey = "2026-12-18"
        ).getOrThrow()

        val afterEditShop = supplyRepository.observeShops().first().single { it.id == shopId }
        assertEquals(220L, afterEditShop.dueAmount)

        // Delete order -> shop due restored to 0, godown restored to 10 cases (300 pcs)
        supplyRepository.deleteTransaction(orderTxId).getOrThrow()
        assertEquals(0L, supplyRepository.observeShops().first().single { it.id == shopId }.dueAmount)
        val userAfterDel = supplyRepository.observeUser().first()!!
        assertEquals(10L, userAfterDel.godownCases)
        assertTrue(supplyRepository.observeTransactions().first().none { it.id == orderTxId.toString() })
    }

    @Test
    fun `permanent delete shop, baki entry, and supplier succeed cleanly`() = runTest {
        capitalRepository.addCapitalEntry(true, 10_000L, "2026-12-18", "মূলধন").getOrThrow()
        capitalRepository.createFarmStockPurchase(
            supplierName = "মুছবো খামারি",
            casesCount = 5L,
            pricePerEggPoisha = 900L,
            paidNowAmount = 1_350L,
            dateKey = "2026-12-18"
        ).getOrThrow()
        val sup = capitalRepository.observeSuppliers().first().single()
        capitalRepository.deleteSupplier(sup.id).getOrThrow()
        assertTrue(capitalRepository.observeSuppliers().first().isEmpty())
        assertEquals(0L, supplyRepository.observeUser().first()!!.godownCases)

        supplyRepository.addShop("মুছবো দোকান", "ঠিকানা", "019", 0L, 50L).getOrThrow()
        val shop = supplyRepository.observeShops().first().single()
        val shopId = shop.id.toLong()
        srRepository.addManualBakiEntry(shop, shop.name, "2026-12-18", 2L, 0L, 300L, "পুরানো").getOrThrow()
        val bakiId = srRepository.observeBakiEntries().first().single().id
        srRepository.deleteBakiEntry(bakiId).getOrThrow()
        assertTrue(srRepository.observeBakiEntries().first().isEmpty())
        assertEquals(0L, supplyRepository.observeShops().first().single().dueAmount)

        supplyRepository.deleteShop(shopId).getOrThrow()
        assertTrue(supplyRepository.observeShops().first().isEmpty())
    }

    @Test
    fun `excel monthly report view renders yellow header, colored columns, month blocks, and controls`() {
        val shop = ShopRecord(id = "1", name = "সেলিম স্টোর", routeName = "মির্জাপুর", phone = "01735771569", dueAmount = 1_350L)
        val txs = listOf(
            com.example.model.EggTransaction(
                id = "1", txType = com.example.model.TxType.ORDER.name, shopId = "1", shopName = "সেলিম স্টোর",
                casesCount = 5L, piecesCount = 150L, ratePerCase = 270L,
                totalAmount = 1_350L, paidAmount = 0L, dueAmount = 1_350L,
                dateKey = "2026-07-05", monthKey = "2026-07", createdAtMillis = 1L
            ),
            com.example.model.EggTransaction(
                id = "2", txType = com.example.model.TxType.COLLECTION.name, shopId = "1", shopName = "সেলিম স্টোর",
                totalAmount = 1_350L, paidAmount = 1_350L, dueAmount = 0L,
                dateKey = "2026-07-08", monthKey = "2026-07", createdAtMillis = 2L
            )
        )

        composeRule.setContent {
            EggSupplyTheme {
                com.example.ui.screens.ExcelMonthlyReportView(
                    businessName = "Milon Fresh Egg Supply",
                    businessAddress = "মির্জাপুর টাঙ্গাইল",
                    businessPhone = "01735771569",
                    shops = listOf(shop),
                    transactions = txs,
                    onExportExcelCsv = { _, _ -> },
                    onRefresh = {},
                    onSelectTransaction = {}
                )
            }
        }

        composeRule.onNodeWithTag("excel_report_shop_dropdown").assertExists()
        composeRule.onNodeWithTag("excel_export_button").assertExists()
        composeRule.onNodeWithTag("excel_pdf_button").assertExists()
        composeRule.onNodeWithTag("excel_zoom_out").assertExists()
        composeRule.onNodeWithTag("excel_zoom_in").assertExists()
        composeRule.onNodeWithText("Milon Fresh Egg Supply").assertExists()
        composeRule.onNodeWithText("তারিখ").assertExists()
        composeRule.onNodeWithText("দর").assertExists()
        composeRule.onNodeWithText("মোট কেস").assertExists()
        composeRule.onNodeWithText("টোটাল দাম").assertExists()
        composeRule.onNodeWithText("বাকি").assertExists()
        assertTrue(composeRule.onAllNodesWithText("জমা").fetchSemanticsNodes().size >= 2)
        composeRule.onNodeWithText("মোট বাকি").assertExists()
        composeRule.onNodeWithText("জুলাই ২০২৬").assertExists()
        composeRule.onNodeWithText("আগের মাসের বাকি").assertExists()
        composeRule.onNodeWithText("মাসের মোট").assertExists()
    }
}



