package com.example.farmerdegital.uiscreen.product

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.farmerdegital.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private val MintSearchBg = Color(0xFFF6FBF7)
private val SoftCardBg = Color(0xFFFFFFFF)
private val ScreenBg = Color(0xFFF4F7F5)
private val AccentGreen = Color(0xFF1E7E48)
private val AccentGreenDark = Color(0xFF145A32)
private val AccentGreenSoft = Color(0xFFE5F4EA)

data class MarketCategoryItem(
    val id: String,
    val title: String,
    val filterKey: String,
    val categoryId: Int? = null,
    val isAll: Boolean = false,
    val imageUrl: String? = null
)

data class PopularMarketItem(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val categoryId: Int? = null,
    val imageUrl: String? = null,
    val discountText: String? = null,
    val circleColor: Color = Color(0xFFF2F6F3),
    val iconTint: Color = AccentGreen
)

private val localCategoryNames = mapOf(
    1 to "ស្រូវ  អង្ករ",
    3 to "ជីនិងថ្នាំកសិកម្ម",
    4 to "បន្លែផ្លែឈឺ",
    5 to "ត្រីសាច់",
    6 to "គ្រាប់ពូជ",
    7 to "កសិផលផ្សេងៗ"
)

private val defaultCategories = listOf(
    MarketCategoryItem(id = "all", title = "ទាំងអស់", filterKey = "", isAll = true),
    MarketCategoryItem(id = "1", title = "ស្រូវ  អង្ករ", filterKey = "ស្រូវ  អង្ករ", categoryId = 1),
    MarketCategoryItem(id = "3", title = "ជីនិងថ្នាំគ្រាប់ពូជកសិកម្ម", filterKey = "ជីនិងថ្នាំកសិកម្ម", categoryId = 3),
    MarketCategoryItem(id = "4", title = "បន្លែផ្លែឈឺ", filterKey = "បន្លែផ្លែឈឺ", categoryId = 4),
//    MarketCategoryItem(id = "5", title = "ត្រីសាច់", filterKey = "ត្រីសាច់", categoryId = 5),
//    MarketCategoryItem(id = "6", title = "គ្រាប់ពូជ", filterKey = "គ្រាប់ពូជ", categoryId = 6),
//    MarketCategoryItem(id = "7", title = "កសិផលផ្សេងៗ", filterKey = "កសិផលផ្សេងៗ", categoryId = 7)
)

