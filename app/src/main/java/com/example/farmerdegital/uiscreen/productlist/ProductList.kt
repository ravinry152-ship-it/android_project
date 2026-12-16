package com.example.farmerdegital.uiscreen.productlist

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

// Color Palette matching Farmer Digital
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
    val productImage: String? = null,
    val isAvailable: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductList(
    storeName: String = "ហាងរបស់ខ្ញុំ",
    initialProducts: List<OwnerProduct> = emptyList(),
    onNavigateBack: () -> Unit = {},
    onProductUpdated: (OwnerProduct) -> Unit = {},
    onProductDeleted: (OwnerProduct) -> Unit = {}
) {
    val products = remember {
        mutableStateListOf<OwnerProduct>().apply { addAll(initialProducts) }
    }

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
                            text = "គ្រប់គ្រងទំនិញ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "$storeName • ${products.size} មុខទំនិញ",
                            fontSize = 12.sp,
                            color = TextSecondary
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
                            onEditClick = { editingProduct = item },
                            onDeleteClick = { productToDelete = item }
                        )
                    }
                }
            }
        }
    }

    // BottomSheet for Update Product only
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
                onSave = { name, price, quantity, unit, category, imageUrl ->
                    val index = products.indexOfFirst { it.id == targetEdit.id }
                    val updated = targetEdit.copy(
                        productName = name,
                        productPrice = price,
                        quantity = quantity,
                        unit = unit.ifBlank { targetEdit.unit },
                        category = category.ifBlank { targetEdit.category },
                        productImage = imageUrl.ifBlank { null }
                    )
                    if (index != -1) {
                        products[index] = updated
                    }
                    onProductUpdated(updated)
                    editingProduct = null
                }
            )
        }
    }

    // Delete Confirmation Dialog
    val targetDelete = productToDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            containerColor = Color.White,
            title = {
                Text(
                    text = "លុបទំនិញ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "តើអ្នកប្រាកដថាចង់លុប \"${targetDelete.productName}\" ចេញពីបញ្ជីមែនទេ?",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            },
            //==============Logout   Button=========================
            confirmButton = {
                TextButton(
                    onClick = {
                        products.removeAll { it.id == targetDelete.id }
                        onProductDeleted(targetDelete)
                        productToDelete = null
                    }
                ) {
                    Text(
                        text = "លុប",
                        color = FarmCoralCta,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text(
                        text = "បោះបង់",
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
                text = "មិនទាន់មានទំនិញសម្រាប់គ្រប់គ្រងទេ",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "នៅពេលមានទំនិញក្នុងហាង អ្នកអាចកែប្រែព័ត៌មាន តម្លៃ ស្តុក ឬលុបទំនិញចេញបាននៅទីនេះ។",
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
                        text = product.category,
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
                    text = "ស្តុក៖ ${product.quantity} ${product.unit}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onEditClick,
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

                IconButton(
                    onClick = onDeleteClick,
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
        imageUrl: String
    ) -> Unit
) {
    var name by remember(product) { mutableStateOf(product.productName) }
    var price by remember(product) { mutableStateOf(product.productPrice) }
    var quantity by remember(product) { mutableStateOf(product.quantity) }
    var unit by remember(product) { mutableStateOf(product.unit) }
    var category by remember(product) { mutableStateOf(product.category) }
    var imageUrl by remember(product) { mutableStateOf(product.productImage ?: "") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var quantityError by remember { mutableStateOf<String?>(null) }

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
            text = "កែប្រែទំនិញ",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "កែសម្រួលព័ត៌មានទំនិញរបស់អ្នក",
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
            label = { Text("ឈ្មោះទំនិញ *") },
            placeholder = { Text("ឧ. អង្ករផ្ការំដួល") },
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
                label = { Text("តម្លៃ (៛) *") },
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
                label = { Text("បរិមាណស្តុក *") },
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
                label = { Text("ប្រភេទ") },
                placeholder = { Text("ស្រូវ អង្ករ") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1.3f)
            )

            OutlinedTextField(
                value = unit,
                onValueChange = { unit = it },
                label = { Text("ឯកតា") },
                placeholder = { Text("kg") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.weight(0.7f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("URL រូបភាព (ស្រេចចិត្ត)") },
            placeholder = { Text("https://...") },
            singleLine = true,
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
                Text("បោះបង់", color = TextSecondary, fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val trimmedPrice = price.trim()
                    val trimmedQty = quantity.trim()

                    nameError = if (trimmedName.isEmpty()) "សូមបញ្ចូលឈ្មោះទំនិញ" else null
                    priceError = if (trimmedPrice.isEmpty()) "សូមបញ្ចូលតម្លៃ" else null
                    quantityError = if (trimmedQty.isEmpty()) "សូមបញ្ចូលស្តុក" else null

                    if (nameError == null && priceError == null && quantityError == null) {
                        onSave(
                            trimmedName,
                            trimmedPrice,
                            trimmedQty,
                            unit.trim(),
                            category.trim(),
                            imageUrl.trim()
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
                    text = "រក្សាទុក",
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
        initialProducts = listOf(
            OwnerProduct(
                id = 1,
                productName = "អង្ករផ្ការំដួល លេខ១",
                productPrice = "2,800",
                quantity = "500",
                unit = "kg",
                category = "ស្រូវ អង្ករ"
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