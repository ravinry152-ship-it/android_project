package com.example.farmerdegital.uiscreen.store

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Color Palette matching Farmer Digital
private val FarmGreenPrimary = Color(0xFF1E7E48)
private val FarmGreenLight = Color(0xFFE8F5EE)
private val FarmAmberAccent = Color(0xFFF59E0B)
private val TelegramBlue = Color(0xFF0288D1)
private val TelegramLightBg = Color(0xFFE1F5FE)
private val BackgroundSoft = Color(0xFFF6F7F9)
private val TextPrimary = Color(0xFF1A1D1A)
private val TextSecondary = Color(0xFF64748B)
private val BorderLight = Color(0xFFE2E8F0)

private const val MAX_STORE_NAME_LENGTH = 30

/**
 * Matches Django `Farmer` model fields:
 * - id, farm_name, store_name (max 30), address, created_at
 * - telegram_connect_token, telegram_chat_id, telegram_connected
 */
data class FarmerShop(
    val id: Int,
    val farmName: String,
    val storeName: String,
    val address: String,
    val createdAt: String = "",
    val telegramConnectToken: String = "",
    val telegramChatId: String? = null,
    val telegramConnected: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreName(
    initialShops: List<FarmerShop> = emptyList(),
    onNavigateBack: () -> Unit = {},
    onShopClick: (FarmerShop) -> Unit = {},
    onShopCreated: (FarmerShop) -> Unit = {}
) {
    val shops = remember {
        mutableStateListOf<FarmerShop>().apply { addAll(initialShops) }
    }

    var showCreateSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        containerColor = BackgroundSoft,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ហាងរបស់ខ្ញុំ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    if (shops.isNotEmpty()) {
                        Button(
                            onClick = { showCreateSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FarmGreenPrimary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .height(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "បង្កើតហាង",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (shops.isEmpty()) {
                EmptyStoreState(
                    onCreateStoreClick = { showCreateSheet = true },
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                ShopListContent(
                    shops = shops,
                    onShopClick = onShopClick,
                    onAddAnotherClick = { showCreateSheet = true }
                )
            }
        }
    }

    if (showCreateSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCreateSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            CreateFarmerShopSheet(
                onDismiss = { showCreateSheet = false },
                onCreate = { farmName, storeName, address ->
                    val newShop = FarmerShop(
                        id = (shops.maxOfOrNull { it.id } ?: 0) + 1,
                        farmName = farmName.trim(),
                        storeName = storeName.trim().take(MAX_STORE_NAME_LENGTH),
                        address = address.trim(),
                        telegramConnected = false
                    )
                    shops.add(0, newShop)
                    onShopCreated(newShop)
                    showCreateSheet = false
                }
            )
        }
    }
}

@Composable
private fun EmptyStoreState(
    onCreateStoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(FarmGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = null,
                    tint = FarmGreenPrimary,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "អ្នកមិនទាន់មានហាងនៅឡើយទេ",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "បង្កើតឈ្មោះហាង កសិដ្ឋាន និងអាសយដ្ឋាន ដើម្បីចាប់ផ្តើមលក់កសិផល និងទទួលការជូនដំណឹងលើ Telegram។",
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onCreateStoreClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FarmGreenPrimary,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "បង្កើតហាង",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ShopListContent(
    shops: List<FarmerShop>,
    onShopClick: (FarmerShop) -> Unit,
    onAddAnotherClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "បញ្ជីហាង (${shops.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "ចុចលើហាងដើម្បីមើលលម្អិត",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        items(shops, key = { it.id }) { shop ->
            FarmerShopCard(
                shop = shop,
                onClick = { onShopClick(shop) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onAddAnotherClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, FarmGreenPrimary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = FarmGreenPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "បង្កើតហាង",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FarmerShopCard(
    shop: FarmerShop,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(FarmGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = null,
                    tint = FarmGreenPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = shop.storeName.ifBlank { shop.farmName },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (shop.telegramConnected) TelegramLightBg else Color(0xFFFFF8E1)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (shop.telegramConnected) Icons.Default.Send else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (shop.telegramConnected) TelegramBlue else FarmAmberAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (shop.telegramConnected) "Telegram ភ្ជាប់រួច" else "មិនទាន់ភ្ជាប់ Bot",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (shop.telegramConnected) TelegramBlue else FarmAmberAccent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Agriculture,
                        contentDescription = null,
                        tint = FarmGreenPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = shop.farmName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = FarmGreenPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (shop.address.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = shop.address,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateFarmerShopSheet(
    onDismiss: () -> Unit,
    onCreate: (farmName: String, storeName: String, address: String) -> Unit
) {
    var storeName by remember { mutableStateOf("") }
    var farmName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    var storeNameError by remember { mutableStateOf<String?>(null) }
    var farmNameError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = FarmGreenPrimary,
        unfocusedBorderColor = BorderLight,
        focusedLabelColor = FarmGreenPrimary,
        cursorColor = FarmGreenPrimary
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(
            text = "បង្កើតហាងថ្មី",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "បំពេញឈ្មោះហាង កសិដ្ឋាន និងអាសយដ្ឋានរបស់អ្នក",
            fontSize = 12.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = storeName,
            onValueChange = { input ->
                if (input.length <= MAX_STORE_NAME_LENGTH) {
                    storeName = input
                    storeNameError = null
                }
            },
            label = { Text("ឈ្មោះហាង (store_name) *") },
            placeholder = { Text("ឧ. ហាងស្រូវសុខា (អតិបរមា ៣០ តួ)") },
            isError = storeNameError != null,
            supportingText = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = storeNameError ?: "",
                        color = if (storeNameError != null) Color(0xFFD32F2F) else TextSecondary
                    )
                    Text(
                        text = "${storeName.length}/$MAX_STORE_NAME_LENGTH",
                        color = TextSecondary
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = farmName,
            onValueChange = {
                farmName = it
                farmNameError = null
            },
            label = { Text("ឈ្មោះកសិដ្ឋាន (farm_name) *") },
            placeholder = { Text("ឧ. កសិដ្ឋានសុខា បាត់ដំបង") },
            isError = farmNameError != null,
            supportingText = {
                if (farmNameError != null) {
                    Text(farmNameError!!, color = Color(0xFFD32F2F))
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = address,
            onValueChange = {
                address = it
                addressError = null
            },
            label = { Text("អាសយដ្ឋាន (address) *") },
            placeholder = { Text("ឧ. ភូមិ... ឃុំ... ស្រុក... ខេត្តបាត់ដំបង") },
            isError = addressError != null,
            supportingText = {
                if (addressError != null) {
                    Text(addressError!!, color = Color(0xFFD32F2F))
                }
            },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Text("បោះបង់", color = TextSecondary, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = {
                    val trimmedStore = storeName.trim()
                    val trimmedFarm = farmName.trim()
                    val trimmedAddress = address.trim()

                    storeNameError = if (trimmedStore.isEmpty()) "សូមបញ្ចូលឈ្មោះហាង" else null
                    farmNameError = if (trimmedFarm.isEmpty()) "សូមបញ្ចូលឈ្មោះកសិដ្ឋាន" else null
                    addressError = if (trimmedAddress.isEmpty()) "សូមបញ្ចូលអាសយដ្ឋាន" else null

                    if (storeNameError == null && farmNameError == null && addressError == null) {
                        onCreate(trimmedFarm, trimmedStore, trimmedAddress)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FarmGreenPrimary,
                    contentColor = Color.White
                )
            ) {
                Text("បង្កើតហាង", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, name = "Empty State - No Shop")
@Composable
fun StoreNameEmptyPreview() {
    StoreName(initialShops = emptyList())
}

@Preview(showBackground = true, name = "Has Shops - Django Farmer Fields")
@Composable
fun StoreNameWithShopsPreview() {
    StoreName(
        initialShops = listOf(
            FarmerShop(
                id = 1,
                farmName = "កសិដ្ឋានស្រូវសុខា",
                storeName = "ហាងស្រូវសុខា",
                address = "ស្រុកមោងឫស្សី ខេត្តបាត់ដំបង",
                telegramConnected = true,
                telegramChatId = "123456789"
            ),
            FarmerShop(
                id = 2,
                farmName = "កសិដ្ឋានបន្លែធម្មជាតិ",
                storeName = "ហាងបន្លែធម្មជាតិ",
                address = "ក្រុងសៀមរាប ខេត្តសៀមរាប",
                telegramConnected = false
            )
        )
    )
}