package com.example.farmerdegital.uiscreen.productlist

import android.widget.Toast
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.farmerdegital.R
import com.example.farmerdegital.data.models.Product
import com.example.farmerdegital.uiscreen.product.ProductViewModel

private val FarmGreenPrimary = Color(0xFF1E7E48)
private val FarmGreenLight = Color(0xFFE8F5EE)
private val FarmCoralCta = Color(0xFFE5484D)
private val BackgroundSoft = Color(0xFFF6F7F9)
private val TextPrimary = Color(0xFF1A1D1A)
private val TextSecondary = Color(0xFF64748B)
private val BorderLight = Color(0xFFE2E8F0)

data class OwnerProduct(
    val id: Int,
    val productName: String,
    val productPrice: String,
    val quantity: String,
    val unit: String = "kg",
    val category: String = "កសិផល",
    val categoryId: Int = 1,
    val farmerId: Int = 1,
    val description: String = "",
    val location: String = "",
    val phoneNumber: String = "",
    val productImage: String? = null,
    val isAvailable: Boolean = true
)

private val productCategories = listOf(
    "ស្រូវ អង្ករ",
    "បន្លែផ្លែឈើ",
    "គ្រាប់ពូជ",
    "ជី និងថ្នាំកសិកម្ម",
    "កសិផលផ្សេងៗ"
)

private fun categoryName(id: Int): String =
    productCategories.getOrNull(id - 1) ?: "ប្រភេទ #$id"

private val productCategoriesEnglish = listOf(
    "Rice & Paddy",
    "Vegetables & Fruits",
    "Seeds",
    "Fertilizer & Pesticides",
    "Other Farm Products"
)

@Composable
private fun localizedCategoryName(id: Int): String = when (id) {
    1 -> stringResource(id = R.string.category_rice)
    2 -> stringResource(id = R.string.category_vegetables)
    3 -> stringResource(id = R.string.category_seeds)
    4 -> stringResource(id = R.string.category_fertilizer)
    5 -> stringResource(id = R.string.category_other)
    else -> stringResource(id = R.string.category_number, id)
}

private fun categoryIdFromName(name: String, fallback: Int): Int {
    val trimmed = name.trim()
    val khmerIndex = productCategories.indexOfFirst { it == trimmed }
    val index = if (khmerIndex >= 0) khmerIndex else productCategoriesEnglish.indexOfFirst { it == trimmed }
    return when {
        index >= 0 -> index + 1
        trimmed.toIntOrNull() != null -> trimmed.toInt()
        else -> fallback
    }
}

private fun Product.toOwnerProduct(baseUrl: String = "http://10.0.2.2:8000"): OwnerProduct {
    val resolvedImage = productImage?.let { path ->
        if (path.startsWith("http://") || path.startsWith("https://")) {
            path
        } else {
            "${baseUrl.trimEnd('/')}/${path.trimStart('/')}"
        }
    }
    return OwnerProduct(
        id = id,
        productName = productName,
        productPrice = productPrice,
        quantity = quantity.toString(),
        unit = "kg",
        category = categoryName(category),
        categoryId = category,
        farmerId = farmerId,
        description = productDescription,
        location = location,
        phoneNumber = phoneNumber,
        productImage = resolvedImage,
        isAvailable = quantity > 0
    )
}

/**
 * កសាង payload ពេញលេញគ្រប់ Fields របស់ Product ដើម្បីផ្ញើទៅ PUT /api/product/{id}/
 * ប្រើ fallback ពី original Product ប្រសិនបើ field ណាមួយទទេ។
 */
private fun OwnerProduct.toFullUpdatePayload(original: Product?): Product {
    val cleanPrice = productPrice.replace(",", "").trim()
    val cleanQty = quantity.replace(",", "").trim().toIntOrNull()
        ?: original?.quantity
        ?: 0
    val resolvedDescription = description.trim().ifEmpty {
        original?.productDescription?.takeIf { it.isNotBlank() } ?: "គុណភាពល្អ"
    }
    val resolvedLocation = location.trim().ifEmpty {
        original?.location.orEmpty()
    }
    val resolvedPhone = phoneNumber.trim().ifEmpty {
        original?.phoneNumber.orEmpty()
    }
    val resolvedFarmerId = original?.farmerId ?: farmerId
    val resolvedCategoryId = categoryIdFromName(category, original?.category ?: categoryId)

    // សម្រាប់ JSON PUT ទៅ Django ImageField: បើជា URL string ពី server ដាក់ null ដើម្បីកុំឱ្យ DRF reject ដោយសារមិនមែន file
    val payloadImage: String? = original?.productImage?.takeUnless {
        it.startsWith("http://") || it.startsWith("https://") || it.startsWith("/media/")
    }

    return Product(
        id = original?.id ?: id,
        productName = productName.trim().ifEmpty { original?.productName.orEmpty() },
        productPrice = cleanPrice.ifEmpty { original?.productPrice ?: "0" },
        productDescription = resolvedDescription,
        quantity = cleanQty,
        productImage = payloadImage,
        farmerId = resolvedFarmerId,
        category = resolvedCategoryId,
        location = resolvedLocation,
        phoneNumber = resolvedPhone
    )
}

