package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Warehouse
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BengaliFormatters
import com.example.model.EggSupplyUser
import com.example.model.EggTransaction
import com.example.model.TxStatus
import com.example.model.TxType
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditTransactionDialog
import com.example.ui.theme.EggAmber
import com.example.ui.theme.EggAmberBorder
import com.example.ui.theme.EggAmberSoft
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldBright
import com.example.ui.theme.EggEmeraldRich
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggGold
import com.example.ui.theme.EggPendingBg
import com.example.ui.theme.EggPendingBorder
import com.example.ui.theme.EggPurple
import com.example.ui.theme.EggPurpleSoft
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark
import com.example.ui.theme.EggRoyalBlueSoft
import com.example.ui.theme.EggSlateDark
import com.example.ui.theme.EggTeal
import com.example.ui.theme.EggTealSoft
import com.example.ui.viewmodel.HomeDashboardMetrics

@Composable
fun EggHomeScreen(
    user: EggSupplyUser?,
    metrics: HomeDashboardMetrics,
    remainingCapital: Long,
    totalSupplierDue: Long,
    todayCasesTotal: Long = 0L,
    caseCommissionEarned: Long = 0L,
    lowStockCount: Int = 0,
    brokenUnsoldCount: Long = 0L,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenNewOrder: () -> Unit,
    onOpenDealerStock: () -> Unit,
    onOpenCapital: () -> Unit,
    onOpenFarmStock: () -> Unit,
    onOpenSupplierLedger: () -> Unit,
    onOpenCashbook: () -> Unit,
    onOpenShopsRoute: () -> Unit,
    onOpenProfitTab: () -> Unit,
    onOpenOrdersTab: () -> Unit,
    onOpenCollectionDialog: () -> Unit,
    onOpenQuickAction: (TxType) -> Unit,
    onEditMonthlyTarget: () -> Unit,
    onOpenNearbyShops: () -> Unit,
    onEditCaseCommission: () -> Unit = {},
    onOpenCatalog: () -> Unit = {},
    onOpenGodownVan: () -> Unit = {},
    onOpenBrokenDamage: () -> Unit = {},
    onOpenHouseholdSales: () -> Unit = {},
    onOpenBakiLedger: () -> Unit = {},
    onOpenMemoHistory: () -> Unit = {},
    onOpenPersonalLedger: () -> Unit = {},
    onOpenWorkerSalary: () -> Unit = {},
    onOpenRoutePlanner: () -> Unit = {},
    onOpenReportsAudit: () -> Unit = {},
    onEditTransaction: (Long, String, Long, Long, Long, Long, String, String) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onDeleteTransaction: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val (dayOfMonth, totalDays, remainingDays) = BengaliFormatters.monthProgress()
    var editingTx by remember { mutableStateOf<EggTransaction?>(null) }
    var deletingTx by remember { mutableStateOf<EggTransaction?>(null) }
    val (greetingText, greetingEmoji) = BengaliFormatters.bengaliTimeGreeting()
    val godownCases = user?.godownCases ?: 0L
    val godownLoose = user?.godownLoosePieces ?: 0L
    val godownTotalPcs = (godownCases * 30L) + godownLoose
    val vanCases = user?.vanCases ?: 0L
    val vanLoose = user?.vanLoosePieces ?: 0L
    val vanTotalPcs = (vanCases * 30L) + vanLoose

    val monthlyTarget = user?.monthlyProfitTarget ?: 50000L
    val monthlyEarned = metrics.monthProfitEarned
    val monthlyRemaining = (monthlyTarget - monthlyEarned).coerceAtLeast(0L)
    val dailyNeeded = if (remainingDays > 0) monthlyRemaining / remainingDays else monthlyRemaining
    val initialDailyTarget = if (totalDays > 0) monthlyTarget / totalDays else monthlyTarget
    val todayMoreNeeded = (dailyNeeded - metrics.todayProfit).coerceAtLeast(0L)
    val progressFraction = if (monthlyTarget > 0L) {
        (monthlyEarned.toFloat() / monthlyTarget.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // 1. Royal Blue Header + Overlapping 8-Card Metric Grid
        item {
            OverlappingHeaderLayout(overlap = 38.dp) {
                // Blue gradient header background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(EggRoyalBlue, EggRoyalBlueDark)
                            )
                        )
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 52.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Profile logo + Day/Greeting/Name + 3 icon buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Milon Fresh Egg Supply Logo Badge
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White,
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(EggEmeraldSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Egg,
                                                contentDescription = "Milon Fresh Egg Supply",
                                                tint = EggGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = "Milon",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EggEmeraldRich,
                                            lineHeight = 11.sp
                                        )
                                        Text(
                                            text = "Egg Supply",
                                            fontSize = 7.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = EggSlateDark,
                                            lineHeight = 8.sp
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = BengaliFormatters.bengaliWeekday(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "আসসালামু আলাইকুম 👋",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White.copy(alpha = 0.96f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${user?.displayName ?: "Md Milon Mia"} • ${user?.roleTitle ?: "এসআর"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.88f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                HeaderCircleIconButton(
                                    icon = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = "থিম পরিবর্তন",
                                    onClick = onToggleTheme
                                )
                                HeaderCircleIconButton(
                                    icon = Icons.Rounded.Home,
                                    contentDescription = "হোম",
                                    onClick = { coroutineScope.launch { listState.animateScrollToItem(0) } }
                                )
                                HeaderCircleIconButton(
                                    icon = Icons.Rounded.Notifications,
                                    contentDescription = "নোটিফিকেশন",
                                    onClick = onOpenNotifications
                                )
                            }
                        }

                        // 3 Date Pills (Bengali | Hijri | Gregorian)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DatePill(
                                text = "🇧🇩 ${BengaliFormatters.bengaliCalendarDateLabel()}",
                                modifier = Modifier.weight(1f)
                            )
                            DatePill(
                                text = "🕌 ${BengaliFormatters.hijriDateLabel()}",
                                modifier = Modifier.weight(1f)
                            )
                            DatePill(
                                text = "📅 ${BengaliFormatters.gregorianDateLabel()}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 8-Card 2x4 Grid overlapping bottom edge of blue header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Row 1: আজকের বিক্রি | আজকের কালেকশন
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricGridCard(
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            iconBg = EggRoyalBlue,
                            chartTintBg = EggRoyalBlueSoft,
                            title = "আজকের বিক্রি",
                            titleColor = EggRoyalBlue,
                            value = BengaliFormatters.formatTaka(metrics.todaySales),
                            valueColor = EggRoyalBlue,
                            onClick = onOpenOrdersTab,
                            onChartClick = onOpenProfitTab,
                            modifier = Modifier.weight(1f)
                        )
                        MetricGridCard(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            iconBg = EggEmerald,
                            chartTintBg = EggEmeraldSoft,
                            title = "আজকের কালেকশন",
                            titleColor = EggEmerald,
                            value = BengaliFormatters.formatTaka(metrics.todayCollection),
                            valueColor = EggEmerald,
                            onClick = onOpenCollectionDialog,
                            onChartClick = onOpenProfitTab,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 2: আজকের বকেয়া | ডিলার
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricGridCard(
                            icon = Icons.Rounded.WarningAmber,
                            iconBg = EggRed,
                            chartTintBg = EggRedSoft,
                            title = "আজকের বকেয়া",
                            titleColor = EggRed,
                            value = BengaliFormatters.formatTaka(metrics.todayDue),
                            valueColor = EggRed,
                            onClick = onOpenCollectionDialog,
                            onChartClick = onOpenProfitTab,
                            modifier = Modifier.weight(1f)
                        )
                        MetricGridCard(
                            icon = Icons.Rounded.Storefront,
                            iconBg = EggAmber,
                            chartTintBg = EggAmberSoft,
                            title = "ডিম বিক্রি • ডিলার",
                            titleColor = EggAmber,
                            value = "ডিলার",
                            valueColor = EggAmber,
                            onClick = onOpenDealerStock,
                            onChartClick = onOpenDealerStock,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dealer_sale_card_button")
                        )
                    }

                    // Row 3: গোডাউন | আজকের লাভ
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GodownMetricCard(
                            cases = godownCases,
                            loosePieces = godownLoose,
                            totalPieces = godownTotalPcs,
                            onClick = onOpenGodownVan,
                            modifier = Modifier.weight(1f)
                        )
                        MetricGridCard(
                            icon = Icons.Rounded.MonetizationOn,
                            iconBg = EggPurple,
                            chartTintBg = EggPurpleSoft,
                            title = "আজকের লাভ",
                            titleColor = EggPurple,
                            value = BengaliFormatters.formatTaka(metrics.todayProfit),
                            valueColor = EggPurple,
                            onClick = onOpenProfitTab,
                            onChartClick = onOpenReportsAudit,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 4: আজকের কেস ও কমিশন | দোকান / দোকান তালিকা
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val caseCardTitle = if (caseCommissionEarned > 0L) {
                            "কমিশন ${BengaliFormatters.formatTaka(caseCommissionEarned, false)}"
                        } else if (vanCases > 0L) {
                            "বিক্রি কেস • ভ্যান ${BengaliFormatters.formatNumber(vanCases)} কেস"
                        } else {
                            "আজকের বিক্রি কেস • এডিট"
                        }
                        MetricGridCard(
                            icon = Icons.Rounded.Egg,
                            iconBg = EggRoyalBlue,
                            chartTintBg = EggRoyalBlueSoft,
                            title = caseCardTitle,
                            titleColor = if (caseCommissionEarned > 0L) EggEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            value = "${BengaliFormatters.formatNumber(todayCasesTotal)} কেস",
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            onClick = onEditCaseCommission,
                            onChartClick = onEditCaseCommission,
                            modifier = Modifier.weight(1f)
                        )
                        MetricGridCard(
                            icon = Icons.Rounded.Storefront,
                            iconBg = EggGold,
                            chartTintBg = null,
                            title = "দোকান",
                            titleColor = EggGold,
                            value = "দোকান তালিকা",
                            valueColor = EggGold,
                            borderColor = EggAmberBorder,
                            onClick = onOpenShopsRoute,
                            onChartClick = null,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Greeting + Primary Blue CTA ("নতুন অর্ডার কাটুন") + GPS Pill
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "$greetingText $greetingEmoji",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Primary CTA Card: নতুন অর্ডার কাটুন
                Surface(
                    onClick = onOpenNewOrder,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_order_cta_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(EggRoyalBlue, EggRoyalBlueDark)
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "নতুন অর্ডার কাটুন",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "দোকান → পণ্য → সাবমিট ⚡",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // GPS Nearby Shops Pill
                Surface(
                    onClick = onOpenNearbyShops,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gps_nearby_shops_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = EggRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "GPS দিয়ে কাছের দোকান দেখুন",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. আজকের পেন্ডিং কাজ (Warm Cream Card)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = EggPendingBg),
                border = BorderStroke(1.dp, EggPendingBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = EggGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "বকেয়া কালেকশন",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EggSlateDark
                        )
                    }

                    PendingTaskRow(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        iconTint = EggRed,
                        label = "${BengaliFormatters.formatNumber(metrics.pendingCollectionCount.toLong())}টা কালেকশন বাকি (${
                            BengaliFormatters.formatTaka(-metrics.pendingCollectionDueTotal, withUnit = false)
                        })",
                        onClick = onOpenCollectionDialog
                    )
                }
            }
        }

        // 4. কুইক অ্যাকশন (4 cards: খরচ, মেমো, ভাঙা / ছোট ডিম, হিসাব খাতা)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "কুইক অ্যাকশন",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.ReceiptLong,
                        iconBg = EggRed,
                        label = "খরচ",
                        onClick = { onOpenQuickAction(TxType.EXPENSE) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Description,
                        iconBg = EggSlateDark,
                        label = "মেমো ইতিহাস",
                        onClick = onOpenMemoHistory,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.BrokenImage,
                        iconBg = EggAmber,
                        label = "ভাঙা / ছোট ডিম",
                        subLabel = if (brokenUnsoldCount > 0L) "${BengaliFormatters.formatNumber(brokenUnsoldCount)} পিস" else null,
                        subLabelColor = EggRed,
                        onClick = onOpenBrokenDamage,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.EditNote,
                        iconBg = EggEmeraldBright,
                        label = "ব্যক্তিগত খাতা",
                        onClick = onOpenPersonalLedger,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Business Capital & Farm Stock Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.AccountBalance,
                        iconBg = EggRoyalBlue,
                        label = "মূলধন",
                        subLabel = BengaliFormatters.formatTaka(remainingCapital, withUnit = false),
                        subLabelColor = EggRoyalBlue,
                        highlightBorder = true,
                        onClick = onOpenCapital,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("capital_menu_button")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Inventory2,
                        iconBg = EggTeal,
                        label = "খামারি স্টক",
                        onClick = onOpenFarmStock,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("farm_stock_menu_button")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Payments,
                        iconBg = EggPurple,
                        label = "খামারি লেজার",
                        subLabel = if (totalSupplierDue > 0L) {
                            "পাওনা ${BengaliFormatters.formatTaka(totalSupplierDue, withUnit = false)}"
                        } else null,
                        subLabelColor = EggRed,
                        onClick = onOpenSupplierLedger,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("supplier_ledger_menu_button")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.MenuBook,
                        iconBg = EggEmerald,
                        label = "ক্যাশবুক",
                        onClick = onOpenCashbook,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cashbook_menu_button")
                    )
                }

                Text(
                    text = "সব মডিউল ও টুলস",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.Storefront,
                        iconBg = EggRoyalBlue,
                        label = "পণ্য ক্যাটালগ",
                        subLabel = if (lowStockCount > 0) "${BengaliFormatters.formatNumber(lowStockCount.toLong())} লো-স্টক" else null,
                        subLabelColor = EggRed,
                        onClick = onOpenCatalog,
                        modifier = Modifier.weight(1f).testTag("catalog_menu_button")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.LocalShipping,
                        iconBg = EggTeal,
                        label = "গোডাউন ও ভ্যান",
                        onClick = onOpenGodownVan,
                        modifier = Modifier.weight(1f).testTag("godown_van_menu_button")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Home,
                        iconBg = EggEmeraldBright,
                        label = "বাসাবাড়ি বিক্রি",
                        onClick = onOpenHouseholdSales,
                        modifier = Modifier.weight(1f).testTag("household_sales_menu_button")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        iconBg = EggRed,
                        label = "বাকি খাতা",
                        subLabel = if (metrics.pendingCollectionDueTotal > 0L) BengaliFormatters.formatTaka(metrics.pendingCollectionDueTotal, false) else null,
                        subLabelColor = EggRed,
                        onClick = onOpenBakiLedger,
                        modifier = Modifier.weight(1f).testTag("baki_ledger_menu_button")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionCard(
                        icon = Icons.Rounded.Map,
                        iconBg = EggTeal,
                        label = "রুট প্ল্যানার",
                        onClick = onOpenRoutePlanner,
                        modifier = Modifier.weight(1f).testTag("route_planner_menu_button")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.Badge,
                        iconBg = EggPurple,
                        label = "কর্মী বেতন",
                        onClick = onOpenWorkerSalary,
                        modifier = Modifier.weight(1f).testTag("worker_salary_menu_button")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.FactCheck,
                        iconBg = EggEmerald,
                        label = "রিপোর্ট ও অডিট",
                        onClick = onOpenReportsAudit,
                        modifier = Modifier.weight(1f).testTag("reports_audit_menu_button")
                    )
                    QuickActionCard(
                        icon = Icons.Rounded.EditNote,
                        iconBg = EggGold,
                        label = "কমিশন এডিট",
                        onClick = onEditCaseCommission,
                        modifier = Modifier.weight(1f).testTag("commission_edit_menu_button")
                    )
                }
            }
        }

        // 5. মাসিক লাভের টার্গেট (Monthly Profit Target Card)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header with edit pencil + concentric green target icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = onEditMonthlyTarget,
                            modifier = Modifier.testTag("edit_monthly_target_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "টার্গেট পরিবর্তন",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EggEmeraldBright),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrackChanges,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "মাসিক লাভের টার্গেট",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${BengaliFormatters.formatNumber(dayOfMonth.toLong())}/${
                                    BengaliFormatters.formatNumber(totalDays.toLong())
                                } দিন • বাকি ${BengaliFormatters.formatNumber(remainingDays.toLong())} দিন",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 3 Mini Target Stat Boxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TargetMiniStat(
                            label = "টার্গেট",
                            value = BengaliFormatters.formatTaka(monthlyTarget),
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        TargetMiniStat(
                            label = "অর্জিত",
                            value = BengaliFormatters.formatTaka(monthlyEarned),
                            valueColor = EggEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        TargetMiniStat(
                            label = "বাকি",
                            value = BengaliFormatters.formatTaka(monthlyRemaining),
                            valueColor = EggGold,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = EggEmeraldBright,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    // Inner Emerald Gradient Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(EggEmeraldRich, EggEmeraldBright)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = "🎯 প্রতিদিন লাভ করতে হবে",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                    Text(
                                        text = BengaliFormatters.formatTaka(dailyNeeded),
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "● আজকের লাভ",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                    Text(
                                        text = BengaliFormatters.formatTaka(metrics.todayProfit),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = "আজ আরও দরকার ${BengaliFormatters.formatTaka(todayMoreNeeded)} • শুরুর হিসাব ${
                                    BengaliFormatters.formatTaka(initialDailyTarget)
                                }/দিন",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // 6. আজকের সাম্প্রতিক কার্যক্রম (Recent Activity)
        item {
            Text(
                text = "আজকের সাম্প্রতিক কার্যক্রম",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 8.dp)
            )
        }

        if (metrics.todayActivities.isEmpty()) {
            item {
                Text(
                    text = "আজকে এখনো কোনো বিক্রি হয়নি",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 22.dp, horizontal = 16.dp)
                )
            }
        } else {
            items(metrics.todayActivities, key = { it.id }) { tx ->
                RecentActivityItem(
                    tx = tx,
                    onEdit = { editingTx = tx },
                    onDelete = { deletingTx = tx },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }
        }
    }

    editingTx?.let { tx ->
        EditTransactionDialog(
            tx = tx,
            onSave = onEditTransaction,
            onDelete = onDeleteTransaction,
            onDismiss = { editingTx = null }
        )
    }

    deletingTx?.let { tx ->
        ConfirmDeleteDialog(
            title = "হিসাব মুছে ফেলবেন?",
            message = "${tx.shopName}-এর ${BengaliFormatters.formatTaka(tx.totalAmount)} টাকার এই হিসাব স্থায়ীভাবে মুছে যাবে।",
            onConfirm = { tx.id.toLongOrNull()?.let(onDeleteTransaction) },
            onDismiss = { deletingTx = null }
        )
    }
}

