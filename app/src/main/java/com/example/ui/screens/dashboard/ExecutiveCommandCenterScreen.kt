package com.example.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Business
import com.example.data.model.IndustryType
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.MetricStatCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExecutiveCommandCenterScreen(
  repository: WorldOsRepository,
  onNavigateTo: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val activeBusiness by repository.activeBusiness.collectAsState()
  val activeBranch by repository.activeBranch.collectAsState()
  val orders by repository.orders.collectAsState()
  val products by repository.products.collectAsState()
  val aiInsights by repository.aiInsights.collectAsState()
  val currentUser by repository.currentUser.collectAsState()

  val totalGrossRevenue = remember(orders) {
    orders.sumOf { it.total } + 12840.0 // baseline + today's pos
  }

  val lowStockCount = remember(products) {
    products.count { it.stockQuantity <= it.minStockThreshold }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(SleekBgCanvas)
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Executive Greeting Banner
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(SleekCardBg)
          .border(1.dp, SleekBorder, RoundedCornerShape(24.dp))
          .padding(18.dp)
      ) {
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "EXECUTIVE COMMAND CENTER",
                color = Slate500,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
              )
              Text(
                text = "Welcome, ${currentUser.name.substringBefore(",")}",
                color = Slate900,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
              )
            }
            Box(
              modifier = Modifier
                .background(Indigo50, RoundedCornerShape(20.dp))
                .border(1.dp, Indigo100, RoundedCornerShape(20.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Text(
                text = activeBranch.name,
                color = Indigo700,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Business Health Card
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(SleekSubCardBg, RoundedCornerShape(16.dp))
              .border(1.dp, SleekBorder, RoundedCornerShape(16.dp))
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .background(Emerald100, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Text(text = "94", color = EmeraldDark, fontWeight = FontWeight.Black, fontSize = 14.sp)
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(text = "Enterprise Health Score", color = Slate900, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(text = "Optimal cash flow • Low stock risk managed", color = Slate500, fontSize = 10.sp)
              }
            }
            Button(
              onClick = { onNavigateTo("ai") },
              colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("AI Audit", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    // Top Metric KPI Grid
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        MetricStatCard(
          title = "Today's Gross Sales",
          value = "${activeBusiness.currencySymbol}${String.format(Locale.US, "%,.2f", totalGrossRevenue)}",
          deltaText = "18.4%",
          isPositive = true,
          icon = Icons.Default.TrendingUp,
          accentColor = Indigo600,
          modifier = Modifier.weight(1f)
        )
        MetricStatCard(
          title = "Active Orders / POS",
          value = "${orders.size + 24}",
          deltaText = "8.2%",
          isPositive = true,
          icon = Icons.Default.ShoppingBag,
          accentColor = RoseCoral,
          modifier = Modifier.weight(1f)
        )
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        MetricStatCard(
          title = "Loyalty Customers",
          value = "1,420",
          deltaText = "12.0%",
          isPositive = true,
          icon = Icons.Default.Groups,
          accentColor = EmeraldAccent,
          modifier = Modifier.weight(1f)
        )
        MetricStatCard(
          title = "Inventory Alerts",
          value = "$lowStockCount Items",
          deltaText = if (lowStockCount > 0) "Action Req" else "Optimal",
          isPositive = lowStockCount == 0,
          icon = Icons.Default.Inventory2,
          accentColor = AmberGold,
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Modular Industry Engines Launchpad
    item {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "MODULAR INDUSTRY ENGINES",
            color = Slate500,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
          )
          Text(
            text = "Active: ${activeBusiness.industry.displayName}",
            color = Indigo600,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          val engines = listOf(
            Triple("restaurant", "RestaurantOS", "🍽️ POS & KDS Queue"),
            Triple("hotel", "HotelOS", "🏨 Front Desk & Rooms"),
            Triple("healthcare", "HealthcareOS", "🩺 Patients & Rx"),
            Triple("salon", "SalonOS", "✂️ Stylists & Chairs"),
            Triple("retail", "RetailOS", "🛍️ Barcodes & SKU"),
            Triple("enterprise", "EnterpriseOS", "💼 CRM & Pipelines")
          )

          items(engines) { (route, name, subtitle) ->
            val isActive = (route == "restaurant" && activeBusiness.industry == IndustryType.RESTAURANT) ||
                (route == "hotel" && activeBusiness.industry == IndustryType.HOTEL) ||
                (route == "healthcare" && activeBusiness.industry == IndustryType.HEALTHCARE) ||
                (route == "salon" && activeBusiness.industry == IndustryType.SALON) ||
                (route == "retail" && activeBusiness.industry == IndustryType.RETAIL) ||
                (route == "enterprise" && activeBusiness.industry == IndustryType.ENTERPRISE)

            Box(
              modifier = Modifier
                .width(156.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable { onNavigateTo(route) }
                .background(if (isActive) Indigo50 else SleekCardBg)
                .border(
                  1.dp,
                  if (isActive) Indigo600 else SleekBorder,
                  RoundedCornerShape(20.dp)
                )
                .padding(14.dp)
            ) {
              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(text = subtitle.substringBefore(" "), fontSize = 22.sp)
                  if (isActive) {
                    StatusBadge("ACTIVE", "ACTIVE")
                  }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = name, color = Slate900, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(text = subtitle.substringAfter(" "), color = Slate500, fontSize = 11.sp, maxLines = 1)
              }
            }
          }
        }
      }
    }

    // AI OS Live Recommendations
    item {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Indigo600, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "AI OS INTELLIGENCE STREAM",
              color = Slate900,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }
          TextButton(onClick = { onNavigateTo("ai") }) {
            Text("View All Insights →", color = Indigo600, fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        aiInsights.take(2).forEach { insight ->
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 10.dp)
              .clip(RoundedCornerShape(24.dp))
              .background(SleekCardBg)
              .border(1.dp, SleekBorder, RoundedCornerShape(24.dp))
              .padding(16.dp)
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                StatusBadge(insight.category, "WARNING")
                Text(text = insight.impactScore, color = EmeraldDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(text = insight.title, color = Slate900, fontSize = 14.sp, fontWeight = FontWeight.Bold)
              Spacer(modifier = Modifier.height(4.dp))
              Text(text = insight.summary, color = Slate600, fontSize = 11.sp)
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
              ) {
                Button(
                  onClick = { onNavigateTo("ai") },
                  colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                  shape = RoundedCornerShape(12.dp),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                  Text(insight.actionButtonLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }
    }

    // Quick Action Bar
    item {
      Text(
        text = "GLOBAL OS QUICK SHORTCUTS",
        color = Slate500,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Button(
          onClick = { onNavigateTo("pos") },
          colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(vertical = 12.dp)
        ) {
          Icon(Icons.Default.PointOfSale, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Open POS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        Button(
          onClick = { onNavigateTo("products") },
          colors = ButtonDefaults.buttonColors(containerColor = SleekCardBg),
          shape = RoundedCornerShape(16.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder),
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(vertical = 12.dp)
        ) {
          Icon(Icons.Default.AddBox, contentDescription = null, tint = Indigo600, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Add Product", fontSize = 11.sp, color = Slate900, fontWeight = FontWeight.SemiBold)
        }

        Button(
          onClick = { onNavigateTo("media") },
          colors = ButtonDefaults.buttonColors(containerColor = SleekCardBg),
          shape = RoundedCornerShape(16.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder),
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(vertical = 12.dp)
        ) {
          Icon(Icons.Default.CloudUpload, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Media OS", fontSize = 11.sp, color = Slate900, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}