private val defaultPopularItems = listOf(
    PopularMarketItem(id = "p1", name = "បន្លែស្រស់", category = "បន្លែផ្លែឈឺ", categoryId = 4, price = 4.99),
    PopularMarketItem(id = "p2", name = "អង្ករផ្កាម្លិះ", category = "ស្រូវ  អង្ករ", categoryId = 1, price = 12.50, discountText = "10% OFF"),
    PopularMarketItem(id = "p3", name = "ជីធម្មជាតិ", category = "ជីនិងថ្នាំកសិកម្ម", categoryId = 3, price = 8.00),
    PopularMarketItem(id = "p4", name = "សាច់គោស្រស់", category = "ត្រីសាច់", categoryId = 5, price = 9.50)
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

    val apiItems = remember(uiState.products, uiState.categories) {
        val remoteCategoryNames = uiState.categories.associate { category ->
            category.id to (category.nameKh?.takeIf { it.isNotBlank() }
                ?: category.nameEn?.takeIf { it.isNotBlank() }
                ?: localCategoryNames[category.id]
                ?: "")
        }

        uiState.products.map { product ->
            val resolvedImageUrl = product.productImage?.let { path ->
                if (path.startsWith("http://") || path.startsWith("https://")) {
                    path
                } else {
                    "http://10.0.2.2:8000/${path.trimStart('/')}"
                }
            }

            val resolvedCategory = remoteCategoryNames[product.category]?.takeIf { it.isNotBlank() }
                ?: localCategoryNames[product.category]
                ?: ""

            PopularMarketItem(
                id = product.id.toString(),
                name = product.productName,
                category = resolvedCategory,
                categoryId = product.category,
                price = product.productPrice.toDoubleOrNull() ?: 0.0,
                imageUrl = resolvedImageUrl
            )
        }
    }

    val sourceItems = if (apiItems.isNotEmpty()) apiItems else fallbackItems
    val selectedCategoryItem = remember(categories, selectedCategory) {
        categories.firstOrNull { it.filterKey == selectedCategory }
    }
    val normalizedQuery = searchQuery.trim()

    val filteredItems = remember(sourceItems, normalizedQuery, selectedCategoryItem) {
        sourceItems.filter { item ->
            val matchesCategory = selectedCategoryItem == null ||
                    selectedCategoryItem.isAll ||
                    (selectedCategoryItem.categoryId != null && item.categoryId == selectedCategoryItem.categoryId) ||
                    item.category.contains(selectedCategoryItem.filterKey, ignoreCase = true) ||
                    item.name.contains(selectedCategoryItem.filterKey, ignoreCase = true)

            val matchesQuery = normalizedQuery.isBlank() ||
                    item.name.contains(normalizedQuery, ignoreCase = true) ||
                    item.category.contains(normalizedQuery, ignoreCase = true)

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
            .background(ScreenBg),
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
            MarketTopAppBar(
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onBackToHome = onBackToHome,
                onFilterClick = onFilterClick,
                categories = categories,
                selectedCategory = selectedCategory,
                onSelectCategory = { filterKey ->
                    selectedCategory = if (filterKey.isEmpty() || selectedCategory == filterKey) null else filterKey
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.market_new_products),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF17211B)
                    )

                    Surface(
                        shape = CircleShape,
                        color = AccentGreenSoft
                    ) {
                        Text(
                            text = "${filteredItems.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = AccentGreenDark,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }

                if (filteredItems.size > 4) {
                    Text(
                        text = if (showAllItems) {
                            stringResource(id = R.string.market_show_less)
                        } else {
                            stringResource(id = R.string.market_see_more, filteredItems.size)
                        },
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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        visibleItems.chunked(2).forEachIndexed { rowIndex, rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEachIndexed { colIndex, item ->
                                    val isFav = item.id in favorites
                                    PopularItemCard(
                                        item = item,
                                        isFavorite = isFav,
                                        animationDelayMillis = (rowIndex * 2 + colIndex) * 55,
                                        onToggleFavorite = {
                                            favorites = if (isFav) favorites - item.id else favorites + item.id
                                        },
                                        onClick = { onItemClick(item) },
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
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        shadowElevation = 2.dp,
        color = Color.White
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(AccentGreenDark, AccentGreen)
                    )
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 12.dp, bottom = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = stringResource(id = R.string.market_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 18.sp,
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
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "FM",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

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
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onFilterClick),
                                shape = CircleShape,
                                color = AccentGreenSoft
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tune,
                                        contentDescription = "Filter",
                                        tint = AccentGreenDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MintSearchBg,
                        unfocusedContainerColor = MintSearchBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        cursorColor = AccentGreen
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories, key = { it.id }) { category ->
                        val isSelected = if (category.isAll) {
                            selectedCategory == null
                        } else {
                            selectedCategory == category.filterKey
                        }

                        val chipBg by animateColorAsState(
                            targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.16f),
                            animationSpec = tween(durationMillis = 180),
                            label = "chipBg"
                        )
                        val chipText by animateColorAsState(
                            targetValue = if (isSelected) AccentGreenDark else Color.White,
                            animationSpec = tween(durationMillis = 180),
                            label = "chipText"
                        )

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectCategory(category.filterKey) },
                            shape = RoundedCornerShape(50),
                            color = chipBg,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f)
                            )
                        ) {
                            Text(
                                text = category.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = chipText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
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
    animationDelayMillis: Int,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember(item.id) { mutableStateOf(false) }
    LaunchedEffect(item.id) {
        delay(animationDelayMillis.coerceAtMost(350).toLong())
        visible = true
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardScale"
    )

    val favScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "favScale"
    )

    val favTint by animateColorAsState(
        targetValue = if (isFavorite) Color(0xFFD32F2F) else Color(0xFF5A655E),
        animationSpec = tween(durationMillis = 180),
        label = "favTint"
    )

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = 260)) +
                slideInVertically(
                    initialOffsetY = { fullHeight -> fullHeight / 6 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .scale(cardScale)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SoftCardBg),
            border = BorderStroke(1.dp, Color(0xFFE7ECE9)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(124.dp)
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
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.14f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    } else {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = CircleShape,
                            color = AccentGreenSoft.copy(alpha = 0.7f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Eco,
                                    contentDescription = item.name,
                                    tint = item.iconTint,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    if (!item.discountText.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFD32F2F)
                        ) {
                            Text(
                                text = item.discountText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(32.dp)
                            .scale(favScale)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleFavorite),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.94f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = favTint,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    if (item.category.isNotBlank()) {
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = AccentGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                    }

                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF17211B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "${String.format(Locale.US, "%.2f", item.price)}៛",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AccentGreenDark
                    )
                }
            }
        }
    }
}