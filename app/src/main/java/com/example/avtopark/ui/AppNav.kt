package com.example.avtopark.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.avtopark.data.Role
import com.example.avtopark.data.db.BusEntity
import com.example.avtopark.data.db.DriverEntity
import com.example.avtopark.data.db.DriverWithBus
import com.example.avtopark.data.db.RouteEntity
import com.example.avtopark.data.db.depreciationPercent
import com.example.avtopark.ui.screens.BusDetailScreen
import com.example.avtopark.ui.screens.BusFormSheet
import com.example.avtopark.ui.screens.BusesScreen
import com.example.avtopark.ui.screens.DriverDetailScreen
import com.example.avtopark.ui.screens.DriverFormSheet
import com.example.avtopark.ui.screens.DriversScreen
import com.example.avtopark.ui.screens.LoginScreen
import com.example.avtopark.ui.screens.ProfileScreen
import com.example.avtopark.ui.screens.RouteDetailScreen
import com.example.avtopark.ui.screens.RouteFormSheet
import com.example.avtopark.ui.screens.RoutesScreen
import com.example.avtopark.ui.theme.AvtoparkTheme
import com.example.avtopark.ui.theme.PurpleGradient
import kotlinx.coroutines.launch

/** Разделы нижней навигации — второй вид навигации в приложении. */
private enum class Tab(val title: String, val icon: ImageVector) {
    ROUTES("Маршруты", Icons.Filled.Place),
    BUSES("Автобусы", Icons.Filled.DirectionsBus),
    DRIVERS("Водители", Icons.Filled.Person)
}

/** Экран, открытый поверх вкладок. */
private sealed interface Overlay {
    data class RouteDetail(val route: RouteEntity) : Overlay
    data class BusDetail(val bus: BusEntity) : Overlay
    data class DriverDetail(val item: DriverWithBus) : Overlay
    data object Profile : Overlay
}

/**
 * Корневой экран приложения.
 * Используются два вида навигации: нижняя панель вкладок (Navigation)
 * и отдельная активити с Carousel with MotionLayout.
 */
@Composable
fun AvtoparkAppRoot(viewModel: AppViewModel = viewModel()) {
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()

    AvtoparkTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (session == null) {
                LoginScreen(
                    onLogin = { login, password, role -> viewModel.login(login, password, role) },
                    onRegister = { login, email, password, role ->
                        viewModel.register(login, email, password, role)
                    }
                )
            } else {
                MainScaffold(viewModel = viewModel, darkTheme = darkTheme)
            }
        }
    }
}

