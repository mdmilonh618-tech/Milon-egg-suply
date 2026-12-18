package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AttendanceStatus
import com.example.model.BengaliFormatters
import com.example.model.PersonalDirection
import com.example.model.PersonalLedgerRecord
import com.example.model.SrCompanionCalculator
import com.example.model.WorkerAttendanceRecord
import com.example.model.WorkerProfile
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.theme.EggAmber
import com.example.ui.theme.EggAmberSoft
import com.example.ui.theme.EggEmerald
import com.example.ui.theme.EggEmeraldSoft
import com.example.ui.theme.EggPurple
import com.example.ui.theme.EggRed
import com.example.ui.theme.EggRedSoft
import com.example.ui.theme.EggRoyalBlue
import com.example.ui.theme.EggRoyalBlueDark
import com.example.ui.theme.EggRoyalBlueSoft
import com.example.util.CashMemoAndReportExporter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun PersonalLedgerScreen(
    entries: List<PersonalLedgerRecord>,
    onBack: () -> Unit,
    onAddEntry: (PersonalDirection, String, String, Long, String, String) -> Unit,
    onSettlePartial: (Long, Long) -> Unit,
    onToggleSettled: (Long) -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var filter by remember { mutableStateOf("ALL") }
    var showAddDialog by remember { mutableStateOf(false) }
    var partialTarget by remember { mutableStateOf<PersonalLedgerRecord?>(null) }
    var deletingEntry by remember { mutableStateOf<PersonalLedgerRecord?>(null) }

    val totalToReceive = entries.filter { it.direction == PersonalDirection.GAVE && !it.isSettled }.sumOf { it.remainingAmount }
    val totalToPay = entries.filter { it.direction == PersonalDirection.WILL_GET && !it.isSettled }.sumOf { it.remainingAmount }

    val filtered = remember(entries, filter) {
        when (filter) {
            "GAVE" -> entries.filter { it.direction == PersonalDirection.GAVE }
            "WILL_GET" -> entries.filter { it.direction == PersonalDirection.WILL_GET }
            "NOTE" -> entries.filter { it.direction == PersonalDirection.NOTE }
            "UNSETTLED" -> entries.filter { !it.isSettled }
            else -> entries
        }
    }

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(Brush.verticalGradient(listOf(EggPurple, Color(0xFF5B21B6))))
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান", tint = Color.White)
                            }
                            Column {
                                Text("ব্যক্তিগত হিসাবের খাতা", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    "পাবো: ${BengaliFormatters.formatTaka(totalToReceive)} • দেবো: ${BengaliFormatters.formatTaka(totalToPay)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = EggPurple),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("add_personal_entry_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("যোগ")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(selected = filter == "ALL", onClick = { filter = "ALL" }, label = { Text("সব") })
                    FilterChip(selected = filter == "UNSETTLED", onClick = { filter = "UNSETTLED" }, label = { Text("বাকি আছে") })
                    FilterChip(selected = filter == "GAVE", onClick = { filter = "GAVE" }, label = { Text("দিয়েছি (পাবো)") })
                    FilterChip(selected = filter == "WILL_GET", onClick = { filter = "WILL_GET" }, label = { Text("নিয়েছি (দেবো)") })
                    FilterChip(selected = filter == "NOTE", onClick = { filter = "NOTE" }, label = { Text("নোট") })
                }
            }

            items(filtered, key = { it.id }) { item ->
                val accent = when (item.direction) {
                    PersonalDirection.GAVE -> EggEmerald
                    PersonalDirection.WILL_GET -> EggRed
                    PersonalDirection.NOTE -> EggRoyalBlue
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.personName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${item.direction.bnLabel} • ${item.dateKey}${if (item.note.isNotBlank()) " • ${item.note}" else ""}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                if (item.direction != PersonalDirection.NOTE) {
                                    Text(
                                        text = BengaliFormatters.formatTaka(item.remainingAmount),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isSettled) EggEmerald else accent
                                    )
                                    Text(
                                        text = if (item.isSettled) "পরিশোধিত" else "মোট ${BengaliFormatters.formatTaka(item.amount, false)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (item.direction != PersonalDirection.NOTE && !item.isSettled) {
                                OutlinedButton(onClick = { partialTarget = item }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("জমা নিন")
                                }
                            }
                            if (item.direction != PersonalDirection.NOTE) {
                                OutlinedButton(onClick = { onToggleSettled(item.id) }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (item.isSettled) "পুনরায় চালু" else "পরিশোধিত")
                                }
                            }
                            if (item.phone.isNotBlank()) {
                                IconButton(onClick = { CashMemoAndReportExporter.dialPhone(context, item.phone) }) {
                                    Icon(Icons.Rounded.Phone, contentDescription = "কল করুন", tint = EggRoyalBlue)
                                }
                            }
                            IconButton(onClick = { deletingEntry = item }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddPersonalEntryDialog(
            onConfirm = { dir, name, phone, amt, note, dateKey ->
                onAddEntry(dir, name, phone, amt, note, dateKey)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    partialTarget?.let { entry ->
        var amtInput by remember { mutableStateOf(entry.remainingAmount.toString()) }
        AlertDialog(
            onDismissRequest = { partialTarget = null },
            title = { Text("${entry.personName} — আংশিক জমা") },
            text = {
                OutlinedTextField(
                    value = amtInput,
                    onValueChange = { amtInput = it.filter(Char::isDigit) },
                    label = { Text("জমা টাকা (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val v = amtInput.toLongOrNull() ?: 0L
                    if (v > 0L) onSettlePartial(entry.id, v)
                    partialTarget = null
                }) { Text("জমা সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { partialTarget = null }) { Text("বাতিল") } }
        )
    }

    deletingEntry?.let { entry ->
        ConfirmDeleteDialog(
            title = "ব্যক্তিগত হিসাব মুছে ফেলবেন?",
            message = "${entry.personName}-এর ${BengaliFormatters.formatTaka(entry.amount)} টাকার হিসাব স্থায়ীভাবে মুছে যাবে।",
            onConfirm = { onDeleteEntry(entry.id) },
            onDismiss = { deletingEntry = null }
        )
    }
}

@Composable
fun WorkerSalaryScreen(
    businessName: String,
    workers: List<WorkerProfile>,
    attendance: List<WorkerAttendanceRecord>,
    onBack: () -> Unit,
    onSaveWorker: (WorkerProfile) -> Unit,
    onDeleteWorker: (Long) -> Unit,
    onMarkAttendance: (Long, String, AttendanceStatus, String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var monthOffset by remember { mutableIntStateOf(0) }
    val cal = remember(monthOffset) {
        Calendar.getInstance().apply { add(Calendar.MONTH, monthOffset) }
    }
    val monthKey = remember(monthOffset) { SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time) }
    val monthTitle = remember(monthOffset) { SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time) }
    val daysInMonth = remember(monthOffset) { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }

    var selectedWorkerId by remember(workers) { mutableStateOf(workers.firstOrNull()?.id) }
    val selectedWorker = workers.firstOrNull { it.id == selectedWorkerId } ?: workers.firstOrNull()

    var editingWorker by remember { mutableStateOf<WorkerProfile?>(null) }
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var dayToMark by remember { mutableStateOf<Int?>(null) }
    var deletingWorker by remember { mutableStateOf<WorkerProfile?>(null) }

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(Brush.verticalGradient(listOf(EggRoyalBlue, EggRoyalBlueDark)))
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(onClick = onBack) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান", tint = Color.White)
                                }
                                Column {
                                    Text("কর্মী বেতন ও হাজিরা", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("${BengaliFormatters.formatNumber(workers.size.toLong())} জন কর্মী", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.88f))
                                }
                            }
                            Button(
                                onClick = { showAddWorkerDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = EggRoyalBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("add_worker_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("কর্মী যোগ")
                            }
                        }

                        Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.16f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(onClick = { monthOffset-- }) {
                                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "পূর্বের মাস", tint = Color.White)
                                }
                                Text(monthTitle, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { monthOffset++ }) {
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = "পরের মাস", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            if (workers.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = EggRoyalBlue, modifier = Modifier.size(36.dp))
                            Text("কোনো কর্মী যোগ করা হয়নি", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Button(onClick = { showAddWorkerDialog = true }) { Text("প্রথম কর্মী যোগ করুন") }
                        }
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        workers.forEach { w ->
                            FilterChip(
                                selected = selectedWorker?.id == w.id,
                                onClick = { selectedWorkerId = w.id },
                                label = { Text(w.name) }
                            )
                        }
                    }
                }

                selectedWorker?.let { worker ->
                    val monthAtt = attendance.filter { it.workerId == worker.id && it.monthKey == monthKey }
                    val summary = SrCompanionCalculator.calculateWorkerSalarySummary(worker, monthAtt, daysInMonth)

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${worker.name} • ${worker.designation}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("মাসিক বেতন: ${BengaliFormatters.formatTaka(worker.monthlySalary)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row {
                                        if (worker.phone.isNotBlank()) {
                                            IconButton(onClick = { CashMemoAndReportExporter.dialPhone(context, worker.phone) }) {
                                                Icon(Icons.Rounded.Phone, contentDescription = "কল", tint = EggRoyalBlue)
                                            }
                                        }
                                        IconButton(onClick = { editingWorker = worker }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = EggRoyalBlue)
                                        }
                                        IconButton(onClick = { deletingWorker = worker }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EggRed)
                                        }
                                    }
                                }
                                HorizontalDivider()
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("উপ: ${summary.presentDays} • হাফ: ${summary.halfDays} • ছুটি: ${summary.leaveDays} • অনু: ${summary.absentDays}")
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("অর্জিত মূল বেতন")
                                    Text(BengaliFormatters.formatTaka(summary.earnedBaseSalary), fontWeight = FontWeight.Bold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("ভাতা (+) / অগ্রিম ও কর্তন (-)")
                                    Text("+${BengaliFormatters.formatTaka(worker.allowance, false)} / -${BengaliFormatters.formatTaka(worker.advanceTaken + worker.deduction, false)}")
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("নিট প্রদেয় বেতন", fontWeight = FontWeight.Bold, color = EggEmerald)
                                    Text(BengaliFormatters.formatTaka(summary.netPayableSalary), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EggEmerald)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val slip = CashMemoAndReportExporter.formatSalarySlipShareText(businessName, monthKey, summary)
                                            CashMemoAndReportExporter.printLinesPdf(context, "Salary_${worker.name}_$monthKey", "$businessName — বেতন স্লিপ", "${worker.name} ($monthKey)", slip.lines())
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("PDF স্লিপ")
                                    }
                                    Button(
                                        onClick = {
                                            val slip = CashMemoAndReportExporter.formatSalarySlipShareText(businessName, monthKey, summary)
                                            CashMemoAndReportExporter.shareText(context, "${worker.name} বেতন স্লিপ", slip)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("শেয়ার")
                                    }
                                }
                            }
                        }
                    }

                    // Interactive Attendance Calendar Grid
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("হাজিরা ক্যালেন্ডার (তারিখে ট্যাপ করুন)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                val attByDate = monthAtt.associateBy { it.dateKey }
                                val rows = (1..daysInMonth).chunked(7)
                                rows.forEach { week ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        week.forEach { day ->
                                            val dayStr = day.toString().padStart(2, '0')
                                            val dk = "$monthKey-$dayStr"
                                            val record = attByDate[dk]
                                            val bg = when (record?.status) {
                                                AttendanceStatus.PRESENT -> EggEmeraldSoft
                                                AttendanceStatus.HALF -> EggAmberSoft
                                                AttendanceStatus.LEAVE -> EggRoyalBlueSoft
                                                AttendanceStatus.ABSENT -> EggRedSoft
                                                null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                            }
                                            val fg = when (record?.status) {
                                                AttendanceStatus.PRESENT -> EggEmerald
                                                AttendanceStatus.HALF -> EggAmber
                                                AttendanceStatus.LEAVE -> EggRoyalBlue
                                                AttendanceStatus.ABSENT -> EggRed
                                                null -> MaterialTheme.colorScheme.onSurface
                                            }
                                            Surface(
                                                onClick = { dayToMark = day },
                                                shape = RoundedCornerShape(10.dp),
                                                color = bg,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxSize(),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(BengaliFormatters.formatNumber(day.toLong()), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = fg)
                                                    if (record != null) {
                                                        Text(record.status.shortLabel, style = MaterialTheme.typography.labelSmall, color = fg)
                                                    }
                                                }
                                            }
                                        }
                                        repeat(7 - week.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddWorkerDialog || editingWorker != null) {
        WorkerDialog(
            initial = editingWorker,
            onSave = {
                onSaveWorker(it)
                showAddWorkerDialog = false
                editingWorker = null
            },
            onDismiss = {
                showAddWorkerDialog = false
                editingWorker = null
            }
        )
    }

    if (dayToMark != null && selectedWorker != null) {
        val day = dayToMark!!
        val dk = "$monthKey-${day.toString().padStart(2, '0')}"
        AlertDialog(
            onDismissRequest = { dayToMark = null },
            title = { Text("${selectedWorker.name} • $dk হাজিরা") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AttendanceStatus.entries.forEach { st ->
                        Button(
                            onClick = {
                                onMarkAttendance(selectedWorker.id, dk, st, "")
                                dayToMark = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(st.bnLabel)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { dayToMark = null }) { Text("বন্ধ করুন") } }
        )
    }

    deletingWorker?.let { w ->
        ConfirmDeleteDialog(
            title = "কর্মী মুছে ফেলবেন?",
            message = "\"${w.name}\" এবং এর হাজিরা/বেতন তথ্য স্থায়ীভাবে মুছে যাবে।",
            onConfirm = { onDeleteWorker(w.id) },
            onDismiss = { deletingWorker = null }
        )
    }
}

@Composable
private fun AddPersonalEntryDialog(
    onConfirm: (PersonalDirection, String, String, Long, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var dir by remember { mutableStateOf(PersonalDirection.GAVE) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var dateKey by remember { mutableStateOf(BengaliFormatters.todayDateKey()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ব্যক্তিগত হিসাব যোগ করুন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PersonalDirection.entries.forEach { d ->
                        FilterChip(selected = dir == d, onClick = { dir = d }, label = { Text(d.bnLabel) })
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("ব্যক্তির নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("মোবাইল (ঐচ্ছিক)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                if (dir != PersonalDirection.NOTE) {
                    OutlinedTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = { Text("টাকা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(value = dateKey, onValueChange = { dateKey = it }, label = { Text("তারিখ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("নোট") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amount.toLongOrNull() ?: 0L
                if (name.isNotBlank() && (dir == PersonalDirection.NOTE || amt > 0L)) {
                    onConfirm(dir, name, phone, amt, note, dateKey)
                }
            }) { Text("সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
private fun WorkerDialog(
    initial: WorkerProfile?,
    onSave: (WorkerProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var designation by remember { mutableStateOf(initial?.designation ?: "ডেলিভারি সহকারী") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var salary by remember { mutableStateOf((initial?.monthlySalary ?: 12000L).toString()) }
    var allowance by remember { mutableStateOf((initial?.allowance ?: 0L).toString()) }
    var advance by remember { mutableStateOf((initial?.advanceTaken ?: 0L).toString()) }
    var deduction by remember { mutableStateOf((initial?.deduction ?: 0L).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "নতুন কর্মী যোগ করুন" else "কর্মীর তথ্য এডিট") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("নাম") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = designation, onValueChange = { designation = it }, label = { Text("পদবী") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("মোবাইল") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = salary, onValueChange = { salary = it.filter(Char::isDigit) }, label = { Text("মাসিক বেতন") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = allowance, onValueChange = { allowance = it.filter(Char::isDigit) }, label = { Text("ভাতা (+)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = advance, onValueChange = { advance = it.filter(Char::isDigit) }, label = { Text("অগ্রিম (-)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = deduction, onValueChange = { deduction = it.filter(Char::isDigit) }, label = { Text("কর্তন (-)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        WorkerProfile(
                            id = initial?.id ?: 0L,
                            name = name,
                            designation = designation,
                            phone = phone,
                            monthlySalary = salary.toLongOrNull() ?: 0L,
                            allowance = allowance.toLongOrNull() ?: 0L,
                            advanceTaken = advance.toLongOrNull() ?: 0L,
                            deduction = deduction.toLongOrNull() ?: 0L
                        )
                    )
                }
            }) { Text("সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}
