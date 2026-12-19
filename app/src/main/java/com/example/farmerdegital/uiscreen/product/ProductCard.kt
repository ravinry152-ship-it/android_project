package com.example.farmerdegital.uiscreen.product

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.farmerdegital.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.math.BigDecimal

private val MintSearchBg = Color(0xFFF4FBF6)
private val SoftCardBg = Color(0xFFFAF9F6)
private val SoftChipCircleBg = Color(0xFFF6EFE6)
private val AccentGreen = Color(0xFF1E7E48)
private val AccentGreenDark = Color(0xFF145A32)

data class MarketCategoryItem(
    val id: String,
    @StringRes val title: Int,
    val filterKey: String,
    @param:DrawableRes val imageRes: Int? = null,
    val imageUrl: String? = null,
    val circleColor: Color = Color(0xFFF4F8F5),
    val iconTint: Color = AccentGreen
)

data class PopularMarketItem(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val imageUrl: String? = null,
    val discountText: String? = null,
    val circleColor: Color = Color(0xFFF3EFE6),
    val iconTint: Color = AccentGreen
)

private val defaultCategories = listOf(
    MarketCategoryItem(
        id = "1",
        title = R.string.market_cat_all,
        filterKey = "Fruits",
        circleColor = Color(0xFFFFF6E5)
    ),
    MarketCategoryItem(
        id = "2",
        title = R.string.market_cat_fruits,
        filterKey = "Fruits",
        imageRes = R.drawable.fruite,
        circleColor = Color(0xFFFFF6E5)
    ),
    MarketCategoryItem(
        id = "3",
        title = R.string.market_cat_rice,
        filterKey = "Dairy",
        imageRes = R.drawable.rice,
        circleColor = Color(0xFFEAF4FF)
    ),
    MarketCategoryItem(
        id = "4",
        title = R.string.market_cat_vegetables,
        filterKey = "Vegetables",
        imageRes = R.drawable.vegettabkes,
        circleColor = Color(0xFFE9F8EE)
    ),
    MarketCategoryItem(
        id = "5",
        title = R.string.market_cat_meat,
        filterKey = "Meat",
        imageRes = R.drawable.meat,
        circleColor = Color(0xFFFFEFEF)
    )
)

