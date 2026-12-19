package com.example.farmerdegital.uiscreen.productlist

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.farmerdegital.R
import com.example.farmerdegital.data.models.Product
import com.example.farmerdegital.uiscreen.product.ProductViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

private val FarmGreenPrimary = Color(0xFF1E7E48)
private val FarmGreenDark = Color(0xFF145A32)
private val FarmGreenLight = Color(0xFFE8F5EE)
private val FarmCoralCta = Color(0xFFDC2626)
private val BackgroundSoft = Color(0xFFF4F6F8)
private val TextPrimary = Color(0xFF111827)
private val TextSecondary = Color(0xFF6B7280)
private val BorderLight = Color(0xFFE5E7EB)

data class NewProductPost(
    val category: String = "ស្រូវ អង្ករ",
    val productName: String,
    val productPrice: String,
    val productDescription: String = "",
    val location: String = "",
    val quantity: String,
    val phoneNumber: String = "",
    val imageUri: String? = null
)

private val suggestedCategories = listOf(
    "ស្រូវ អង្ករ",
    "បន្លែផ្លែឈើ",
    "គ្រាប់ពូជ",
    "ជី និងថ្នាំកសិកម្ម",
    "កសិផលផ្សេងៗ"
)

private val suggestedCategoriesEnglish = listOf(
    "Rice & Paddy",
    "Vegetables & Fruits",
    "Seeds",
    "Fertilizer & Pesticides",
    "Other Farm Products"
)

private fun categoryToId(category: String): Int {
    val trimmed = category.trim()
    trimmed.toIntOrNull()?.let { return it }
    val khmerIndex = suggestedCategories.indexOfFirst { it == trimmed }
    val index = if (khmerIndex >= 0) khmerIndex else suggestedCategoriesEnglish.indexOfFirst { it == trimmed }
    return if (index >= 0) index + 1 else 1
}

fun NewProductPost.toProduct(
    farmerId: Int = 1 // កែទៅជា Farmer ID ពិតដែលមានក្នុង DB[cite: 2]
): Product {
    return Product(
        id = 0,
        productName = productName,
        productPrice = productPrice,
        productDescription = productDescription,
        quantity = quantity.toIntOrNull() ?: 0,
        productImage = imageUri,
        farmerId = farmerId,
        category = categoryToId(category),
        location = location,
        phoneNumber = phoneNumber
    )
}

@Composable
fun PostProductScreen(
    viewModel: ProductViewModel = viewModel(),
    storeName: String? = null,
    farmerId: Int? = 1, // កែទៅជា Farmer ID ពិតដែលមានក្នុង DB[cite: 2]
    defaultLocation: String = "",
    categories: List<String> = suggestedCategories,
    onNavigateBack: () -> Unit = {},
    onPostSuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val resolvedStoreName = storeName ?: stringResource(R.string.store_my_shop)

    LaunchedEffect(uiState.actionMessage, uiState.error) {
        uiState.actionMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
            onPostSuccess()
        }
        uiState.error?.let { errorMsg ->
            Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
            viewModel.clearMessages()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PostProduct(
            storeName = resolvedStoreName,
            farmerId = farmerId,
            defaultLocation = defaultLocation,
            categories = categories,
            isSubmitting = uiState.isLoading,
            onNavigateBack = onNavigateBack,
            onPostSubmit = { newPost ->
                val imagePart = uriToMultipartPart(
                    context = context,
                    uriString = newPost.imageUri,
                    partName = "product_image"
                )
                viewModel.addProductMultipart(
                    productName = newPost.productName.toPlainRequestBody(),
                    farmerId = (farmerId ?: 1).toString().toPlainRequestBody(),
                    category = categoryToId(newPost.category).toString().toPlainRequestBody(),
                    productPrice = newPost.productPrice.toPlainRequestBody(),
                    productDescription = newPost.productDescription.toPlainRequestBody(),
                    location = newPost.location.toPlainRequestBody(),
                    phoneNumber = newPost.phoneNumber.toPlainRequestBody(),
                    quantity = (newPost.quantity.toIntOrNull() ?: 0).toString().toPlainRequestBody(),
                    productImage = imagePart
                )
            }
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = FarmGreenPrimary)
            }
        }
    }
}


fun String.toPlainRequestBody(): RequestBody =
    this.toRequestBody("text/plain".toMediaTypeOrNull())

