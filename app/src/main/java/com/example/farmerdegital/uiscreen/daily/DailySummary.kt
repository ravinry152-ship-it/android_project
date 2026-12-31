package com.example.farmerdegital.uiscreen.daily

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

private val PrimaryGreen = Color(0xFF176B36)
private val DeepGreen = Color(0xFF0E4924)
private val LightGreen = Color(0xFFE5F3E8)
private val SoftRedBg = Color(0xFFFFEEEE)
private val BackgroundColor = Color(0xFFF5F7F4)
private val CardBorderColor = Color(0xFFE5EAE4)
private val ExpenseRed = Color(0xFFD94A4A)
private val TextDark = Color(0xFF26332A)
private val TextGray = Color(0xFF777777)

data class DailyTransactionUi(
    val date: LocalDate,
    val title: String,
    val description: String,
    val amountValue: Double,
    val isIncome: Boolean,
    val icon: ImageVector
) {
    val formattedAmount: String
        get() {
            val sign = if (isIncome) "+" else "-"
            return "$sign$${String.format(Locale.US, "%.2f", amountValue)}"
        }
}

private val sampleTransactions = listOf(
    DailyTransactionUi(
        date = LocalDate.of(2026, 12, 31),
        title = "លក់ស្រូវ",
        description = "លក់ស្រូវឱ្យអតិថិជន",
        amountValue = 100.0,
        isIncome = true,
        icon = Icons.Outlined.Inventory2
    ),
    DailyTransactionUi(
        date = LocalDate.of(2026, 12, 31),
        title = "ទិញជីកសិកម្ម",
        description = "ទិញជីសម្រាប់កសិដ្ឋាន",
        amountValue = 30.0,
        isIncome = false,
        icon = Icons.Outlined.ShoppingBasket
    ),
    DailyTransactionUi(
        date = LocalDate.of(2026, 12, 31),
        title = "លក់បន្លែ",
        description = "លក់បន្លែប្រចាំថ្ងៃ",
        amountValue = 50.0,
        isIncome = true,
        icon = Icons.Outlined.Inventory2
    ),
    DailyTransactionUi(
        date = LocalDate.of(2026, 12, 31),
        title = "ទិញប្រេងម៉ាស៊ីន",
        description = "ចំណាយលើប្រេងម៉ាស៊ីន",
        amountValue = 50.0,
        isIncome = false,
        icon = Icons.Outlined.ShoppingBasket
    ),
    DailyTransactionUi(
        date = LocalDate.of(2026, 12, 30),
        title = "លក់ពោត",
        description = "លក់ពោតប្រមូលផល",
        amountValue = 120.0,
        isIncome = true,
        icon = Icons.Outlined.Inventory2
    ),
    DailyTransactionUi(
        date = LocalDate.of(2026, 12, 30),
        title = "ថ្នាំការពារដំណាំ",
        description = "ទិញថ្នាំបាញ់សត្វល្អិត",
        amountValue = 25.0,
        isIncome = false,
        icon = Icons.Outlined.ShoppingBasket
    )
)

