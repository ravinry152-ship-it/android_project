package com.example.farmerdegital.uiscreen.detailproduct

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.farmerdegital.R
import com.example.farmerdegital.data.models.Product
import com.example.farmerdegital.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.DecimalFormat

private const val IMAGE_BASE_URL = "http://10.0.2.2:8000/"

private val FarmGreenPrimary = Color(0xFF1E7E48)
private val FarmGreenLight = Color(0xFFE8F5EE)
private val FarmCoralCta = Color(0xFFE5484D)
private val BackgroundSoft = Color(0xFFF6F7F9)
private val TextPrimary = Color(0xFF1A1D1A)
private val TextSecondary = Color(0xFF64748B)
private val BorderLight = Color(0xFFE2E8F0)

private val productCategories = listOf(
    "ស្រូវ អង្ករ",
    "បន្លែផ្លែឈើ",
    "គ្រាប់ពូជ",
    "ជី និងថ្នាំកសិកម្ម",
    "កសិផលផ្សេងៗ"
)

private fun categoryName(id: Int): String =
    productCategories.getOrNull(id - 1) ?: "កសិផល"

private fun resolveImageUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null
    return if (path.startsWith("http://") || path.startsWith("https://")) {
        path
    } else {
        IMAGE_BASE_URL + path.trimStart('/')
    }
}

@Composable
private fun localizedCategoryName(id: Int): String = when (id) {
    1 -> stringResource(R.string.category_rice)
    2 -> stringResource(R.string.category_vegetables)
    3 -> stringResource(R.string.category_seeds)
    4 -> stringResource(R.string.category_fertilizer)
    5 -> stringResource(R.string.category_other)
    else -> stringResource(R.string.category_number, id)
}

data class ProductDetailUiModel(
    val id: Int = 1,
    val categoryId: Int = 2,
    val farmerId: Int = 1,
    val name: String = "បន្លែស្រស់សរីរាង្គ (Fresh Organic Vegetables)",
    val categoryName: String = "បន្លែរ",
    val pricePerKg: Double = 3500.0,
    val stockKg: Int = 50,
    val description: String = "ផលិតផលកសិកម្មស្រស់ៗប្រមូលផលថ្មីៗពីកសិដ្ឋាន មិនប្រើថ្នាំគីមីលើសកម្រិត និងធានាគុណភាពសម្រាប់ការចម្អិនប្រចាំថ្ងៃ។",
    val sellerName: String = "កសិដ្ឋាន ធម្មជាតិខ្មែរ",
    val sellerLocation: String = "ខេត្តកណ្ដាល • ដឹកជញ្ជូនក្នុងថ្ងៃ",
    val phoneNumber: String = "",
    val imageUrl: String? = null,
    val isVerified: Boolean = true
)

private fun Product.toDetailUiModel(): ProductDetailUiModel {
    return ProductDetailUiModel(
        id = id,
        categoryId = category,
        farmerId = farmerId,
        name = productName,
        categoryName = categoryName(category),
        pricePerKg = productPrice.toDoubleOrNull() ?: 0.0,
        stockKg = quantity,
        description = productDescription,
        sellerName = storeName.orEmpty(),
        sellerLocation = location,
        phoneNumber = phoneNumber,
        imageUrl = resolveImageUrl(productImage),
        isVerified = true
    )
}

data class ProductDetailUiState(
    val product: ProductDetailUiModel? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class ProductDetailViewModel(
    private val repository: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private var loadedProductId: Int? = null

    fun loadProduct(productId: Int, force: Boolean = false) {
        if (!force && loadedProductId == productId && _uiState.value.product != null) {
            return
        }
        loadedProductId = productId

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            repository.getProductById(productId).fold(
                onSuccess = { product ->
                    _uiState.value = ProductDetailUiState(
                        product = product.toDetailUiModel(),
                        isLoading = false,
                        error = null
                    )
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun ProductDetailRoute(
    productId: Int,
    onBackClick: () -> Unit = {},
    onAddToCart: (ProductDetailUiModel, Int) -> Unit = { _, _ -> },
    onBuyNow: (ProductDetailUiModel, Int) -> Unit = { _, _ -> },
    onSellerClick: (ProductDetailUiModel) -> Unit = {},
    productDetailViewModel: ProductDetailViewModel = viewModel()
) {
    val uiState by productDetailViewModel.uiState.collectAsState()

    LaunchedEffect(productId) {
        productDetailViewModel.loadProduct(productId)
    }

    when {
        uiState.isLoading && uiState.product == null -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = FarmGreenPrimary)
            }
        }

        uiState.product != null -> {
            ProductDetailScreen(
                product = uiState.product!!,
                onBackClick = onBackClick,
                onAddToCart = onAddToCart,
                onBuyNow = onBuyNow,
                onSellerClick = onSellerClick
            )
        }

        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundSoft)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = uiState.error ?: stringResource(id = R.string.detail_not_found),
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { productDetailViewModel.loadProduct(productId, force = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
                ) {
                    Text(stringResource(id = R.string.detail_retry))
                }
            }
        }
    }
}