fun uriToMultipartPart(
    context: Context,
    uriString: String?,
    partName: String = "product_image"
): MultipartBody.Part? {
    if (uriString.isNullOrBlank()) return null
    return try {
        val uri = Uri.parse(uriString)
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
        val ext = when {
            mimeType.contains("png") -> ".png"
            mimeType.contains("webp") -> ".webp"
            else -> ".jpg"
        }
        val tempFile = File.createTempFile("upload_product_", ext, context.cacheDir)
        FileOutputStream(tempFile).use { out ->
            inputStream.copyTo(out)
        }
        inputStream.close()

        val requestFile = tempFile.asRequestBody(mimeType.toMediaTypeOrNull())
        MultipartBody.Part.createFormData(partName, tempFile.name, requestFile)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostProduct(
    storeName: String? = null,
    farmerId: Int? = null,
    defaultLocation: String = "",
    categories: List<String> = suggestedCategories,
    isSubmitting: Boolean = false,
    onNavigateBack: () -> Unit = {},
    onPostSubmit: (NewProductPost) -> Unit = {}
) {
    val context = LocalContext.current
    val resolvedStoreName = storeName ?: stringResource(R.string.store_my_shop)
    val localizedSuggested = listOf(
        stringResource(R.string.category_rice),
        stringResource(R.string.category_vegetables),
        stringResource(R.string.category_seeds),
        stringResource(R.string.category_fertilizer),
        stringResource(R.string.category_other)
    )
    val categoryOptions = if (categories == suggestedCategories) localizedSuggested else categories.ifEmpty { localizedSuggested }
    val errorName = stringResource(R.string.post_error_name)
    val errorCategory = stringResource(R.string.post_error_category)
    val errorPrice = stringResource(R.string.post_error_price)
    val errorLocation = stringResource(R.string.post_error_location)
    val errorQuantity = stringResource(R.string.post_error_quantity)
    val fillAllMessage = stringResource(R.string.post_error_fill_all)

    var productName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categoryOptions.first()) }
    var productPrice by remember { mutableStateOf("") }
    var productDescription by remember { mutableStateOf("") }
    var location by remember(defaultLocation) { mutableStateOf(defaultLocation) }
    var quantity by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var categoryMenuExpanded by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var quantityError by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = FarmGreenPrimary,
        unfocusedBorderColor = BorderLight,
        focusedLabelColor = FarmGreenPrimary,
        cursorColor = FarmGreenPrimary,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

    Scaffold(
        containerColor = BackgroundSoft,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = stringResource(R.string.post_title),
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = if (farmerId != null) "$resolvedStoreName • ID #$farmerId" else resolvedStoreName,
                                fontSize = 12.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack, enabled = !isSubmitting) {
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
                HorizontalDivider(thickness = 1.dp, color = BorderLight)
            }
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 6.dp
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(thickness = 1.dp, color = BorderLight)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onNavigateBack,
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderLight)
                        ) {
                            Text(
                                text = stringResource(R.string.post_cancel),
                                color = TextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = {
                                val trimmedName = productName.trim()
                                val trimmedCategory = category.trim()
                                val trimmedPrice = productPrice.trim()
                                val trimmedDescription = productDescription.trim()
                                val trimmedLocation = location.trim()
                                val trimmedQuantity = quantity.trim()

                                nameError = if (trimmedName.isEmpty()) errorName else null
                                categoryError = if (trimmedCategory.isEmpty()) errorCategory else null
                                priceError = if (trimmedPrice.isEmpty()) errorPrice else null
                                locationError = if (trimmedLocation.isEmpty()) errorLocation else null
                                quantityError = if (trimmedQuantity.isEmpty()) errorQuantity else null

                                val hasError = listOfNotNull(
                                    nameError,
                                    categoryError,
                                    priceError,
                                    locationError,
                                    quantityError
                                ).isNotEmpty()

                                if (hasError) {
                                    Toast.makeText(
                                        context,
                                        fillAllMessage,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Button
                                }

                                onPostSubmit(
                                    NewProductPost(
                                        category = trimmedCategory,
                                        productName = trimmedName,
                                        productPrice = trimmedPrice,
                                        productDescription = trimmedDescription,
                                        location = trimmedLocation,
                                        quantity = trimmedQuantity,
                                        phoneNumber = phoneNumber.trim(),
                                        imageUri = selectedImageUri?.toString()
                                    )
                                )
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .weight(1.4f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FarmGreenPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = if (isSubmitting) stringResource(R.string.post_submitting) else stringResource(R.string.post_submit),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.post_image_section),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = stringResource(R.string.post_image_hint),
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(175.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(FarmGreenLight)
                                .clickable(enabled = !isSubmitting) {
                                    imagePickerLauncher.launch("image/*")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedImageUri != null) {
                                AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = "Selected Product Image",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                IconButton(
                                    onClick = { selectedImageUri = null },
                                    enabled = !isSubmitting,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.55f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove Image",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AddPhotoAlternate,
                                            contentDescription = null,
                                            tint = FarmGreenPrimary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = stringResource(R.string.post_image_pick),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = FarmGreenDark
                                    )
                                    Text(
                                        text = "JPG, PNG, WEBP",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.post_info_section),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        OutlinedTextField(
                            value = productName,
                            onValueChange = {
                                productName = it
                                nameError = null
                            },
                            enabled = !isSubmitting,
                            label = { Text(stringResource(R.string.post_name_label)) },
                            placeholder = { Text(stringResource(R.string.post_name_example)) },
                            isError = nameError != null,
                            supportingText = {
                                if (nameError != null) {
                                    Text(nameError!!, color = FarmCoralCta)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = category,
                                onValueChange = {
                                    category = it
                                    categoryError = null
                                },
                                enabled = !isSubmitting,
                                label = { Text(stringResource(R.string.post_category_label)) },
                                placeholder = { Text(stringResource(R.string.post_category_placeholder)) },
                                isError = categoryError != null,
                                supportingText = {
                                    if (categoryError != null) {
                                        Text(categoryError!!, color = FarmCoralCta)
                                    }
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { categoryMenuExpanded = true },
                                        enabled = !isSubmitting
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = "Select Category",
                                            tint = TextSecondary
                                        )
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            DropdownMenu(
                                expanded = categoryMenuExpanded,
                                onDismissRequest = { categoryMenuExpanded = false },
                                containerColor = Color.White
                            ) {
                                categoryOptions.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option, color = TextPrimary) },
                                        onClick = {
                                            category = option
                                            categoryError = null
                                            categoryMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categoryOptions.take(3).forEach { chipCategory ->
                                val selected = category == chipCategory
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (selected) FarmGreenPrimary else FarmGreenLight,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable(enabled = !isSubmitting) {
                                            category = chipCategory
                                            categoryError = null
                                        }
                                ) {
                                    Text(
                                        text = chipCategory,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (selected) Color.White else FarmGreenDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = productPrice,
                                onValueChange = {
                                    productPrice = it
                                    priceError = null
                                },
                                enabled = !isSubmitting,
                                label = { Text(stringResource(R.string.post_price_label)) },
                                placeholder = { Text(stringResource(R.string.post_price_example)) },
                                isError = priceError != null,
                                supportingText = {
                                    if (priceError != null) {
                                        Text(priceError!!, color = FarmCoralCta)
                                    }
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
                                enabled = !isSubmitting,
                                label = { Text(stringResource(R.string.post_quantity_label)) },
                                placeholder = { Text(stringResource(R.string.post_quantity_example)) },
                                isError = quantityError != null,
                                supportingText = {
                                    if (quantityError != null) {
                                        Text(quantityError!!, color = FarmCoralCta)
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = location,
                            onValueChange = {
                                location = it
                                locationError = null
                            },
                            enabled = !isSubmitting,
                            label = { Text(stringResource(R.string.post_location_label)) },
                            placeholder = { Text(stringResource(R.string.post_location_example)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = FarmGreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            isError = locationError != null,
                            supportingText = {
                                if (locationError != null) {
                                    Text(locationError!!, color = FarmCoralCta)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            enabled = !isSubmitting,
                            label = { Text(stringResource(R.string.post_phone_label)) },
                            placeholder = { Text(stringResource(R.string.post_phone_example)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = productDescription,
                            onValueChange = { productDescription = it },
                            enabled = !isSubmitting,
                            label = { Text(stringResource(R.string.post_desc_label)) },
                            placeholder = { Text(stringResource(R.string.post_desc_example)) },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = FarmGreenLight),
                    border = BorderStroke(1.dp, FarmGreenPrimary.copy(alpha = 0.25f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = FarmGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = FarmGreenDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (farmerId != null) {
                                stringResource(R.string.post_will_show_with_id, resolvedStoreName, farmerId)
                            } else {
                                stringResource(R.string.post_will_show, resolvedStoreName)
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}