@Composable
private fun HeaderCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun DatePill(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = Color.White.copy(alpha = 0.18f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun MetricGridCard(
    icon: ImageVector,
    iconBg: Color,
    chartTintBg: Color?,
    title: String,
    titleColor: Color,
    value: String,
    valueColor: Color,
    borderColor: Color? = null,
    onClick: () -> Unit,
    onChartClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(106.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            width = if (borderColor != null) 1.2.dp else 0.8.dp,
            color = borderColor ?: MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (chartTintBg != null && onChartClick != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .clickable { onChartClick() },
                    contentAlignment = Alignment.TopEnd
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 38.dp)
                            .clip(RoundedCornerShape(bottomStart = 14.dp))
                            .background(chartTintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BarChart,
                            contentDescription = "বিশ্লেষণ দেখুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    if (title.isNotBlank()) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = valueColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun GodownMetricCard(
    cases: Long,
    loosePieces: Long,
    totalPieces: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(106.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(width = 44.dp, height = 38.dp)
                    .clip(RoundedCornerShape(bottomStart = 14.dp))
                    .background(EggTealSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.BarChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 11.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(EggTeal),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warehouse,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "গোডাউন",
                            fontSize = 10.sp,
                            color = EggTeal,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 11.sp
                        )
                        Text(
                            text = "${BengaliFormatters.formatNumber(cases)} কেস ${BengaliFormatters.formatNumber(loosePieces)} পিস",
                            style = MaterialTheme.typography.labelLarge,
                            color = EggTeal,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Text(
                    text = "মোট ${BengaliFormatters.formatNumber(totalPieces)} পিস",
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "বয়লার ডিম",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${BengaliFormatters.formatNumber(cases)} কেস ${BengaliFormatters.formatNumber(loosePieces)} পিস",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun PendingTaskRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = EggSlateDark
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8)
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    iconBg: Color,
    label: String,
    subLabel: String? = null,
    subLabelColor: Color = EggRoyalBlue,
    highlightBorder: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .heightIn(min = 108.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (highlightBorder) 3.dp else 2.dp),
        border = BorderStroke(
            width = if (highlightBorder) 1.4.dp else 0.8.dp,
            color = if (highlightBorder) EggRoyalBlue.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    lineHeight = 14.sp
                )
                if (!subLabel.isNullOrBlank()) {
                    Text(
                        text = subLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = subLabelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun TargetMiniStat(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentActivityItem(
    tx: EggTransaction,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val type = TxType.fromRaw(tx.txType)
    val status = TxStatus.fromRaw(tx.status)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${tx.shopName} • ${type.bnTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val details = buildString {
                    if (tx.piecesCount > 0L) {
                        append("${BengaliFormatters.formatNumber(tx.casesCount)} কেস ")
                    }
                    if (!tx.note.isNullOrBlank()) {
                        append(tx.note)
                    } else {
                        append(status.bnLabel)
                    }
                }
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = BengaliFormatters.formatTaka(tx.totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (type == TxType.EXPENSE || type == TxType.BROKEN_EGG) EggRed else EggRoyalBlue
                    )
                    if (tx.dueAmount > 0L) {
                        Text(
                            text = "বকেয়া ${BengaliFormatters.formatTaka(tx.dueAmount, withUnit = false)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EggRed
                        )
                    }
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EggRoyalBlue)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                }
            }
        }
    }
}

@Composable
private fun OverlappingHeaderLayout(
    overlap: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit
) {
    Layout(content = content) { measurables, constraints ->
        require(measurables.size == 2)
        val headerPlaceable = measurables[0].measure(constraints)
        val gridPlaceable = measurables[1].measure(constraints.copy(minHeight = 0))
        val overlapPx = overlap.roundToPx().coerceAtMost(headerPlaceable.height / 2)
        val totalHeight = (headerPlaceable.height - overlapPx + gridPlaceable.height).coerceAtLeast(0)
        layout(constraints.maxWidth, totalHeight) {
            headerPlaceable.placeRelative(0, 0)
            gridPlaceable.placeRelative(0, headerPlaceable.height - overlapPx)
        }
    }
}
