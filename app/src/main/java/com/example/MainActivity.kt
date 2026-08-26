package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.IndustryType
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.CommandPaletteDialog
import com.example.ui.components.GlobalTopBar
import com.example.ui.components.NotificationDrawer
import com.example.ui.screens.ai.AiOsScreen
import com.example.ui.screens.automation.AutomationWorkflowScreen
import com.example.ui.screens.commerce.OrdersPosScreen
import com.example.ui.screens.dashboard.ExecutiveCommandCenterScreen
import com.example.ui.screens.finance.FinanceInvoicesScreen
import com.example.ui.screens.industries.*
import com.example.ui.screens.media.MediaOsScreen
import com.example.ui.screens.products.ProductsInventoryScreen
import com.example.ui.screens.security.SecurityAuditScreen
import com.example.ui.screens.settings.SettingsDiagnosticsScreen
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val repository = WorldOsRepository(applicationContext)

    setContent {
      WorldOsTheme(darkTheme = true) {
        WorldOsApp(repository)
      }
    }
  }
}

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
  object Dashboard : BottomNavItem("dashboard", "Command", Icons.Default.Dashboard)
  object Pos : BottomNavItem("pos", "POS", Icons.Default.PointOfSale)
  object Industry : BottomNavItem("industry_hub", "Industry", Icons.Default.Business)
  object Ai : BottomNavItem("ai", "AI OS", Icons.Default.AutoAwesome)
  object More : BottomNavItem("more_hub", "Hub", Icons.Default.Apps)
}