@Composable
fun ProductDetailScreen(
    product: ProductDetailUiModel = ProductDetailUiModel(),
    onBackClick: () -> Unit = {},
    onAddToCart: (ProductDetailUiModel, Int) -> Unit = { _, _ -> },
    onBuyNow: (ProductDetailUiModel, Int) -> Unit = { _, _ -> },
    onSellerClick: (ProductDetailUiModel) -> Unit = {}
) {
    var quantity by remember(product.id) { mutableIntStateOf(1) }
    var isFavorite by remember(product.id) { mutableStateOf(false) }

    val maxStock = product.stockKg.coerceAtLeast(1)
    val unitPriceFormatted = remember(product.pricePerKg) {
        BigDecimal.valueOf(product.pricePerKg).stripTrailingZeros().toPlainString()
    }
    val totalPriceFormatted = remember(product.pricePerKg, quantity) {
        val total = product.pricePerKg * quantity
        DecimalFormat("#,###.##").format(total)
    }

    Scaffold(
        containerColor = BackgroundSoft,
        bottomBar = {
            ProductDetailBottomBar(
                totalPriceText = "${totalPriceFormatted}៛",
                quantity = quantity,
                onAddToCart = { onAddToCart(product, quantity) },
                onBuyNow = { onBuyNow(product, quantity) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Image + Overlay Back & Favorite Buttons
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(FarmGreenLight)
            ) {
                if (!product.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Eco,
                            contentDescription = product.name,
                            tint = FarmGreenPrimary,
                            modifier = Modifier.size(96.dp)
                        )
                    }
                }

                // Top Overlay Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBackClick),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.92f),
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { isFavorite = !isFavorite },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.92f),
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) FarmCoralCta else TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Category & Stock Badges
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = FarmGreenPrimary
                    ) {
                        Text(
                            text = localizedCategoryName(product.categoryId),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.94f)
                    ) {
                        Text(
                            text = stringResource(id = R.string.detail_stock, product.stockKg),
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Main Product Info Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${unitPriceFormatted}៛/1kg",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FarmCoralCta
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = FarmGreenLight
                        ) {
                            Text(
                                text = if (product.stockKg > 0) stringResource(id = R.string.detail_in_stock) else stringResource(id = R.string.detail_out_of_stock),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = FarmGreenPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quantity Selector Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(BackgroundSoft)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {


//
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = stringResource(id = R.string.detail_info_title),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = product.description.ifBlank { stringResource(R.string.detail_no_description) },
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Seller Card
                    Card(
                        onClick = { onSellerClick(product) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = BackgroundSoft),
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(46.dp),
                                shape = CircleShape,
                                color = FarmGreenLight
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Storefront,
                                        contentDescription = "Seller",
                                        tint = FarmGreenPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = product.sellerName.ifBlank {
                                            stringResource(R.string.detail_seller_number, product.farmerId)
                                        },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (product.isVerified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Verified",
                                            tint = FarmGreenPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(3.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = product.sellerLocation.ifBlank { stringResource(R.string.detail_no_location) },
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (product.phoneNumber.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = null,
                                            tint = TextSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = product.phoneNumber,
                                            fontSize = 12.sp,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun ProductDetailBottomBar(
    totalPriceText: String,
    quantity: Int,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
//            Column(modifier = Modifier.weight(0.9f)) {
//                Text(
//                    text = "សរុប ($quantity kg)",
//                    fontSize = 11.sp,
//                    color = TextSecondary
//                )
//                Text(
//                    text = totalPriceText,
//                    fontSize = 17.sp,
//                    fontWeight = FontWeight.ExtraBold,
//                    color = FarmCoralCta,
//                    maxLines = 1,
//                    overflow = TextOverflow.Ellipsis
//                )
//            }

//            OutlinedButton(
//                onClick = onAddToCart,
//                modifier = Modifier
//                    .weight(1f)
//                    .height(46.dp),
//                shape = RoundedCornerShape(12.dp),
//                border = BorderStroke(1.5.dp, FarmGreenPrimary),
//                contentPadding = PaddingValues(horizontal = 8.dp)
//            ) {
//                Icon(
//                    imageVector = Icons.Outlined.AddShoppingCart,
//                    contentDescription = null,
//                    tint = FarmGreenPrimary,
//                    modifier = Modifier.size(18.dp)
//                )
//                Spacer(modifier = Modifier.width(6.dp))
//                Text(
//                    text = "កន្ត្រក",
//                    fontSize = 13.sp,
//                    fontWeight = FontWeight.SemiBold,
//                    color = FarmGreenPrimary,
//                    maxLines = 1
//                )
//            }

            Button(
                onClick = onBuyNow,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Forum,
                    contentDescription = stringResource(id = R.string.detail_contact_farmer),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = R.string.detail_contact_farmer),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