@Composable
private fun MainScaffold(viewModel: AppViewModel, darkTheme: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val session by viewModel.session.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableStateOf(Tab.ROUTES.name) }
    var overlay by remember { mutableStateOf<Overlay?>(null) }
    var routeQuery by rememberSaveable { mutableStateOf("") }
    var busStateFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var driverRouteFilter by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingRoute by remember { mutableStateOf<RouteEntity?>(null) }
    var showRouteForm by remember { mutableStateOf(false) }
    var editingBus by remember { mutableStateOf<BusEntity?>(null) }
    var showBusForm by remember { mutableStateOf(false) }
    var editingDriver by remember { mutableStateOf<DriverEntity?>(null) }
    var editingDriverRoutes by remember { mutableStateOf<List<Long>>(emptyList()) }
    var showDriverForm by remember { mutableStateOf(false) }

    val currentTab = Tab.entries.firstOrNull { it.name == tab } ?: Tab.ROUTES
    val canEdit = session?.role == Role.DISPATCHER

    val routes by viewModel.repository.routes().collectAsState(initial = emptyList())
    val allBuses by viewModel.repository.buses().collectAsState(initial = emptyList())
    val buses by viewModel.repository.busesByState(busStateFilter).collectAsState(initial = emptyList())
    val drivers by viewModel.repository.driversWithBus().collectAsState(initial = emptyList())

    val visibleRoutes = remember(routes, routeQuery) {
        if (routeQuery.isBlank()) routes
        else routes.filter {
            it.number.contains(routeQuery, ignoreCase = true) ||
                it.name.contains(routeQuery, ignoreCase = true)
        }
    }

    val driversOnRoute = remember(drivers) {
        buildMap<Long, Int> {
            drivers.forEach { item ->
                item.routes.forEach { route ->
                    put(route.id, (get(route.id) ?: 0) + 1)
                }
            }
        }
    }

    val averageWear = remember(allBuses) {
        if (allBuses.isEmpty()) 0 else allBuses.sumOf { it.depreciationPercent() } / allBuses.size
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                AppHeader(
                    title = when {
                        overlay is Overlay.Profile -> "Профиль"
                        else -> "Автопарк"
                    },
                    subtitle = session?.role?.title ?: "",
                    onProfile = { overlay = Overlay.Profile }
                )
            },
            bottomBar = {
                if (overlay == null) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        Tab.entries.forEach { item ->
                            NavigationBarItem(
                                selected = currentTab == item,
                                onClick = {
                                    tab = item.name
                                    overlay = null
                                },
                                icon = { Icon(item.icon, contentDescription = item.title) },
                                label = { Text(item.title, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                AnimatedContent(
                    targetState = overlay,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "overlay"
                ) { target ->
                    when (val current = target) {
                        null -> when (currentTab) {
                            Tab.ROUTES -> RoutesScreen(
                                routes = visibleRoutes,
                                query = routeQuery,
                                onQueryChange = { routeQuery = it },
                                driversOnRoute = driversOnRoute,
                                apiKey = viewModel.apiKey,
                                canEdit = canEdit,
                                onOpenRoute = { overlay = Overlay.RouteDetail(it) },
                                onAdd = {
                                    editingRoute = null
                                    showRouteForm = true
                                },
                                onEdit = {
                                    editingRoute = it
                                    showRouteForm = true
                                },
                                onDelete = { route ->
                                    scope.launch { viewModel.repository.deleteRoute(route) }
                                }
                            )

                            Tab.BUSES -> BusesScreen(
                                buses = buses,
                                selectedState = busStateFilter,
                                onStateChange = { busStateFilter = it },
                                canEdit = canEdit,
                                onOpenBus = { overlay = Overlay.BusDetail(it) },
                                onAdd = {
                                    editingBus = null
                                    showBusForm = true
                                },
                                onEdit = {
                                    editingBus = it
                                    showBusForm = true
                                },
                                onDelete = { bus ->
                                    scope.launch { viewModel.repository.deleteBus(bus) }
                                }
                            )

                            Tab.DRIVERS -> DriversScreen(
                                drivers = drivers,
                                routes = routes,
                                selectedRouteId = driverRouteFilter,
                                onRouteFilter = { driverRouteFilter = it },
                                canEdit = canEdit,
                                onOpenDriver = { overlay = Overlay.DriverDetail(it) },
                                onAdd = {
                                    editingDriver = null
                                    editingDriverRoutes = emptyList()
                                    showDriverForm = true
                                },
                                onEdit = { item ->
                                    editingDriver = item.driver
                                    editingDriverRoutes = item.routes.map { it.id }
                                    showDriverForm = true
                                },
                                onDelete = { item ->
                                    scope.launch { viewModel.repository.deleteDriver(item.driver) }
                                }
                            )
                        }

                        is Overlay.RouteDetail -> RouteDetailScreen(
                            route = current.route,
                            drivers = drivers.filter { item -> item.routes.any { it.id == current.route.id } },
                            apiKey = viewModel.apiKey,
                            canEdit = canEdit,
                            onBack = { overlay = null },
                            onEdit = {
                                editingRoute = current.route
                                showRouteForm = true
                            },
                            onDelete = {
                                scope.launch {
                                    viewModel.repository.deleteRoute(current.route)
                                    overlay = null
                                }
                            }
                        )

                        is Overlay.BusDetail -> BusDetailScreen(
                            bus = allBuses.firstOrNull { it.id == current.bus.id } ?: current.bus,
                            drivers = drivers.filter { it.driver.busId == current.bus.id },
                            canEdit = canEdit,
                            onBack = { overlay = null },
                            onEdit = {
                                editingBus = current.bus
                                showBusForm = true
                            },
                            onDelete = {
                                scope.launch {
                                    viewModel.repository.deleteBus(current.bus)
                                    overlay = null
                                }
                            }
                        )

                        is Overlay.DriverDetail -> DriverDetailScreen(
                            item = drivers.firstOrNull { it.driver.id == current.item.driver.id }
                                ?: current.item,
                            canEdit = canEdit,
                            onBack = { overlay = null },
                            onEdit = {
                                editingDriver = current.item.driver
                                editingDriverRoutes = current.item.routes.map { it.id }
                                showDriverForm = true
                            },
                            onDelete = {
                                scope.launch {
                                    viewModel.repository.deleteDriver(current.item.driver)
                                    overlay = null
                                }
                            }
                        )

                        Overlay.Profile -> ProfileScreen(
                            session = session,
                            busesCount = allBuses.size,
                            routesCount = routes.size,
                            driversCount = drivers.size,
                            averageWear = averageWear,
                            darkTheme = darkTheme,
                            apiKey = viewModel.apiKey,
                            canOpenCarousel = true,
                            onToggleTheme = { viewModel.toggleTheme() },
                            onSaveApiKey = { viewModel.setApiKey(it) },
                            onOpenCarousel = {
                                context.startActivity(
                                    android.content.Intent(context, com.example.avtopark.carousel.CarouselActivity::class.java)
                                )
                            },
                            onLogout = {
                                overlay = null
                                viewModel.logout()
                            }
                        )
                    }
                }
            }
        }
    }

    if (showRouteForm) {
        RouteFormSheet(
            initial = editingRoute,
            onDismiss = { showRouteForm = false },
            onSave = { route ->
                scope.launch {
                    viewModel.repository.saveRoute(route)
                    showRouteForm = false
                }
            }
        )
    }

    if (showBusForm) {
        BusFormSheet(
            initial = editingBus,
            onDismiss = { showBusForm = false },
            onSave = { bus ->
                scope.launch {
                    viewModel.repository.saveBus(bus)
                    showBusForm = false
                }
            }
        )
    }

    if (showDriverForm) {
        DriverFormSheet(
            initial = editingDriver,
            initialRouteIds = editingDriverRoutes,
            buses = allBuses,
            routes = routes,
            onDismiss = { showDriverForm = false },
            onSave = { driver, routeIds ->
                scope.launch {
                    viewModel.repository.saveDriver(driver, routeIds)
                    showDriverForm = false
                }
            }
        )
    }
}

/** Фиолетовая шапка приложения с профилем пользователя. */
@Composable
private fun AppHeader(title: String, subtitle: String, onProfile: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(PurpleGradient))
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.IconButton(onClick = onProfile) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = "Профиль",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

/** Заглушка загрузки, используется при первом открытии базы. */
@Composable
fun LoadingState(text: String = "Загрузка данных автопарка…") {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(14.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
