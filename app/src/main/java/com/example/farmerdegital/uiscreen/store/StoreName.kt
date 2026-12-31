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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.farmerdegital.R
import com.example.farmerdegital.data.models.FarmerShop
import kotlinx.coroutines.launch

// Color Palette matching Farmer Digital
private val FarmGreenPrimary = Color(0xFF1E7E48)
private val FarmGreenDark = Color(0xFF145A32)
private val FarmGreenLight = Color(0xFFE8F5EE)
private val FarmAmberText = Color(0xFFB45309)
private val FarmAmberLight = Color(0xFFFEF3C7)
private val TelegramBlue = Color(0xFF0288D1)
private val TelegramLightBg = Color(0xFFE0F2FE)
private val BackgroundSoft = Color(0xFFF4F6F8)
private val TextPrimary = Color(0xFF111827)
private val TextSecondary = Color(0xFF6B7280)
private val BorderLight = Color(0xFFE5E7EB)
private val ErrorRed = Color(0xFFDC2626)
private val ErrorLightBg = Color(0xFFFEF2F2)

private const val MAX_STORE_NAME_LENGTH = 30

@Composable
fun StoreName(
    viewModel: StoreViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onShopClick: (FarmerShop) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    StoreNameContent(
        shops = uiState.shops,
        isLoading = uiState.isLoading,
        isSubmitting = uiState.isSubmitting,
        submitError = uiState.submitError,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onRefresh = viewModel::loadStores,
        onShopClick = onShopClick,
        onCreateShop = viewModel::createStore,
        onUpdateShop = viewModel::updateStore,
        onDeleteShop = viewModel::deleteStore,
        onClearSubmitError = viewModel::clearSubmitError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoreNameContent(
    shops: List<FarmerShop>,
    isLoading: Boolean,
    isSubmitting: Boolean,
    submitError: String?,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit,
    onShopClick: (FarmerShop) -> Unit,
    onCreateShop: (farmName: String, storeName: String, address: String, linkContect: String, onDone: () -> Unit) -> Unit,
    onUpdateShop: (id: Int, farmName: String, storeName: String, address: String, linkContect: String, onDone: () -> Unit) -> Unit,
    onDeleteShop: (id: Int) -> Unit,
    onClearSubmitError: () -> Unit
) {
    var showCreateSheet by remember { mutableStateOf(false) }
    var editingShop by remember { mutableStateOf<FarmerShop?>(null) }
    var shopToDelete by remember { mutableStateOf<FarmerShop?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val editSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    fun dismissCreateSheet() {
        if (!isSubmitting) {
            scope.launch {
                sheetState.hide()
            }.invokeOnCompletion {
                if (!sheetState.isVisible) {
                    showCreateSheet = false
                }
            }
        }
    }

    fun openCreateSheet() {
        onClearSubmitError()
        showCreateSheet = true
    }

    fun openEditSheet(shop: FarmerShop) {
        onClearSubmitError()
        editingShop = shop
    }

    Scaffold(
        containerColor = BackgroundSoft,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = stringResource(R.string.store_my_shop),
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.store_manage_subtitle),
                                fontSize = 11.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
                        IconButton(
                            onClick = onRefresh,
                            enabled = !isLoading && !isSubmitting
                        ) {
                            if (isLoading && shops.isNotEmpty()) {
                                CircularProgressIndicator(
                                    color = FarmGreenPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh",
                                    tint = TextPrimary
                                )
                            }
                        }

                        if (shops.isNotEmpty()) {
                            Button(
                                onClick = { openCreateSheet() },
                                enabled = !isSubmitting,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FarmGreenPrimary,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .height(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.store_create),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White
                    )
                )
                HorizontalDivider(thickness = 1.dp, color = BorderLight)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isLoading && shops.isEmpty() -> {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp)
                        ) {
                            CircularProgressIndicator(color = FarmGreenPrimary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.store_loading),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )
                        }
                    }
                }

                shops.isEmpty() -> {
                    EmptyStoreState(
                        onCreateStoreClick = { openCreateSheet() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    ShopListContent(
                        shops = shops,
                        onShopClick = onShopClick,
                        onEditClick = { openEditSheet(it) },
                        onDeleteClick = { shopToDelete = it },
                        onAddAnotherClick = { openCreateSheet() }
                    )
                }
            }
        }
    }

    if (showCreateSheet) {
        ModalBottomSheet(
            onDismissRequest = { dismissCreateSheet() },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            FarmerShopFormSheet(
                isSubmitting = isSubmitting,
                apiError = submitError,
                onDismiss = { dismissCreateSheet() },
                onSubmit = { farmName, storeName, address, linkContect ->
                    onCreateShop(farmName, storeName, address, linkContect) {
                        scope.launch {
                            sheetState.hide()
                        }.invokeOnCompletion {
                            if (!sheetState.isVisible) {
                                showCreateSheet = false
                            }
                        }
                    }
                }
            )
        }
    }

    val targetEdit = editingShop
    if (targetEdit != null) {
        ModalBottomSheet(
            onDismissRequest = { if (!isSubmitting) editingShop = null },
            sheetState = editSheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            FarmerShopFormSheet(
                isSubmitting = isSubmitting,
                apiError = submitError,
                initialShop = targetEdit,
                onDismiss = { if (!isSubmitting) editingShop = null },
                onSubmit = { farmName, storeName, address, linkContect ->
                    onUpdateShop(targetEdit.id, farmName, storeName, address, linkContect) {
                        editingShop = null
                    }
                }
            )
        }
    }

    val targetDelete = shopToDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { shopToDelete = null },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ErrorLightBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.store_delete_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.store_delete_message,
                        targetDelete.storeName.ifBlank { targetDelete.farmName }
                    ),
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteShop(targetDelete.id)
                        shopToDelete = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRed,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = stringResource(R.string.store_delete_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { shopToDelete = null },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Text(
                        text = stringResource(R.string.post_cancel),
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        )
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
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(FarmGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                        tint = FarmGreenPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.store_empty_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.store_empty_desc),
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
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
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
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.store_create_first),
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
    onEditClick: (FarmerShop) -> Unit,
    onDeleteClick: (FarmerShop) -> Unit,
    onAddAnotherClick: () -> Unit
) {
    val connectedCount = shops.count { it.telegramConnected }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "summary_banner") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.store_list_title, shops.size),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.store_connected_count, connectedCount, shops.size),
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FarmGreenLight
                    ) {
                        Text(
                            text = stringResource(R.string.store_tap_hint),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FarmGreenDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        items(shops, key = { it.id }) { shop ->
            FarmerShopCard(
                shop = shop,
                onClick = { onShopClick(shop) },
                onEditClick = { onEditClick(shop) },
                onDeleteClick = { onDeleteClick(shop) }
            )
        }

        item(key = "add_another_button") {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onAddAnotherClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, FarmGreenPrimary),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = FarmGreenPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.store_create_new),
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
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(FarmGreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                        tint = FarmGreenPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shop.storeName.ifBlank { shop.farmName },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Agriculture,
                            contentDescription = null,
                            tint = FarmGreenDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = shop.farmName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = FarmGreenDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (!shop.linkContect.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = null,
                        tint = FarmGreenPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = shop.linkContect,
                        fontSize = 12.sp,
                        color = FarmGreenPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (shop.address.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = shop.address,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = BorderLight.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (shop.telegramConnected) TelegramLightBg else FarmAmberLight
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (shop.telegramConnected) Icons.Default.Send else Icons.Default.Schedule,
                            contentDescription = null,
                            tint = if (shop.telegramConnected) TelegramBlue else FarmAmberText,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (shop.telegramConnected) stringResource(R.string.store_telegram_connected) else stringResource(R.string.store_telegram_not_connected),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (shop.telegramConnected) TelegramBlue else FarmAmberText,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(FarmGreenLight)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Store",
                            tint = FarmGreenPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ErrorLightBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Store",
                            tint = ErrorRed,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FarmerShopFormSheet(
    isSubmitting: Boolean,
    apiError: String? = null,
    initialShop: FarmerShop? = null,
    onDismiss: () -> Unit,
    onSubmit: (farmName: String, storeName: String, address: String, linkContect: String) -> Unit
) {
    val isEdit = initialShop != null

    var storeName by remember(initialShop) { mutableStateOf(initialShop?.storeName.orEmpty()) }
    var farmName by remember(initialShop) { mutableStateOf(initialShop?.farmName.orEmpty()) }
    var address by remember(initialShop) { mutableStateOf(initialShop?.address.orEmpty()) }
    var linkContect by remember(initialShop) { mutableStateOf(initialShop?.linkContect.orEmpty()) }

    var storeNameError by remember(initialShop) { mutableStateOf<String?>(null) }
    var farmNameError by remember(initialShop) { mutableStateOf<String?>(null) }
    var addressError by remember(initialShop) { mutableStateOf<String?>(null) }

    val errorStoreName = stringResource(R.string.store_error_name)
    val errorFarmName = stringResource(R.string.store_error_farm)
    val errorAddress = stringResource(R.string.store_error_address)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = FarmGreenPrimary,
        unfocusedBorderColor = BorderLight,
        focusedLabelColor = FarmGreenPrimary,
        cursorColor = FarmGreenPrimary
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FarmGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = null,
                    tint = FarmGreenPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(30.dp))
            Column {
                Text(
                    text = if (isEdit) stringResource(R.string.store_edit_title) else stringResource(R.string.store_create_new),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = if (isEdit) {
                        stringResource(R.string.store_edit_subtitle)
                    } else {
                        stringResource(R.string.store_create_subtitle)
                    },
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        if (!apiError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ErrorLightBg,
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = apiError,
                    color = ErrorRed,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = storeName,
            onValueChange = { input ->
                if (input.length <= MAX_STORE_NAME_LENGTH) {
                    storeName = input
                    storeNameError = null
                }
            },
            enabled = !isSubmitting,
            label = { Text(stringResource(R.string.store_name_label)) },
            placeholder = { Text(stringResource(R.string.store_name_example)) },
            isError = storeNameError != null,
            supportingText = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = storeNameError ?: "",
                        color = if (storeNameError != null) ErrorRed else TextSecondary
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
            enabled = !isSubmitting,
            label = { Text(stringResource(R.string.store_farm_label)) },
            placeholder = { Text(stringResource(R.string.store_farm_example)) },
            isError = farmNameError != null,
            supportingText = {
                if (farmNameError != null) {
                    Text(farmNameError!!, color = ErrorRed)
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
            enabled = !isSubmitting,
            label = { Text(stringResource(R.string.store_address_label)) },
            placeholder = { Text(stringResource(R.string.store_address_example)) },
            isError = addressError != null,
            supportingText = {
                if (addressError != null) {
                    Text(addressError!!, color = ErrorRed)
                }
            },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = linkContect,
            onValueChange = {
                linkContect = it
            },
            enabled = !isSubmitting,
            label = { Text(stringResource(R.string.store_link_label)) },
            placeholder = { Text(stringResource(R.string.store_link_example)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(
                    text = stringResource(R.string.post_cancel),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
            }

            Button(
                onClick = {
                    val trimmedStore = storeName.trim()
                    val trimmedFarm = farmName.trim()
                    val trimmedAddress = address.trim()
                    val trimmedLink = linkContect.trim()

                    storeNameError = if (trimmedStore.isEmpty()) errorStoreName else null
                    farmNameError = if (trimmedFarm.isEmpty()) errorFarmName else null
                    addressError = if (trimmedAddress.isEmpty()) errorAddress else null

                    if (storeNameError == null && farmNameError == null && addressError == null) {
                        onSubmit(trimmedFarm, trimmedStore, trimmedAddress, trimmedLink)
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FarmGreenPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1.3f)
                    .height(48.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = if (isEdit) stringResource(R.string.store_save_changes) else stringResource(R.string.store_create),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

