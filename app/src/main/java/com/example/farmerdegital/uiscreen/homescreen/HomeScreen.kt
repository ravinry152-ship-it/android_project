package com.example.farmerdegital.uiscreen.homescreen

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.farmerdegital.R
import com.example.farmerdegital.uiscreen.navigation.Routes
import com.example.farmerdegital.uiscreen.product.ProductViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Brand & Surface Palette
private val FarmGreenPrimary = Color(0xFF1E7E48)
private val FarmGreenLight = Color(0xFFE8F5EE)
private val FarmAmberAccent = Color(0xFFF59E0B)
private val FarmCoralCta = Color(0xFFE5484D)
private val BackgroundSoft = Color(0xFFF6F7F9)
private val TextPrimary = Color(0xFF1A1D1A)
private val TextSecondary = Color(0xFF64748B)
private val BorderLight = Color(0xFFE2E8F0)

data class AgriCategory(
    val id: String,
    @StringRes val title: Int,
    @param:DrawableRes val imageRes: Int,
    val badgeBg: Color,
    val route: String
)

data class PromoSlideCard(
    @param:DrawableRes val imageRes: Int
)



data class FarmListing(
    val id: Int,
    val title: String,
    val price: String,
    val location: String,
    val conditionOrUnit: String,
    val tagColor: Color,
    val accentBg: Color,
    val imageUrl: String?,
    val isVerified: Boolean = true
)

private val promoCards = listOf(
    PromoSlideCard(imageRes = R.drawable.img_7),
    PromoSlideCard(imageRes = R.drawable.img_8),
    PromoSlideCard(imageRes = R.drawable.img_9)
)

