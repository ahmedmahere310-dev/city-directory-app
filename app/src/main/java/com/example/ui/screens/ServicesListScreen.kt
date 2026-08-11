package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryEntity
import com.example.data.local.CityEntity
import com.example.data.local.ServiceEntity
import com.example.ui.components.CategoryFilterChip
import com.example.ui.components.CitySelectorDropdown
import com.example.ui.components.ServiceCard
import com.example.ui.viewmodel.SortOption

import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.FilterChipDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesListScreen(
    cities: List<CityEntity>,
    selectedCity: CityEntity?,
    categories: List<CategoryEntity>,
    selectedCategoryId: String?,
    services: List<ServiceEntity>,
    searchQuery: String,
    sortOption: SortOption,
    onlyFavorites: Boolean = false,
    onlyVerified: Boolean = false,
    only24Hours: Boolean = false,
    onBackClick: () -> Unit,
    onCitySelected: (CityEntity) -> Unit,
    onCategorySelect: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onSortOptionSelect: (SortOption) -> Unit,
    onToggleFavoritesFilter: () -> Unit = {},
    onToggleVerifiedFilter: () -> Unit = {},
    onToggle24HoursFilter: () -> Unit = {},
    onFavoriteToggle: (ServiceEntity) -> Unit = {},
    onServiceClick: (String) -> Unit,
    onAddServiceClick: () -> Unit
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (selectedCategoryId != null) {
                                categories.find { it.id == selectedCategoryId }?.name ?: "الخدمات"
                            } else "جميع الخدمات",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                actions = {
                    CitySelectorDropdown(
                        cities = cities,
                        selectedCity = selectedCity,
                        onCitySelected = onCitySelected
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddServiceClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_service_list")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "إضافة خدمة")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Input
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("بحث باسم المحل، الفني، أو العنوان...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("services_list_search_input")
                )
            }

            // Quick Filter Toggles (المفضلة - موثوق - 24 ساعة)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                item {
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = onToggleFavoritesFilter,
                        label = { Text("❤️ المفضلة") },
                        modifier = Modifier.testTag("filter_chip_favorites")
                    )
                }
                item {
                    FilterChip(
                        selected = onlyVerified,
                        onClick = onToggleVerifiedFilter,
                        label = { Text("🛡️ موثوق ومضمون") },
                        modifier = Modifier.testTag("filter_chip_verified")
                    )
                }
                item {
                    FilterChip(
                        selected = only24Hours,
                        onClick = onToggle24HoursFilter,
                        label = { Text("⚡ 24/7 مفتوح") },
                        modifier = Modifier.testTag("filter_chip_24h")
                    )
                }
            }

            // Categories Filter Bar
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { onCategorySelect(null) },
                        label = { Text("الكل") },
                        modifier = Modifier.testTag("category_chip_all")
                    )
                }

                items(categories) { cat ->
                    CategoryFilterChip(
                        category = cat,
                        isSelected = cat.id == selectedCategoryId,
                        onClick = { onCategorySelect(cat.id) }
                    )
                }
            }

            // Sort & Results Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "النتائج (${services.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clickable { sortMenuExpanded = true }
                            .testTag("sort_selector_trigger")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = sortOption.titleAr,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        SortOption.values().forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.titleAr) },
                                onClick = {
                                    onSortOptionSelect(option)
                                    sortMenuExpanded = false
                                },
                                modifier = Modifier.testTag("sort_option_${option.name}")
                            )
                        }
                    }
                }
            }

            // Services List
            if (services.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "لم نجد أي خدمة تطابق بحثك في ${selectedCity?.name ?: ""}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "اضغط هنا لإضافة هذا المحل/الفني الآن",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { onAddServiceClick() }
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(services) { service ->
                        val catName = categories.find { it.id == service.categoryId }?.name ?: "خدمة"
                        val cityName = cities.find { it.id == service.cityId }?.name ?: ""

                        ServiceCard(
                            service = service,
                            categoryName = catName,
                            cityName = cityName,
                            onCardClick = { onServiceClick(service.id) },
                            onFavoriteToggle = { onFavoriteToggle(service) }
                        )
                    }
                }
            }
        }
    }
}