private fun formatKhmerDate(date: LocalDate): String {
    val khmerMonths = listOf(
        "មករា", "កុម្ភៈ", "មីនា", "មេសា", "ឧសភា", "មិថុនា",
        "កក្កដា", "សីហា", "កញ្ញា", "តុលា", "វិច្ឆិកា", "ធ្នូ"
    )
    val monthName = khmerMonths.getOrElse(date.monthValue - 1) { date.monthValue.toString() }
    return "ថ្ងៃទី ${date.dayOfMonth} ខែ$monthName ឆ្នាំ ${date.year}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailySummary(
    onNavigateBack: () -> Unit = {},
    onAddTransactionClick: () -> Unit = {

    },
    initialDate: LocalDate = LocalDate.of(2026, 12, 31),
    allTransactions: List<DailyTransactionUi> = sampleTransactions
) {
    var selectedDate by remember { mutableStateOf(initialDate) }
    var showDatePicker by remember { mutableStateOf(false) }

    val dayTransactions = remember(allTransactions, selectedDate) {
        allTransactions.filter { it.date == selectedDate }
    }

    val incomeTotal = remember(dayTransactions) {
        dayTransactions.filter { it.isIncome }.sumOf { it.amountValue }
    }
    val expenseTotal = remember(dayTransactions) {
        dayTransactions.filter { !it.isIncome }.sumOf { it.amountValue }
    }
    val netValue = incomeTotal - expenseTotal

    val totalIncomeText = "$${String.format(Locale.US, "%.2f", incomeTotal)}"
    val totalExpenseText = "$${String.format(Locale.US, "%.2f", expenseTotal)}"
    val netProfitText = if (netValue < 0) {
        "-$${String.format(Locale.US, "%.2f", kotlin.math.abs(netValue))}"
    } else {
        "$${String.format(Locale.US, "%.2f", netValue)}"
    }
    val profitStatusText = when {
        netValue > 0 -> "ចំណេញ"
        netValue < 0 -> "ខាត"
        else -> "ស្មើគ្នា"
    }

    if (showDatePicker) {
        val initialMillis = selectedDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("យល់ព្រម", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("បោះបង់", color = TextGray)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = PrimaryGreen,
                    selectedDayContentColor = Color.White,
                    todayDateBorderColor = PrimaryGreen
                )
            )
        }
    }

    Scaffold(
        containerColor = BackgroundColor,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddTransactionClick,
                containerColor = PrimaryGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Data"
                    )
                },
                text = {
                    Text(
                        text = "កត់ត្រាចំណូលចំណាយ",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            )
        },
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onNavigateBack),
                            shape = CircleShape,
                            color = BackgroundColor
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Back",
                                    tint = TextDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "ហិរញ្ញវត្ថុ",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Text(
                                text = "សង្ខេបចំណូល និងចំណាយ",
                                fontSize = 12.sp,
                                color = TextGray
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { showDatePicker = true },
                        shape = CircleShape,
                        color = LightGreen
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = "Filter by Date",
                                tint = PrimaryGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DateCard(
                date = formatKhmerDate(selectedDate),
                onClick = { showDatePicker = true }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "ចំណូលសរុប",
                    amount = totalIncomeText,
                    icon = Icons.Outlined.TrendingUp,
                    iconColor = PrimaryGreen,
                    backgroundColor = LightGreen
                )

                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "ចំណាយសរុប",
                    amount = totalExpenseText,
                    icon = Icons.Outlined.TrendingDown,
                    iconColor = ExpenseRed,
                    backgroundColor = SoftRedBg
                )
            }

            ProfitCard(
                amount = netProfitText,
                status = profitStatusText,
                isNegative = netValue < 0
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ប្រតិបត្តិការតាមថ្ងៃ",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    border = BorderStroke(1.dp, CardBorderColor)
                ) {
                    Text(
                        text = "${dayTransactions.size} ប្រតិបត្តិការ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextGray,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (dayTransactions.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorderColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "មិនមានប្រតិបត្តិការសម្រាប់ថ្ងៃនេះទេ",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ចុចលើកាលបរិច្ឆេទដើម្បីជ្រើសរើសថ្ងៃផ្សេង",
                            fontSize = 12.sp,
                            color = TextGray
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dayTransactions.forEach { item ->
                        TransactionItem(
                            title = item.title,
                            description = item.description,
                            amount = item.formattedAmount,
                            isIncome = item.isIncome,
                            icon = item.icon
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(76.dp))
        }
    }
}

@Composable
fun DateCard(
    date: String,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LightGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "កាលបរិច្ឆេទ (ចុចដើម្បី Filter)",
                        fontSize = 12.sp,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = date,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = LightGreen
            ) {
                Text(
                    text = "ប្តូរថ្ងៃ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
fun SummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: String,
    icon: ImageVector,
    iconColor: Color,
    backgroundColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(backgroundColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = amount,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProfitCard(
    amount: String,
    status: String,
    isNegative: Boolean = false
) {
    val gradientColors = if (isNegative) {
        listOf(Color(0xFF9E2A2B), ExpenseRed)
    } else {
        listOf(DeepGreen, PrimaryGreen)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(colors = gradientColors)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ប្រាក់ចំណេញសរុប",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = status,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = amount,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Wallet,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionItem(
    title: String,
    description: String,
    amount: String,
    isIncome: Boolean,
    icon: ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isIncome) LightGreen else SoftRedBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isIncome) PrimaryGreen else ExpenseRed,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = amount,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (isIncome) PrimaryGreen else ExpenseRed
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DailySummaryPreview() {
    MaterialTheme {
        DailySummary()
    }
}