private val topFourCategories = listOf(
    AgriCategory(
        id = "buy",
        title = R.string.home_category_buy,
        imageRes = R.drawable.category1,
        badgeBg = Color(0xFFFFFDFD),
        route = Routes.PRODUCT_ALL
    ),
    AgriCategory(
        id = "sale",
        title = R.string.home_category_sale,
        imageRes = R.drawable.category2,
        badgeBg = Color(0xFFFFFDFD),
        route = Routes.SALE
    ),
    AgriCategory(
        id = "commodity_price",
        title = R.string.home_category_finance,
        imageRes = R.drawable.category3,
        badgeBg = Color(0xFFFFFDFD),
        route = Routes.Daily
    ),
    AgriCategory(
        id = "traders_price",
        title = R.string.home_category_shop,
        imageRes = R.drawable.category4,
        badgeBg = Color(0xFFFFFDFD),
        route = Routes.MY_SHOP
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    onNavigateToProduct: () -> Unit = {},
    onPostListingClick: () -> Unit = {},
    onBuyClick: (() -> Unit)? = null,
    onListingClick: (() -> Unit)? = null,
    onIncomeExpenseClick: (() -> Unit)? = null,
    onMyShopClick: (() -> Unit)? = null,
    productViewModel: ProductViewModel = viewModel()
) {
    val uiState by productViewModel.uiState.collectAsState()
    val context = LocalContext.current

    //============================Pull Refresh state===================
    val coroutineScope = rememberCoroutineScope()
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

    var searchQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(true) }
    var selectedNavIndex by remember { mutableIntStateOf(0) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }

    val listings = remember(uiState.products) {
        uiState.products.map { product ->
            val imageUrl = product.productImage?.let { path ->
                when {
                    path.startsWith("http://") || path.startsWith("https://") -> path
                    else -> "http://10.0.2.2:8000/${path.trimStart('/')}"
                }
            }

            FarmListing(
                id = product.id,
                title = product.productName,
                price = product.productPrice,
                location = product.location,
                conditionOrUnit = "Stock ${product.quantity}",
                tagColor = FarmGreenPrimary,
                accentBg = FarmGreenLight,
                imageUrl = imageUrl
            )
        }
    }

    val filteredListings = remember(listings, searchQuery) {
        listings.filter { listing ->
            searchQuery.isBlank() ||
                    listing.title.contains(searchQuery, ignoreCase = true) ||
                    listing.location.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = BackgroundSoft,
        topBar = {
            TopSearchHeader(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                onFilterClick = {}
            )
        },
        bottomBar = {
            FarmerBottomNavBar(
                selectedIndex = selectedNavIndex,
                onSelectIndex = { index ->
                    selectedNavIndex = index
                    when (index) {
                        1 -> navController.navigate(Routes.HOME) {
                            launchSingleTop = true
                        }
                        2 -> navController.navigate(Routes.Notification) {
                            launchSingleTop = true
                        }
                        3 -> navController.navigate(Routes.POST_PRODUCT) {
                            launchSingleTop = true
                        }
                        4 -> {
                            // ដូរទៅជា Route របស់ Notification Screen ក្នុង file Routes.kt របស់អ្នក
                            // ឧទាហរណ៍៖ navController.navigate(Routes.NOTIFICATION) { launchSingleTop = true }
                        }
                        5 -> navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    }
                },
                onSellClick = onPostListingClick
            )
        }
    ) { innerPadding ->
        //============================Pull Refresh Box===================
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullRefreshState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullRefreshState,
                    isRefreshing = isRefreshing,
                    color = FarmGreenPrimary,
                    containerColor = Color.White,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item {
                    PromoBannerSection(onLearnMoreClick = onNavigateToProduct)
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.home_buy_sell_title),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        IconButton(
                            onClick = { isGridView = !isGridView },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                                contentDescription = "Toggle View",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                //=================================Category==================================================
                item {
                    TopFourCategoriesSection(
                        selectedCategoryId = selectedCategoryId,
                        onSelectCategory = { category ->
                            selectedCategoryId = category.id

                            when (category.id) {
                                "buy" -> {
                                    onBuyClick?.invoke()
                                        ?: navController.navigate(Routes.PRODUCT_ALL) {
                                            launchSingleTop = true
                                        }
                                }

                                "sale" -> {
                                    onListingClick?.invoke()
                                        ?: navController.navigate(Routes.PRODUCT_LIST) {
                                            launchSingleTop = true
                                        }
                                }

                                "commodity_price" -> {
                                    onIncomeExpenseClick?.invoke()
                                        ?: navController.navigate(Routes.Daily) {
                                            launchSingleTop = true
                                        }
                                }

                                "traders_price" -> {
                                    onMyShopClick?.invoke()
                                        ?: navController.navigate(Routes.STORE_NAME) {
                                            launchSingleTop = true
                                        }
                                }
                            }
                        }
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.home_new_products),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        TextButton(
                            onClick = {
                                navController.navigate(Routes.PRODUCT_ALL) {
                                    launchSingleTop = true
                                }
                            }
                        ) {
                            Text(
                                text = stringResource(id = R.string.home_see_all),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                        }
                    }
                }

                when {
                    uiState.isLoading && !isRefreshing -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = FarmGreenPrimary)
                            }
                        }
                    }

                    uiState.error != null && !isRefreshing -> {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(id = R.string.home_load_error),
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = uiState.error ?: stringResource(id = R.string.home_unknown_error),
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { productViewModel.loadProducts() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = FarmGreenPrimary
                                    )
                                ) {
                                    Text(stringResource(id = R.string.home_retry))
                                }
                            }
                        }
                    }

                    filteredListings.isEmpty() -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (searchQuery.isBlank()) stringResource(id = R.string.home_no_products) else stringResource(id = R.string.home_no_search_results),
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    isGridView -> {
                        val rows = filteredListings.chunked(2)
                        items(rows, key = { row -> row.first().id }) { rowItems ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { listing ->
                                    ListingGridCard(
                                        listing = listing,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            navController.navigate(Routes.detailProduct(listing.id)) {
                                                launchSingleTop = true
                                            }
                                        }
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    else -> {
                        items(filteredListings, key = { it.id }) { listing ->
                            ListingRowCard(
                                listing = listing,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                onClick = {
                                    navController.navigate(Routes.detailProduct(listing.id)) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopSearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit
) {
    Surface(
        color = FarmGreenPrimary,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 8.dp, bottom = 14.dp, start = 12.dp, end = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.home_search_hint),
                            fontSize = 13.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = FarmGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onFilterClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filters",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun PromoBannerSection(
    onLearnMoreClick: () -> Unit,
    onSecondButtonClick: () -> Unit = {}
) {
    val pagerState = rememberPagerState(pageCount = { promoCards.size })
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState) {
        while (true) {
            delay(3500L)
            val nextPage = (pagerState.currentPage + 1) % promoCards.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 12.dp),
            pageSpacing = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val cardData = promoCards[page]
            Card(
                onClick = onLearnMoreClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = cardData.imageRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Button(
                        onClick = onSecondButtonClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FarmGreenPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .height(32.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.home_learn_more),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(promoCards.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (isSelected) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) FarmGreenPrimary else Color(0xFFCBD5E1))
                        .clickable {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                )
            }
        }
    }
}

@Composable
private fun TopFourCategoriesSection(
    selectedCategoryId: String?,
    onSelectCategory: (AgriCategory) -> Unit
) {
    Surface(
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            topFourCategories.forEach { category ->
                val isSelected = category.id == selectedCategoryId
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) FarmGreenLight else Color.Transparent)
                        .clickable { onSelectCategory(category) }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(category.badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = category.imageRes),
                            contentDescription = stringResource(id = category.title),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(id = category.title),
                        fontSize = 11.sp,
                        lineHeight = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) FarmGreenPrimary else TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ListingGridCard(
    listing: FarmListing,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .background(listing.accentBg),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = listing.imageUrl,
                    contentDescription = listing.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = listing.conditionOrUnit,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = listing.tagColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(26.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.88f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = "Save",
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = listing.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                val cleanPrice = listing.price.trim().let { raw ->
                    val numeric = raw.toBigDecimalOrNull()
                    if (numeric != null) {
                        numeric.stripTrailingZeros().toPlainString()
                    } else {
                        raw.removeSuffix(".00")
                    }
                }

                Text(
                    text = "$cleanPrice៛/1kg",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = FarmCoralCta
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = listing.location,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (listing.isVerified) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Verified Seller",
                            tint = FarmGreenPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListingRowCard(
    listing: FarmListing,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = listing.imageUrl,
                contentDescription = listing.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(listing.accentBg)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = listing.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = listing.price,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = FarmCoralCta
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${listing.location} • ${listing.conditionOrUnit}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun FarmerBottomNavBar(
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    onSellClick: () -> Unit
) {
    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = FarmGreenPrimary,
        selectedTextColor = FarmGreenPrimary,
        unselectedIconColor = TextSecondary,
        unselectedTextColor = TextSecondary,
        indicatorColor = FarmGreenLight
    )

    Surface(
        color = Color.White,
        shadowElevation = 6.dp
    ) {
        NavigationBar(
            containerColor = Color.White,
            tonalElevation = 0.dp
        ) {
            NavigationBarItem(
                selected = selectedIndex == 1,
                onClick = { onSelectIndex(1) },
                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                label = { Text(stringResource(id = R.string.nav_home), fontSize = 10.sp, maxLines = 1) },
                colors = navColors
            )
            NavigationBarItem(
                selected = selectedIndex == 2,
                onClick = { onSelectIndex(2) },
                icon = { Icon(Icons.Default.Notifications, contentDescription = "Notifications") },
                label = { Text(stringResource(id = R.string.nav_notifications), fontSize = 10.sp, maxLines = 1) },
                colors = navColors
            )

            NavigationBarItem(
                selected = selectedIndex ==3,
                onClick = {onSelectIndex(3)},
                icon = {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Post",
                        tint = FarmAmberAccent,
                        modifier = Modifier
                            .size(30.dp)
                            .offset(y = (-2).dp)
                    )
                },
                label = { Text(stringResource(id = R.string.nav_sell), fontSize = 10.sp, maxLines = 1) },
                colors = navColors
            )

            NavigationBarItem(
                selected = selectedIndex == 4,
                onClick = { onSelectIndex(4) },
                icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Market") },
                label = { Text(stringResource(id = R.string.nav_market), fontSize = 10.sp, maxLines = 1) },
                colors = navColors
            )

            NavigationBarItem(
                selected = selectedIndex == 5,
                onClick = { onSelectIndex(5) },
                icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                label = { Text(stringResource(id = R.string.nav_profile), fontSize = 10.sp, maxLines = 1) },
                colors = navColors
            )
        }
    }
}