@Composable
fun ManageProductsScreen(
    viewModel: ProductViewModel = viewModel(),
    storeName: String? = null,
    filterByFarmerId: Int? = null,
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMyProducts()
    }

    val rawProductsById = remember(uiState.products) {
        uiState.products.associateBy { it.id }
    }

    val ownerProducts = remember(uiState.products, filterByFarmerId) {
        val list = if (filterByFarmerId != null) {
            uiState.products.filter { it.farmerId == filterByFarmerId }
        } else {
            uiState.products
        }
        list.map { it.toOwnerProduct() }
    }

    LaunchedEffect(uiState.actionMessage, uiState.error) {
        uiState.actionMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
        uiState.error?.let { err ->
            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
            viewModel.clearMessages()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ProductList(
            storeName = storeName,
            products = ownerProducts,
            isLoading = uiState.isLoading,
            onNavigateBack = onNavigateBack,
            onProductUpdated = { updated ->
                val original = rawProductsById[updated.id]
                val payload = updated.toFullUpdatePayload(original = original)
                viewModel.updateProduct(updated.id, payload)
            },
            onProductDeleted = { deleted ->
                viewModel.deleteProduct(deleted.id)
            }
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = FarmGreenPrimary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductList(
    storeName: String? = null,
    products: List<OwnerProduct> = emptyList(),
    isLoading: Boolean = false,
    onNavigateBack: () -> Unit = {},
    onProductUpdated: (OwnerProduct) -> Unit = {},
    onProductDeleted: (OwnerProduct) -> Unit = {}
) {
    val resolvedStoreName = storeName?.takeIf { it.isNotBlank() }
        ?: stringResource(id = R.string.store_my_shop)
    var editingProduct by remember { mutableStateOf<OwnerProduct?>(null) }
    var productToDelete by remember { mutableStateOf<OwnerProduct?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        containerColor = BackgroundSoft,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(id = R.string.manage_title),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(id = R.string.manage_subtitle, resolvedStoreName, products.size),
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !isLoading) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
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
            if (products.isEmpty()) {
                EmptyManageProductState(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 12.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(products, key = { it.id }) { item ->
                        OwnerProductCard(
                            product = item,
                            enabled = !isLoading,
                            onEditClick = { editingProduct = item },
                            onDeleteClick = { productToDelete = item }
                        )
                    }
                }
            }
        }
    }

    val targetEdit = editingProduct
    if (targetEdit != null) {
        ModalBottomSheet(
            onDismissRequest = { editingProduct = null },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            UpdateProductSheet(
                product = targetEdit,
                onDismiss = { editingProduct = null },
                onSave = { name, price, quantity, unit, category, description, location, phoneNumber ->
                    val updated = targetEdit.copy(
                        productName = name,
                        productPrice = price,
                        quantity = quantity,
                        unit = unit.ifBlank { targetEdit.unit },
                        category = category.ifBlank { targetEdit.category },
                        description = description,
                        location = location,
                        phoneNumber = phoneNumber
                    )
                    onProductUpdated(updated)
                    editingProduct = null
                }
            )
        }
    }

    val targetDelete = productToDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            containerColor = Color.White,
            title = {
                Text(
                    text = stringResource(id = R.string.manage_delete_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(id = R.string.manage_delete_message, targetDelete.productName),
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onProductDeleted(targetDelete)
                        productToDelete = null
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.manage_delete),
                        color = FarmCoralCta,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text(
                        text = stringResource(id = R.string.manage_cancel),
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }
}

@Composable
private fun EmptyManageProductState(modifier: Modifier = Modifier) {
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
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(FarmGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Inventory2,
                    contentDescription = null,
                    tint = FarmGreenPrimary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(id = R.string.manage_empty_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(id = R.string.manage_empty_desc),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun OwnerProductCard(
    product: OwnerProduct,
    enabled: Boolean = true,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FarmGreenLight),
                contentAlignment = Alignment.Center
            ) {
                if (!product.productImage.isNullOrBlank()) {
                    AsyncImage(
                        model = product.productImage,
                        contentDescription = product.productName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                        tint = FarmGreenPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = FarmGreenLight
                ) {
                    Text(
                        text = localizedCategoryName(product.categoryId),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FarmGreenPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = product.productName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${product.productPrice}៛ / ${product.unit}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = FarmCoralCta
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = stringResource(id = R.string.manage_stock, product.quantity, product.unit),
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Row(
//                horizontalAlignment = Alignment.End,
//                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onEditClick,
                    enabled = enabled,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(FarmGreenLight)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Update Product",
                        tint = FarmGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(20.dp))

                IconButton(
                    onClick = onDeleteClick,
                    enabled = enabled,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFDECEC))
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Product",
                        tint = FarmCoralCta,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateProductSheet(
    product: OwnerProduct,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        price: String,
        quantity: String,
        unit: String,
        category: String,
        description: String,
        location: String,
        phoneNumber: String
    ) -> Unit
) {
    var name by remember(product) { mutableStateOf(product.productName) }
    var price by remember(product) { mutableStateOf(product.productPrice) }
    var quantity by remember(product) { mutableStateOf(product.quantity) }
    var unit by remember(product) { mutableStateOf(product.unit) }
    val initialCategoryLabel = localizedCategoryName(product.categoryId)
    var category by remember(product, initialCategoryLabel) { mutableStateOf(initialCategoryLabel) }
    var description by remember(product) { mutableStateOf(product.description) }
    var location by remember(product) { mutableStateOf(product.location) }
    var phoneNumber by remember(product) { mutableStateOf(product.phoneNumber) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var quantityError by remember { mutableStateOf<String?>(null) }
    val errorNameRequired = stringResource(id = R.string.manage_error_name)
    val errorPriceRequired = stringResource(id = R.string.manage_error_price)
    val errorQuantityRequired = stringResource(id = R.string.manage_error_quantity)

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
            text = stringResource(id = R.string.manage_update_title),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(id = R.string.manage_update_subtitle),
            fontSize = 12.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                nameError = null
            },
            label = { Text(stringResource(id = R.string.manage_name_label)) },
            placeholder = { Text(stringResource(id = R.string.manage_name_example)) },
            isError = nameError != null,
            supportingText = {
                if (nameError != null) Text(nameError!!, color = FarmCoralCta)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = price,
                onValueChange = {
                    price = it
                    priceError = null
                },
                label = { Text(stringResource(id = R.string.manage_price_label)) },
                placeholder = { Text("2500") },
                isError = priceError != null,
                supportingText = {
                    if (priceError != null) Text(priceError!!, color = FarmCoralCta)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = quantity,
                onValueChange = {
                    quantity = it
                    quantityError = null
                },
                label = { Text(stringResource(id = R.string.manage_quantity_label)) },
                placeholder = { Text("100") },
                isError = quantityError != null,
                supportingText = {
                    if (quantityError != null) Text(quantityError!!, color = FarmCoralCta)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text(stringResource(id = R.string.manage_category_label)) },
                placeholder = { Text(stringResource(id = R.string.manage_category_example)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1.3f)
            )

            OutlinedTextField(
                value = unit,
                onValueChange = { unit = it },
                label = { Text(stringResource(id = R.string.manage_unit_label)) },
                placeholder = { Text("kg") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.weight(0.7f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text(stringResource(id = R.string.manage_location_label)) },
                placeholder = { Text(stringResource(id = R.string.manage_location_example)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text(stringResource(id = R.string.manage_phone_label)) },
                placeholder = { Text("012345678") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(stringResource(id = R.string.manage_description_label)) },
            placeholder = { Text(stringResource(id = R.string.manage_description_example)) },
            minLines = 2,
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))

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
                Text(stringResource(id = R.string.manage_cancel), color = TextSecondary, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val trimmedPrice = price.trim()
                    val trimmedQty = quantity.trim()

                    nameError = if (trimmedName.isEmpty()) errorNameRequired else null
                    priceError = if (trimmedPrice.isEmpty()) errorPriceRequired else null
                    quantityError = if (trimmedQty.isEmpty()) errorQuantityRequired else null

                    if (nameError == null && priceError == null && quantityError == null) {
                        onSave(
                            trimmedName,
                            trimmedPrice,
                            trimmedQty,
                            unit.trim(),
                            category.trim(),
                            description.trim(),
                            location.trim(),
                            phoneNumber.trim()
                        )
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
                Text(
                    text = stringResource(id = R.string.manage_save),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun ProductListPreview() {
    ProductList(
        storeName = "ហាងស្រូវសុខា",
        products = listOf(
            OwnerProduct(
                id = 1,
                productName = "អង្ករផ្ការំដួល លេខ១",
                productPrice = "2,800",
                quantity = "500",
                unit = "kg",
                category = "ស្រូវ អង្ករ",
                description = "អង្ករថ្មី គុណភាពល្អ",
                location = "ខេត្តបាត់ដំបង",
                phoneNumber = "012345678"
            ),
            OwnerProduct(
                id = 2,
                productName = "ពោតក្រហមស្ងួត",
                productPrice = "1,450",
                quantity = "1,200",
                unit = "kg",
                category = "កសិផល"
            )
        )
    )
}