@Composable
fun WorldOsApp(repository: WorldOsRepository) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"

  val activeBusiness by repository.activeBusiness.collectAsState()
  val businesses by repository.businesses.collectAsState()
  val currentUser by repository.currentUser.collectAsState()
  val notifications by repository.notifications.collectAsState()
  val products by repository.products.collectAsState()
  val appwriteOnline by repository.appwriteOnline.collectAsState()

  var showCommandPalette by remember { mutableStateOf(false) }
  var showNotifications by remember { mutableStateOf(false) }
  var showMoreHubSheet by remember { mutableStateOf(false) }

  val unreadNotifications = remember(notifications) {
    notifications.count { !it.isRead }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = SleekBgCanvas,
    topBar = {
      GlobalTopBar(
        activeBusiness = activeBusiness,
        businesses = businesses,
        currentUser = currentUser,
        unreadNotificationsCount = unreadNotifications,
        appwriteOnline = appwriteOnline,
        onSwitchBusiness = { repository.switchBusiness(it) },
        onSwitchRole = { repository.switchUserRole(it) },
        onOpenCommandPalette = { showCommandPalette = true },
        onOpenNotifications = { showNotifications = true },
        onOpenAiCommandCenter = { navController.navigate("ai") }
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = Color.White,
        contentColor = Indigo600,
        tonalElevation = 2.dp,
        modifier = Modifier.border(1.dp, SleekBorder, RoundedCornerShape(0.dp))
      ) {
        val navItems = listOf(
          BottomNavItem.Dashboard,
          BottomNavItem.Pos,
          BottomNavItem.Industry,
          BottomNavItem.Ai,
          BottomNavItem.More
        )

        navItems.forEach { item ->
          val isSelected = when (item) {
            BottomNavItem.Dashboard -> currentRoute == "dashboard"
            BottomNavItem.Pos -> currentRoute == "pos" || currentRoute == "products"
            BottomNavItem.Industry -> currentRoute in listOf("restaurant", "hotel", "healthcare", "salon", "retail", "enterprise")
            BottomNavItem.Ai -> currentRoute == "ai"
            BottomNavItem.More -> currentRoute in listOf("media", "invoices", "automation", "security", "settings")
          }

          val label = if (item == BottomNavItem.Industry) {
            when (activeBusiness.industry) {
              IndustryType.RESTAURANT, IndustryType.CAFE -> "Dining"
              IndustryType.HOTEL -> "Resort"
              IndustryType.HEALTHCARE -> "Clinic"
              IndustryType.SALON -> "Salon"
              IndustryType.RETAIL -> "Retail"
              IndustryType.ENTERPRISE -> "CRM"
            }
          } else item.title

          NavigationBarItem(
            selected = isSelected,
            onClick = {
              when (item) {
                BottomNavItem.Dashboard -> navController.navigate("dashboard") { launchSingleTop = true }
                BottomNavItem.Pos -> navController.navigate("pos") { launchSingleTop = true }
                BottomNavItem.Industry -> {
                  val targetRoute = when (activeBusiness.industry) {
                    IndustryType.RESTAURANT, IndustryType.CAFE -> "restaurant"
                    IndustryType.HOTEL -> "hotel"
                    IndustryType.HEALTHCARE -> "healthcare"
                    IndustryType.SALON -> "salon"
                    IndustryType.RETAIL -> "retail"
                    IndustryType.ENTERPRISE -> "enterprise"
                  }
                  navController.navigate(targetRoute) { launchSingleTop = true }
                }
                BottomNavItem.Ai -> navController.navigate("ai") { launchSingleTop = true }
                BottomNavItem.More -> showMoreHubSheet = true
              }
            },
            icon = {
              Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = if (isSelected) Indigo600 else Slate400,
                modifier = Modifier.size(20.dp)
              )
            },
            label = {
              Text(
                text = label,
                color = if (isSelected) Indigo600 else Slate400,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
              )
            },
            colors = NavigationBarItemDefaults.colors(
              indicatorColor = Indigo50
            )
          )
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      NavHost(
        navController = navController,
        startDestination = "dashboard",
        modifier = Modifier.fillMaxSize()
      ) {
        composable("dashboard") {
          ExecutiveCommandCenterScreen(
            repository = repository,
            onNavigateTo = { route -> navController.navigate(route) }
          )
        }

        composable("ai") {
          AiOsScreen(repository = repository)
        }

        composable("pos") {
          OrdersPosScreen(repository = repository)
        }

        composable("products") {
          ProductsInventoryScreen(repository = repository)
        }

        composable("restaurant") {
          RestaurantOsScreen(
            repository = repository,
            onOpenPos = { navController.navigate("pos") }
          )
        }

        composable("hotel") {
          HotelOsScreen(repository = repository)
        }

        composable("healthcare") {
          HealthcareOsScreen(repository = repository)
        }

        composable("salon") {
          SalonOsScreen(repository = repository)
        }

        composable("retail") {
          RetailOsScreen(
            repository = repository,
            onOpenPos = { navController.navigate("pos") }
          )
        }

        composable("enterprise") {
          BusinessEnterpriseOsScreen(repository = repository)
        }

        composable("media") {
          MediaOsScreen(repository = repository)
        }

        composable("invoices") {
          FinanceInvoicesScreen(repository = repository)
        }

        composable("communication") {
          com.example.ui.screens.communication.CommunicationOsScreen(repository = repository)
        }

        composable("automation") {
          AutomationWorkflowScreen(repository = repository)
        }

        composable("security") {
          SecurityAuditScreen(repository = repository)
        }

        composable("settings") {
          SettingsDiagnosticsScreen(repository = repository)
        }
      }
    }
  }

  // Universal Command Palette Dialog
  if (showCommandPalette) {
    CommandPaletteDialog(
      products = products,
      onDismiss = { showCommandPalette = false },
      onNavigateTo = { route ->
        navController.navigate(route) { launchSingleTop = true }
      }
    )
  }

  // Notification Drawer
  if (showNotifications) {
    NotificationDrawer(
      notifications = notifications,
      onDismiss = { showNotifications = false },
      onMarkAllRead = { repository.markAllNotificationsRead() }
    )
  }

  // More Hub Modal
  if (showMoreHubSheet) {
    AlertDialog(
      onDismissRequest = { showMoreHubSheet = false },
      containerColor = SleekCardBg,
      shape = RoundedCornerShape(24.dp),
      title = {
        Text("World OS Modules Hub", color = Slate900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val hubs = listOf(
            Triple("communication", "Communication OS (WhatsApp & Calls)", Icons.Default.Chat),
            Triple("products", "Product Catalog & Stock", Icons.Default.Inventory2),
            Triple("media", "Cloudinary Media Assets", Icons.Default.CloudUpload),
            Triple("invoices", "Tax Invoices & PDF Receipts", Icons.Default.ReceiptLong),
            Triple("automation", "Automation OS Workflows", Icons.Default.Bolt),
            Triple("security", "Security Audit & RBAC Matrix", Icons.Default.Security),
            Triple("settings", "Appwrite & Cloud Settings", Icons.Default.Settings)
          )

          hubs.forEach { (route, name, icon) ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                  navController.navigate(route) { launchSingleTop = true }
                  showMoreHubSheet = false
                }
                .background(SleekSubCardBg)
                .border(1.dp, SleekBorder, RoundedCornerShape(14.dp))
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .background(Indigo50, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
              ) {
                Icon(icon, contentDescription = null, tint = Indigo600, modifier = Modifier.size(18.dp))
              }
              Spacer(modifier = Modifier.width(12.dp))
              Text(name, color = Slate900, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showMoreHubSheet = false }) {
          Text("Close", color = Indigo600, fontWeight = FontWeight.Bold)
        }
      }
    )
  }
}
