package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.BengaliFormatters
import com.example.model.CapitalEntry
import com.example.model.CatalogProduct
import com.example.model.EggTransaction
import com.example.model.ShopRecord
import com.example.model.TxType
import com.example.ui.theme.EggAmberSoft
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldRich
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark
import com.example.ui.theme.EggRoyalBlueSoft
import java.util.Locale

@Composable
fun NewOrderDialog(
    shops: List<ShopRecord>,
    onCreateOrder: (
        shop: ShopRecord?,
        shopNameInput: String,
        cases: Long,
        loosePieces: Long,
        ratePerCase: Long,
        paidAmount: Long,
        profitAmount: Long,
        isPending: Boolean,
        note: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedShop by remember { mutableStateOf(shops.firstOrNull()) }
    var customShopName by remember { mutableStateOf("") }
    var casesInput by remember { mutableStateOf("1") }
    var looseInput by remember { mutableStateOf("0") }
    var rateInput by remember { mutableStateOf("3600") }
    var paidInput by remember { mutableStateOf("") }
    var profitInput by remember { mutableStateOf("200") }
    var isPending by remember { mutableStateOf(false) }
    var noteInput by remember { mutableStateOf("বয়লার ডিম") }

    val cases = casesInput.toLongOrNull() ?: 0L
    val loose = looseInput.toLongOrNull() ?: 0L
    val rate = rateInput.toLongOrNull() ?: 0L
    val totalPcs = (cases * 30L) + loose
    val computedTotal = kotlin.math.round((totalPcs / 30.0) * rate).toLong()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন অর্ডার কাটুন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (shops.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        shops.forEach { s ->
                            FilterChip(
                                selected = selectedShop?.id == s.id,
                                onClick = { selectedShop = s },
                                label = { Text(s.name) }
                            )
                        }
                        FilterChip(
                            selected = selectedShop == null,
                            onClick = { selectedShop = null },
                            label = { Text("অন্যান্য") }
                        )
                    }
                }

                if (selectedShop == null) {
                    OutlinedTextField(
                        value = customShopName,
                        onValueChange = { customShopName = it },
                        label = { Text("দোকান / ক্রেতার নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = casesInput,
                        onValueChange = { casesInput = it.filter(Char::isDigit) },
                        label = { Text("কেস") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = looseInput,
                        onValueChange = { looseInput = it.filter(Char::isDigit) },
                        label = { Text("খুচরা পিস") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rateInput,
                        onValueChange = { rateInput = it.filter(Char::isDigit) },
                        label = { Text("দর (প্রতি কেস)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = profitInput,
                        onValueChange = { profitInput = it.filter(Char::isDigit) },
                        label = { Text("লাভ (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "মোট বিল: ${BengaliFormatters.formatTaka(computedTotal)} (${BengaliFormatters.formatNumber(totalPcs)} পিস)",
                    style = MaterialTheme.typography.titleMedium,
                    color = EggRoyalBlue
                )

                OutlinedTextField(
                    value = paidInput,
                    onValueChange = { paidInput = it.filter(Char::isDigit) },
                    label = { Text("জমা টাকা (খালি রাখলে সম্পূর্ণ জমা)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("নোট / পণ্যের ধরন") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val paid = paidInput.toLongOrNull() ?: computedTotal
                    val profit = profitInput.toLongOrNull() ?: 0L
                    onCreateOrder(
                        selectedShop,
                        customShopName,
                        cases,
                        loose,
                        rate,
                        paid,
                        profit,
                        false,
                        noteInput
                    )
                    onDismiss()
                }
            ) {
                Text("সাবমিট")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
fun CollectionDialog(
    shops: List<ShopRecord>,
    onSaveCollection: (ShopRecord?, String, Long, String) -> Unit,
    onDismiss: () -> Unit
) {
    val dueShops = remember(shops) { shops.filter { it.dueAmount > 0L }.ifEmpty { shops } }
    var selectedShop by remember(dueShops) { mutableStateOf(dueShops.firstOrNull()) }
    var customShop by remember { mutableStateOf("") }
    var amountInput by remember(selectedShop?.id) {
        mutableStateOf((selectedShop?.dueAmount ?: 0L).takeIf { it > 0L }?.toString() ?: "")
    }
    var noteInput by remember { mutableStateOf("নগদ আদায়") }
    val parsedAmount = amountInput.toLongOrNull() ?: 0L
    val canSubmit = parsedAmount > 0L && (selectedShop != null || customShop.isNotBlank())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("বকেয়া কালেকশন", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (dueShops.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        dueShops.forEach { s ->
                            FilterChip(
                                selected = selectedShop?.id == s.id,
                                onClick = {
                                    selectedShop = s
                                    amountInput = if (s.dueAmount > 0L) s.dueAmount.toString() else ""
                                },
                                label = {
                                    Text("${s.name} (${BengaliFormatters.formatTaka(s.dueAmount, withUnit = false)})")
                                }
                            )
                        }
                        FilterChip(
                            selected = selectedShop == null,
                            onClick = {
                                selectedShop = null
                                amountInput = ""
                            },
                            label = { Text("অন্যান্য") }
                        )
                    }
                }
                selectedShop?.let { s ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (s.dueAmount > 0L) EggRedSoft else EggEmeraldSoft
                    ) {
                        Text(
                            text = if (s.dueAmount > 0L) {
                                "${s.name} • মোট বাকি: ${BengaliFormatters.formatTaka(s.dueAmount)}"
                            } else {
                                "${s.name} • কোনো বকেয়া নেই (পরিশোধিত)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (s.dueAmount > 0L) EggRed else EggEmeraldRich,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                if (selectedShop == null) {
                    OutlinedTextField(
                        value = customShop,
                        onValueChange = { customShop = it },
                        label = { Text("দোকান বা ডিলারের নাম") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter(Char::isDigit) },
                    label = { Text("কালেকশন পরিমাণ (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("collection_amount_input")
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("মন্তব্য") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = canSubmit,
                modifier = Modifier.testTag("collection_submit_button"),
                onClick = {
                    if (parsedAmount > 0L) {
                        onSaveCollection(selectedShop, customShop, parsedAmount, noteInput)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EggEmerald)
            ) {
                Text("জমা করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
fun QuickActionEntryDialog(
    txType: TxType,
    onSave: (title: String, amount: Long, pieces: Long, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var titleInput by remember {
        mutableStateOf(
            when (txType) {
                TxType.EXPENSE -> "ভ্যান ও যাতায়াত খরচ"
                TxType.MEMO -> "দৈনিক মেমো"
                TxType.BROKEN_EGG -> "ভাঙা ও ছোট ডিম"
                else -> txType.bnTitle
            }
        )
    }
    var amountInput by remember { mutableStateOf("") }
    var piecesInput by remember { mutableStateOf("0") }
    var noteInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(txType.bnTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("বিবরণ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter(Char::isDigit) },
                    label = { Text("টাকার পরিমাণ (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (txType == TxType.BROKEN_EGG) {
                    OutlinedTextField(
                        value = piecesInput,
                        onValueChange = { piecesInput = it.filter(Char::isDigit) },
                        label = { Text("ডিমের সংখ্যা (পিস)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("নোট (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountInput.toLongOrNull() ?: 0L
                    val pcs = piecesInput.toLongOrNull() ?: 0L
                    onSave(titleInput, amt, pcs, noteInput)
                    onDismiss()
                }
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
fun DealerSaleDialog(
    products: List<CatalogProduct>,
    godownTotalPieces: Long,
    onConfirmSale: (
        dealerName: String,
        dealerAddress: String,
        product: CatalogProduct?,
        cases: Long,
        loosePieces: Long,
        ratePerCase: Long,
        totalAmount: Long,
        paidAmount: Long,
        profitAmount: Long,
        paymentMethod: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val activeProducts = remember(products) {
        val stocked = products.filter { it.stockPieces > 0L }
        stocked.ifEmpty { products }
    }
    var selectedProductId by rememberSaveable { mutableStateOf(activeProducts.firstOrNull()?.id) }
    val selectedProduct = activeProducts.firstOrNull { it.id == selectedProductId } ?: activeProducts.firstOrNull()

    val defaultPerPiece = remember(selectedProduct?.id) {
        val casePrice = selectedProduct?.wholesalePricePerCase ?: 310L
        if (casePrice > 0L) String.format(Locale.US, "%.2f", casePrice.toDouble() / 30.0) else "10.00"
    }

    var dealerNameInput by rememberSaveable { mutableStateOf("") }
    var dealerAddressInput by rememberSaveable { mutableStateOf("") }
    var casesInput by rememberSaveable { mutableStateOf("10") }
    var looseInput by rememberSaveable { mutableStateOf("0") }
    var perPieceInput by rememberSaveable(selectedProduct?.id) { mutableStateOf(defaultPerPiece) }
    var paymentMethod by rememberSaveable { mutableStateOf("নগদ") }
    var paidInput by rememberSaveable { mutableStateOf("") }
    var paidManuallyEdited by rememberSaveable { mutableStateOf(false) }

    val cases = casesInput.toLongOrNull() ?: 0L
    val loose = looseInput.toLongOrNull() ?: 0L
    val totalPieces = (cases * 30L) + loose
    val perPieceDouble = perPieceInput.toDoubleOrNull() ?: 0.0
    val perPiecePoisha = kotlin.math.round(perPieceDouble * 100.0).toLong().coerceAtLeast(0L)
    val ratePerCase = kotlin.math.round(perPieceDouble * 30.0).toLong().coerceAtLeast(0L)
    val totalSaleAmount = kotlin.math.round((totalPieces.toDouble() * perPiecePoisha.toDouble()) / 100.0)
        .toLong()
        .coerceAtLeast(0L)
    val availablePieces = selectedProduct?.stockPieces ?: godownTotalPieces
    val hasEnoughStock = totalPieces <= availablePieces

    val buyCostTotal = if (selectedProduct != null && selectedProduct.purchasePricePerCase > 0L) {
        val carton = selectedProduct.cartonSize.coerceAtLeast(1L).toDouble()
        kotlin.math.round((totalPieces.toDouble() / carton) * selectedProduct.purchasePricePerCase.toDouble()).toLong()
    } else {
        0L
    }
    val profitAmount = if (selectedProduct != null && selectedProduct.purchasePricePerCase > 0L) {
        totalSaleAmount - buyCostTotal
    } else {
        0L
    }

    val paidAmount = when {
        paymentMethod == "বাকি" -> 0L
        !paidManuallyEdited && paidInput.isBlank() -> totalSaleAmount
        else -> (paidInput.toLongOrNull() ?: 0L).coerceIn(0L, totalSaleAmount)
    }
    val dueAmount = (totalSaleAmount - paidAmount).coerceAtLeast(0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ডিলারের কাছে ডিম বিক্রি", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (activeProducts.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeProducts.forEach { prod ->
                            FilterChip(
                                selected = selectedProduct?.id == prod.id,
                                onClick = { selectedProductId = prod.id },
                                label = {
                                    Text("${prod.name} (${BengaliFormatters.formatNumber(prod.stockCases)} কেস)")
                                }
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (hasEnoughStock) EggRoyalBlueSoft else EggRedSoft
                ) {
                    Text(
                        text = "উপলব্ধ স্টক: ${BengaliFormatters.formatNumber(availablePieces / 30L)} কেস ${
                            BengaliFormatters.formatNumber(availablePieces % 30L)
                        } পিস (${BengaliFormatters.formatNumber(availablePieces)} পিস)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (hasEnoughStock) EggRoyalBlueDark else EggRed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                OutlinedTextField(
                    value = dealerNameInput,
                    onValueChange = { dealerNameInput = it },
                    label = { Text("ডিলারের নাম (যেমন: জামাল ডিলার)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dealer_sale_name_input")
                )

                OutlinedTextField(
                    value = dealerAddressInput,
                    onValueChange = { dealerAddressInput = it },
                    label = { Text("ঠিকানা / মোবাইল (ঐচ্ছিক)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dealer_sale_address_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = casesInput,
                        onValueChange = { casesInput = it.filter(Char::isDigit) },
                        label = { Text("কেস (×৩০)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dealer_sale_cases_input")
                    )
                    OutlinedTextField(
                        value = looseInput,
                        onValueChange = { looseInput = it.filter(Char::isDigit) },
                        label = { Text("খুচরা পিস") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dealer_sale_loose_input")
                    )
                }

                OutlinedTextField(
                    value = perPieceInput,
                    onValueChange = { perPieceInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("১ পিস ডিমের দাম (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dealer_sale_per_piece_input")
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (hasEnoughStock) EggEmeraldSoft else EggRedSoft
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "প্রতি কেস (৩০ পিস): ${BengaliFormatters.formatTaka(ratePerCase)} • মোট ডিম: ${
                                BengaliFormatters.formatNumber(cases)
                            } কেস (${BengaliFormatters.formatNumber(totalPieces)} পিস)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = EggRoyalBlueDark
                        )
                        Text(
                            text = "মোট বিক্রয় বিল: ${BengaliFormatters.formatTaka(totalSaleAmount)} • লাভ: ${
                                BengaliFormatters.formatTaka(profitAmount)
                            }",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (profitAmount >= 0L) EggEmeraldRich else EggRed
                        )
                        if (!hasEnoughStock) {
                            Text(
                                text = "স্টকে পর্যাপ্ত ডিম নেই! আগে স্টক করুন অথবা কেস কমান।",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EggRed
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("নগদ", "বাকি", "আংশিক").forEach { mode ->
                        FilterChip(
                            selected = paymentMethod == mode,
                            onClick = {
                                paymentMethod = mode
                                paidManuallyEdited = true
                                paidInput = when (mode) {
                                    "নগদ" -> totalSaleAmount.toString()
                                    "বাকি" -> "0"
                                    else -> paidInput.ifBlank { "0" }
                                }
                            },
                            label = { Text(mode) }
                        )
                    }
                }

                OutlinedTextField(
                    value = if (paymentMethod == "বাকি") "0" else if (!paidManuallyEdited && paidInput.isBlank()) totalSaleAmount.toString() else paidInput,
                    onValueChange = {
                        paidManuallyEdited = true
                        paymentMethod = "আংশিক"
                        paidInput = it.filter(Char::isDigit)
                    },
                    label = { Text("নগদ জমা (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dealer_sale_paid_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "মূলধনে জমা হবে: ${BengaliFormatters.formatTaka(paidAmount)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = EggEmeraldRich
                    )
                    Text(
                        text = "বাকি: ${BengaliFormatters.formatTaka(dueAmount)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (dueAmount > 0L) EggRed else EggEmeraldRich
                    )
                }
                if (dueAmount > 0L) {
                    Surface(shape = RoundedCornerShape(8.dp), color = EggAmberSoft) {
                        Text(
                            text = "বাকি ${BengaliFormatters.formatTaka(dueAmount)} ডিলারের নামে বাকি খাতায় যুক্ত হবে",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EggRed,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = totalPieces > 0L && perPiecePoisha > 0L && hasEnoughStock,
                modifier = Modifier.testTag("dealer_sale_submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EggEmerald),
                onClick = {
                    val cleanDealer = dealerNameInput.trim().ifBlank { "ডিলার ক্রেতা" }
                    val cleanAddress = dealerAddressInput.trim().ifBlank { "ডিলার বিক্রি" }
                    onConfirmSale(
                        cleanDealer,
                        cleanAddress,
                        selectedProduct,
                        cases,
                        loose,
                        ratePerCase,
                        totalSaleAmount,
                        paidAmount,
                        profitAmount,
                        paymentMethod
                    )
                    onDismiss()
                }
            ) {
                Text("ডিলারের কাছে বিক্রি করুন", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
fun EditTargetDialog(
    currentTarget: Long,
    onSave: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var targetInput by remember { mutableStateOf(currentTarget.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("মাসিক লাভের টার্গেট") },
        text = {
            OutlinedTextField(
                value = targetInput,
                onValueChange = { targetInput = it.filter(Char::isDigit) },
                label = { Text("টার্গেট পরিমাণ (৳)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(targetInput.toLongOrNull() ?: currentTarget)
                    onDismiss()
                }
            ) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}


@Composable
fun EggCalculatorDialog(onDismiss: () -> Unit) {
    var casesInput by remember { mutableStateOf("") }
    var looseInput by remember { mutableStateOf("") }
    var rateInput by remember { mutableStateOf("") }

    val cases = casesInput.toLongOrNull() ?: 0L
    val loose = looseInput.toLongOrNull() ?: 0L
    val ratePerCase = rateInput.toDoubleOrNull() ?: 0.0
    val totalPieces = (cases * 30L) + loose
    val totalTaka = kotlin.math.round((totalPieces / 30.0) * ratePerCase).toLong()
    val perPieceRate = if (ratePerCase > 0.0) ratePerCase / 30.0 else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ডিম ও টাকার ক্যালকুলেটর") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = casesInput,
                        onValueChange = { casesInput = it.filter(Char::isDigit) },
                        label = { Text("কেস (×৩০)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = looseInput,
                        onValueChange = { looseInput = it.filter(Char::isDigit) },
                        label = { Text("খুচরা পিস") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = rateInput,
                    onValueChange = { rateInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("প্রতি কেস দাম (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "মোট ডিম: ${BengaliFormatters.formatNumber(totalPieces)} পিস",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "মোট টাকা: ${BengaliFormatters.formatTaka(totalTaka)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = EggRed
                        )
                        Text(
                            text = "প্রতি পিস: ৳${String.format("%.2f", perPieceRate)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            casesInput = ""
                            looseInput = ""
                            rateInput = ""
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("মুছুন")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("ঠিক আছে") }
        }
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String = "স্থায়ীভাবে মুছে ফেলবেন?",
    message: String,
    confirmText: String = "হ্যাঁ, মুছে ফেলুন",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, color = EggRed) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = EggRed),
                modifier = Modifier.testTag("confirm_delete_button")
            ) {
                Text(confirmText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_delete_button")) {
                Text("বাতিল")
            }
        }
    )
}

@Composable
fun EditShopDialog(
    shop: ShopRecord,
    onSave: (shopId: Long, name: String, routeName: String, phone: String, dueAmount: Long) -> Unit,
    onDelete: ((shopId: Long) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var name by remember(shop.id) { mutableStateOf(shop.name) }
    var routeName by remember(shop.id) { mutableStateOf(shop.routeName) }
    var phone by remember(shop.id) { mutableStateOf(shop.phone) }
    var dueText by remember(shop.id) { mutableStateOf(shop.dueAmount.toString()) }
    var confirmDelete by remember { mutableStateOf(false) }

    val shopIdLong = shop.id.toLongOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("দোকানের তথ্য এডিট করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("দোকানের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_shop_name")
                )
                OutlinedTextField(
                    value = routeName,
                    onValueChange = { routeName = it },
                    label = { Text("ঠিকানা / বাজার / রুট") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_shop_address")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নং") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_shop_phone")
                )
                OutlinedTextField(
                    value = dueText,
                    onValueChange = { dueText = it.filter(Char::isDigit) },
                    label = { Text("বর্তমান বকেয়া (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_shop_due")
                )
                if (onDelete != null && shopIdLong != null) {
                    TextButton(
                        onClick = { confirmDelete = true },
                        modifier = Modifier.testTag("edit_shop_delete_trigger")
                    ) {
                        Text("এই দোকান স্থায়ীভাবে মুছে ফেলুন", color = EggRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (shopIdLong != null && name.isNotBlank()) {
                        onSave(
                            shopIdLong,
                            name.trim(),
                            routeName.trim(),
                            phone.trim(),
                            dueText.toLongOrNull() ?: 0L
                        )
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank() && shopIdLong != null,
                modifier = Modifier.testTag("save_shop_edit_button")
            ) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )

    if (confirmDelete && onDelete != null && shopIdLong != null) {
        ConfirmDeleteDialog(
            title = "দোকান মুছে ফেলবেন?",
            message = "\"${shop.name}\" এবং এর বাকি হিসাব অ্যাপ থেকে স্থায়ীভাবে মুছে যাবে।",
            onConfirm = {
                onDelete(shopIdLong)
                onDismiss()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
fun EditTransactionDialog(
    tx: EggTransaction,
    onSave: (
        txId: Long,
        shopName: String,
        piecesCount: Long,
        ratePerCase: Long,
        totalAmount: Long,
        paidAmount: Long,
        note: String,
        dateKey: String
    ) -> Unit,
    onDelete: (txId: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val txType = TxType.fromRaw(tx.txType)
    val isOrder = txType == TxType.ORDER
    var shopName by remember(tx.id) { mutableStateOf(tx.shopName) }
    var casesText by remember(tx.id) { mutableStateOf((tx.piecesCount / 30L).toString()) }
    var looseText by remember(tx.id) { mutableStateOf((tx.piecesCount % 30L).toString()) }
    var rateText by remember(tx.id) { mutableStateOf(tx.ratePerCase.toString()) }
    var totalText by remember(tx.id) { mutableStateOf(tx.totalAmount.toString()) }
    var paidText by remember(tx.id) { mutableStateOf(tx.paidAmount.toString()) }
    var dateKey by remember(tx.id) { mutableStateOf(tx.dateKey) }
    var note by remember(tx.id) { mutableStateOf(tx.note.orEmpty()) }
    var confirmDelete by remember { mutableStateOf(false) }

    val cases = casesText.toLongOrNull() ?: 0L
    val loose = looseText.toLongOrNull() ?: 0L
    val rate = rateText.toLongOrNull() ?: 0L
    val totalPieces = if (isOrder) (cases * 30L) + loose else tx.piecesCount
    val computedTotal = totalText.toLongOrNull() ?: 0L
    val computedPaid = paidText.toLongOrNull() ?: 0L
    val computedDue = if (isOrder) (computedTotal - computedPaid).coerceAtLeast(0L) else 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when (txType) {
                    TxType.COLLECTION -> "জমা / কালেকশন এডিট"
                    TxType.ORDER -> "অর্ডার / বিক্রি এডিট"
                    else -> "${txType.bnTitle} এডিট"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = shopName,
                    onValueChange = { shopName = it },
                    label = { Text("দোকান / বিবরণ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_tx_shop")
                )
                OutlinedTextField(
                    value = dateKey,
                    onValueChange = { dateKey = it },
                    label = { Text("তারিখ (yyyy-MM-dd)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_tx_date")
                )
                if (isOrder) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = casesText,
                            onValueChange = { v ->
                                val clean = v.filter(Char::isDigit)
                                casesText = clean
                                val pcs = ((clean.toLongOrNull() ?: 0L) * 30L) + loose
                                if (rate > 0L) {
                                    totalText = kotlin.math.round((pcs / 30.0) * rate).toLong().toString()
                                }
                            },
                            label = { Text("কেস") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = looseText,
                            onValueChange = { v ->
                                val clean = v.filter(Char::isDigit)
                                looseText = clean
                                val pcs = (cases * 30L) + (clean.toLongOrNull() ?: 0L)
                                if (rate > 0L) {
                                    totalText = kotlin.math.round((pcs / 30.0) * rate).toLong().toString()
                                }
                            },
                            label = { Text("পিস") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { v ->
                            val clean = v.filter(Char::isDigit)
                            rateText = clean
                            val r = clean.toLongOrNull() ?: 0L
                            if (r > 0L) {
                                totalText = kotlin.math.round((totalPieces / 30.0) * r).toLong().toString()
                            }
                        },
                        label = { Text("প্রতি কেস দর (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = totalText,
                        onValueChange = { totalText = it.filter(Char::isDigit) },
                        label = { Text("মোট বিল (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = paidText,
                    onValueChange = {
                        val clean = it.filter(Char::isDigit)
                        paidText = clean
                        if (!isOrder) totalText = clean
                    },
                    label = { Text(if (isOrder) "নগদ জমা (৳)" else "জমা / পরিশোধিত টাকা (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_tx_paid")
                )
                if (isOrder) {
                    Text(
                        text = "বাকি: ${BengaliFormatters.formatTaka(computedDue)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (computedDue > 0L) EggRed else EggEmerald
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("নোট") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = { confirmDelete = true },
                    modifier = Modifier.testTag("edit_tx_delete_trigger")
                ) {
                    Text("এই হিসাব স্থায়ীভাবে মুছে ফেলুন", color = EggRed, fontWeight = FontWeight.Bold)
                }
            }
        },
    confirmButton = {
            Button(
                onClick = {
                    val txIdLong = tx.id.toLongOrNull() ?: return@Button
                    val resolvedTotal = if (isOrder) computedTotal else computedPaid
                    onSave(
                        txIdLong,
                        shopName.trim().ifBlank { tx.shopName },
                        totalPieces,
                        if (isOrder) rate else 0L,
                        resolvedTotal,
                        computedPaid,
                        note.trim(),
                        dateKey.trim().ifBlank { tx.dateKey }
                    )
                    onDismiss()
                },
                enabled = tx.id.toLongOrNull() != null,
                modifier = Modifier.testTag("save_tx_edit_button")
            ) {
                Text("আপডেট করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )

    if (confirmDelete) {
        ConfirmDeleteDialog(
            title = "হিসাব মুছে ফেলবেন?",
            message = "${tx.shopName}-এর ${BengaliFormatters.formatTaka(if (isOrder) tx.totalAmount else tx.paidAmount)} টাকার এই এন্ট্রি স্থায়ীভাবে মুছে স্টক ও বকেয়া সমন্বয় হবে।",
            onConfirm = {
                tx.id.toLongOrNull()?.let(onDelete)
                onDismiss()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

