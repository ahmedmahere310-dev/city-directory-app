package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.ScreenRoute
import com.example.ui.screens.AddServiceScreen
import com.example.ui.screens.AdminApprovalScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ServiceDetailScreen
import com.example.ui.screens.ServicesListScreen
import com.example.ui.theme.CityDirectoryTheme
import com.example.ui.viewmodel.DirectoryViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: DirectoryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CityDirectoryTheme {
                // Mandatory RTL Layout Provider for Arabic UI
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    CityDirectoryApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun CityDirectoryApp(viewModel: DirectoryViewModel) {
    val navController = rememberNavController()

    val cities by viewModel.cities.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val filteredServices by viewModel.filteredServices.collectAsState()
    val pendingServices by viewModel.pendingServices.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    val currentServiceDetail by viewModel.currentServiceDetail.collectAsState()
    val currentServiceReviews by viewModel.currentServiceReviews.collectAsState()

    val cityNotices by viewModel.cityNotices.collectAsState()
    val onlyFavorites by viewModel.onlyFavorites.collectAsState()
    val onlyVerified by viewModel.onlyVerified.collectAsState()
    val only24Hours by viewModel.only24Hours.collectAsState()

    NavHost(
        navController = navController,
        startDestination = ScreenRoute.Home.route,
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Home Screen
        composable(ScreenRoute.Home.route) {
            HomeScreen(
                cities = cities,
                selectedCity = selectedCity,
                categories = categories,
                topServices = filteredServices.take(5),
                notices = cityNotices,
                pendingCount = pendingServices.size,
                userProfile = userProfile,
                searchQuery = searchQuery,
                onCitySelected = { city ->
                    viewModel.selectCity(city)
                },
                onCategoryClick = { category ->
                    viewModel.selectCategory(category.id)
                    navController.navigate(ScreenRoute.ServicesList.route)
                },
                onSearchChange = { query ->
                    viewModel.setSearchQuery(query)
                },
                onSearchSubmit = {
                    navController.navigate(ScreenRoute.ServicesList.route)
                },
                onServiceClick = { serviceId ->
                    viewModel.setSelectedServiceId(serviceId)
                    navController.navigate(ScreenRoute.ServiceDetail.route)
                },
                onFavoriteToggle = { service ->
                    viewModel.toggleFavorite(service)
                },
                onAddServiceClick = {
                    navController.navigate(ScreenRoute.AddService.route)
                },
                onAdminClick = {
                    navController.navigate(ScreenRoute.AdminApproval.route)
                },
                onProfileClick = {
                    navController.navigate(ScreenRoute.Profile.route)
                },
                onViewAllServices = {
                    viewModel.selectCategory(null)
                    navController.navigate(ScreenRoute.ServicesList.route)
                }
            )
        }

        // 2. Services List Screen
        composable(ScreenRoute.ServicesList.route) {
            ServicesListScreen(
                cities = cities,
                selectedCity = selectedCity,
                categories = categories,
                selectedCategoryId = selectedCategoryId,
                services = filteredServices,
                searchQuery = searchQuery,
                sortOption = sortOption,
                onlyFavorites = onlyFavorites,
                onlyVerified = onlyVerified,
                only24Hours = only24Hours,
                onBackClick = { navController.popBackStack() },
                onCitySelected = { city -> viewModel.selectCity(city) },
                onCategorySelect = { categoryId -> viewModel.selectCategory(categoryId) },
                onSearchChange = { query -> viewModel.setSearchQuery(query) },
                onSortOptionSelect = { sort -> viewModel.setSortOption(sort) },
                onToggleFavoritesFilter = { viewModel.toggleFavoritesFilter() },
                onToggleVerifiedFilter = { viewModel.toggleVerifiedFilter() },
                onToggle24HoursFilter = { viewModel.toggle24HoursFilter() },
                onFavoriteToggle = { service -> viewModel.toggleFavorite(service) },
                onServiceClick = { serviceId ->
                    viewModel.setSelectedServiceId(serviceId)
                    navController.navigate(ScreenRoute.ServiceDetail.route)
                },
                onAddServiceClick = {
                    navController.navigate(ScreenRoute.AddService.route)
                }
            )
        }

        // 3. Service Detail Screen
        composable(ScreenRoute.ServiceDetail.route) {
            val service = currentServiceDetail
            val category = categories.find { it.id == service?.categoryId }
            val city = cities.find { it.id == service?.cityId }

            ServiceDetailScreen(
                service = service,
                category = category,
                city = city,
                reviews = currentServiceReviews,
                currentUserName = userProfile?.name ?: "",
                onBackClick = { navController.popBackStack() },
                onFavoriteToggle = {
                    if (service != null) {
                        viewModel.toggleFavorite(service)
                    }
                },
                onSubmitReview = { userName, rating, comment ->
                    if (service != null) {
                        viewModel.addReview(
                            serviceId = service.id,
                            userName = userName,
                            rating = rating,
                            comment = comment,
                            onSuccess = {}
                        )
                    }
                }
            )
        }

        // 4. Add Service Screen
        composable(ScreenRoute.AddService.route) {
            AddServiceScreen(
                cities = cities,
                categories = categories,
                defaultCityId = selectedCity?.id,
                onBackClick = { navController.popBackStack() },
                onSubmitNewService = { name, categoryId, cityId, phone, whatsapp, address, description ->
                    viewModel.addNewService(
                        name = name,
                        categoryId = categoryId,
                        cityId = cityId,
                        phone = phone,
                        whatsapp = whatsapp,
                        address = address,
                        description = description,
                        onSuccess = {}
                    )
                }
            )
        }

        // 5. Admin Approval Screen
        composable(ScreenRoute.AdminApproval.route) {
            AdminApprovalScreen(
                pendingServices = pendingServices,
                cities = cities,
                categories = categories,
                onBackClick = { navController.popBackStack() },
                onApproveService = { serviceId ->
                    viewModel.approveService(serviceId)
                },
                onRejectService = { serviceId ->
                    viewModel.rejectService(serviceId)
                }
            )
        }

        // 6. Profile Screen
        composable(ScreenRoute.Profile.route) {
            ProfileScreen(
                userProfile = userProfile,
                cities = cities,
                onBackClick = { navController.popBackStack() },
                onSaveProfile = { name, phone, defaultCityId ->
                    viewModel.updateUserProfile(name, phone, defaultCityId)
                },
                onToggleAdminMode = {
                    viewModel.toggleAdminMode()
                }
            )
        }
    }
}