private val defaultPopularItems = listOf(
    PopularMarketItem(
        id = "p1",
        name = "Vegetables",
        category = "Vegetables",
        price = 4.99,
        discountText = null,
        circleColor = Color(0xFFF2EFE9),
        iconTint = Color(0xFF2E7D32)
    ),
    PopularMarketItem(
        id = "p2",
        name = "Large Apples",
        category = "Fruits",
        price = 3.99,
        discountText = "20% OFF",
        circleColor = Color(0xFFF2EFE9),
        iconTint = Color(0xFFC62828)
    ),
    PopularMarketItem(
        id = "p3",
        name = "Cucumbers",
        category = "Vegetables",
        price = 2.99,
        discountText = "30% OFF",
        circleColor = Color(0xFFF2EFE9),
        iconTint = Color(0xFF388E3C)
    ),
    PopularMarketItem(
        id = "p4",
        name = "Meat",
        category = "Meat",
        price = 6.99,
        discountText = null,
        circleColor = Color(0xFFF2EFE9),
        iconTint = Color(0xFF6D4C41)
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarKetScreen(
    fallbackItems: List<PopularMarketItem> = defaultPopularItems,
    categories: List<MarketCategoryItem> = defaultCategories,
    onBackToHome: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    onSeeAllClick: () -> Unit = {},
    onItemClick: (PopularMarketItem) -> Unit = {},
    onAddToCart: (PopularMarketItem) -> Unit = {},
    productViewModel: ProductViewModel = viewModel()
) {
    val uiState by productViewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showAllItems by remember { mutableStateOf(true) }
    var favorites by remember { mutableStateOf(setOf<String>()) }
    var isRefreshing by remember { mutableStateOf(false) }
    val pullRefreshState = rememberPullToRefreshState()

    val onRefresh: () -> Unit = {
        coroutineScope.launch {
            isRefreshing = true
            productViewModel.loadProducts()
            delay(350L)
            isRefreshing = false
        }
    }

    // បំប្លែងទិន្នន័យពី Django Product model ទៅជា PopularMarketItem សម្រាប់ Card
    val apiItems = remember(uiState.products) {
        uiState.products.map { product ->
            val resolvedImageUrl = product.productImage?.let { path ->
                if (path.startsWith("http://") || path.startsWith("https://")) {
                    path
                } else {
                    "http://10.0.2.2:8000/${path.trimStart('/')}"
                }
            }

            PopularMarketItem(
                id = product.id.toString(),
                name = product.productName,
                category = product.category?.toString() ?: "",
                price = product.productPrice.toDoubleOrNull() ?: 0.0,
                imageUrl = resolvedImageUrl,
                discountText = null
            )
        }
    }

    val sourceItems = if (apiItems.isNotEmpty()) apiItems else fallbackItems
    val categoryFilter = selectedCategory

    val filteredItems = remember(sourceItems, searchQuery, categoryFilter) {
        sourceItems.filter { item ->
            val matchesCategory = categoryFilter == null ||
                    item.category.equals(categoryFilter, ignoreCase = true) ||
                    item.name.contains(categoryFilter, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.category.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    val visibleItems = if (showAllItems) filteredItems else filteredItems.take(4)

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = pullRefreshState,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9F8)),
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = pullRefreshState,
                isRefreshing = isRefreshing,
                color = AccentGreen,
                containerColor = Color.White,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // AppBar ទំនើបមាន Rounded Bottom Corners + Gradient + Search + Category Image Chips
            MarketTopAppBar(
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onBackToHome = onBackToHome,
                onFilterClick = onFilterClick,
                categories = categories,
                selectedCategory = selectedCategory,
                onSelectCategory = { filterKey ->
                    selectedCategory = if (selectedCategory == filterKey) null else filterKey
                }
            )

            // Section Header: ទំនិញថ្មីៗ + ចំនួន + ប៊ូតុងមើលបន្ថែម / បង្ហាញតិច
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(id = R.string.market_new_products),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF17211B)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

                if (filteredItems.size > 4) {
                    Text(
                        text = if (showAllItems) stringResource(id = R.string.market_show_less) else stringResource(id = R.string.market_see_more, filteredItems.size),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentGreen,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                showAllItems = !showAllItems
                                onSeeAllClick()
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            // Loading / Error / 2-Column Items Grid
            when {
                uiState.isLoading && !isRefreshing && sourceItems.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AccentGreen)
                    }
                }

                uiState.errorMessage != null && !isRefreshing && sourceItems.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.errorMessage ?: stringResource(id = R.string.market_load_error),
                            color = Color(0xFFC62828),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { productViewModel.loadProducts() },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
                        ) {
                            Text(stringResource(id = R.string.market_retry))
                        }
                    }
                }

                visibleItems.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(id = R.string.market_no_results),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6E7771)
                        )
                        if (selectedCategory != null || searchQuery.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    selectedCategory = null
                                    searchQuery = ""
                                }
                            ) {
                                Text(stringResource(id = R.string.market_clear_filter))
                            }
                        }
                    }
                }

                else -> {
                    val rows = visibleItems.chunked(2)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEach { item ->
                                    val isFav = item.id in favorites
                                    PopularItemCard(
                                        item = item,
                                        isFavorite = isFav,
                                        onToggleFavorite = {
                                            favorites = if (isFav) favorites - item.id else favorites + item.id
                                        },
                                        onClick = { onItemClick(item) },
                                        onAddToCart = { onAddToCart(item) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun MarketTopAppBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onBackToHome: () -> Unit,
    onFilterClick: () -> Unit,
    categories: List<MarketCategoryItem>,
    selectedCategory: String?,
    onSelectCategory: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        shadowElevation = 4.dp,
        color = Color.White
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            AccentGreenDark,
                            AccentGreen,
                            Color(0xFFEAF7EE)
                        )
                    )
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 12.dp, bottom = 18.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top Row: Back Button + Title + Avatar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(onClick = onBackToHome)
                            .padding(vertical = 2.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.95f),
                            shadowElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = AccentGreenDark,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = stringResource(id = R.string.market_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(id = R.string.market_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = Color(0xFFFFE0B2),
                        border = BorderStroke(1.5.dp, Color.White),
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "FM",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5D3A1A)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search Bar + Filter Button
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.market_search_hint),
                            color = Color(0xFF7B847E),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = AccentGreen
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = "Clear",
                                        tint = Color(0xFF6B736E)
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onFilterClick),
                                shape = CircleShape,
                                color = AccentGreen.copy(alpha = 0.12f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tune,
                                        contentDescription = "Filter",
                                        tint = AccentGreenDark,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MintSearchBg,
                        unfocusedContainerColor = MintSearchBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        cursorColor = AccentGreen
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Horizontal Category Cards with Images
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(categories, key = { it.id }) { category ->
                        val isSelected = selectedCategory == category.filterKey
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(74.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectCategory(category.filterKey) }
                                .padding(vertical = 2.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(64.dp),
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) Color.White else category.circleColor,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) AccentGreen else Color.White.copy(alpha = 0.8f)
                                ),
                                shadowElevation = if (isSelected) 4.dp else 1.dp
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        category.imageRes != null -> {
                                            Image(
                                                painter = painterResource(id = category.imageRes),
                                                contentDescription = stringResource(id = category.title),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                        }

                                        !category.imageUrl.isNullOrBlank() -> {
                                            AsyncImage(
                                                model = category.imageUrl,
                                                contentDescription = stringResource(id = category.title),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                        }

                                        else -> {
                                            Icon(
                                                imageVector = Icons.Outlined.Eco,
                                                contentDescription = stringResource(id = category.title),
                                                tint = category.iconTint,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = stringResource(id = category.title),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) AccentGreenDark else Color(0xFF1F2A24),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PopularItemCard(
    item: PopularMarketItem,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .background(item.circleColor),
                contentAlignment = Alignment.Center
            ) {
                if (!item.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Eco,
                        contentDescription = item.name,
                        tint = item.iconTint,
                        modifier = Modifier.size(48.dp)
                    )
                }

                if (item.discountText != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .rotate(-6f)
                    ) {
                        Text(
                            text = item.discountText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F2421),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp)
                        .clickable(onClick = onToggleFavorite)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color(0xFFD32F2F) else Color(0xFF262B28),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1E2320),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val formattedPrice = BigDecimal.valueOf(item.price)
                        .stripTrailingZeros()
                        .toPlainString()

                    Text(
                        text = "$formattedPrice៛/1kg",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = AccentGreen
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

//                Surface(
//                    modifier = Modifier
//                        .size(40.dp)
//                        .clip(CircleShape)
//                        .clickable(onClick = onAddToCart),
//                    shape = CircleShape,
//                    color = SoftChipCircleBg
//                ) {
//                    Box(contentAlignment = Alignment.Center) {
////                        Icon(
////                            imageVector = Icons.Outlined.AddShoppingCart,
////                            contentDescription = "Add ${item.name} to cart",
////                            tint = Color(0xFF232724),
////                            modifier = Modifier.size(20.dp)
////                        )
//                    }
//                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MarKetScreenPreview() {
    MaterialTheme {
        MarKetScreen()
    }
}