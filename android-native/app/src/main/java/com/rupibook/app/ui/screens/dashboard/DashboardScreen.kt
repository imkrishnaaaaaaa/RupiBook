package com.rupibook.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rupibook.app.ui.components.PremiumAmountDisplay
import com.rupibook.app.ui.components.PremiumButton
import com.rupibook.app.ui.components.PremiumCard
import com.rupibook.app.ui.components.PremiumOutlinedButton
import com.rupibook.app.ui.components.PremiumScreen
import com.rupibook.app.ui.theme.RupiBookTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen(
  balance: Long = 0L,
  monthlyIncome: Long = 0L,
  monthlyExpense: Long = 0L,
  onExpenseClick: () -> Unit,
  onIncomeClick: () -> Unit,
  onSettingsClick: () -> Unit,
  onCaptureClick: () -> Unit
) {
  PremiumScreen {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
      // Balance Card - Hero section
      PremiumCard(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 16.dp),
        elevation = 2
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "Available Balance",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
          )
          androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
          PremiumAmountDisplay(
            amount = balance,
            isIncome = balance >= 0,
            fontSize = 56,
            showSign = false
          )
          androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 16.dp))
          
          // Quick stats row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "This Month",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              PremiumAmountDisplay(
                amount = monthlyIncome,
                isIncome = true,
                fontSize = 16,
                showSign = false
              )
              Text(text = "Income", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            // Custom divider instead of VerticalDivider
            Box(
              modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .padding(vertical = 16.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Column(
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "This Month",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              PremiumAmountDisplay(
                amount = monthlyExpense,
                isIncome = false,
                fontSize = 16,
                showSign = false
              )
              Text(text = "Expenses", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
              modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .padding(vertical = 16.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Column(
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              val net = monthlyIncome - monthlyExpense
              Text(
                text = "Net",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              PremiumAmountDisplay(
                amount = net,
                isIncome = net >= 0,
                fontSize = 16,
                showSign = true
              )
              Text(text = "Savings", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }

      // Quick Actions Grid
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          PremiumOutlinedButton(
            onClick = onExpenseClick,
            modifier = Modifier.weight(1f)
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(56.dp)
                  .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                  .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.Center
              ) {
                androidx.compose.material.icons.filled.Delete(
                  modifier = Modifier.size(24.dp),
                  tint = MaterialTheme.colorScheme.error
                )
              }
              Text(
                text = "Add Expense",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
          PremiumButton(
            onClick = onIncomeClick,
            modifier = Modifier.weight(1f),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary
            )
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(56.dp)
                  .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                  .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
              ) {
                androidx.compose.material.icons.filled.Add(
                  modifier = androidx.compose.foundation.layout.size(24.dp),
                  tint = MaterialTheme.colorScheme.primary
                )
              }
              Text(
                text = "Add Income",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimary
              )
            }
          }
        }
      }

      // Quick access cards
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Settings card
        PremiumCard(
          onClick = onSettingsClick,
          elevation = 0
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              androidx.compose.material.icons.filled.Settings(
                modifier = androidx.compose.foundation.layout.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
              )
            }
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(16.dp))
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
              Text(
                text = "Settings",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Categories, Budgets, Accounts",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            androidx.compose.material.icons.filled.ArrowForwardIos(
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = androidx.compose.foundation.layout.size(20.dp)
            )
          }
        }

        // Review captures card
        PremiumCard(
          onClick = onCaptureClick,
          elevation = 0
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.tertiaryContainer),
              contentAlignment = Alignment.Center
            ) {
              androidx.compose.material.icons.filled.Receipt(
                modifier = androidx.compose.foundation.layout.size(24.dp),
                tint = MaterialTheme.colorScheme.tertiary
              )
            }
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(16.dp))
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
              Text(
                text = "Review Captures",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "SMS, Receipts, Notifications",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            androidx.compose.material.icons.filled.ArrowForwardIos(
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = androidx.compose.foundation.layout.size(20.dp)
            )
          }
        }
      }
    }
  }
}