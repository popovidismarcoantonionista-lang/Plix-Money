package com.plixmoney.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plixmoney.app.R
import com.plixmoney.app.data.model.User
import com.plixmoney.app.ui.theme.PlixMoneyTheme
import com.plixmoney.app.ui.theme.PrimaryGreen
import com.plixmoney.app.ui.theme.PrimaryGreenDark
import com.plixmoney.app.ui.theme.TextOnPrimary
import java.text.DecimalFormat

@Composable
fun DashboardScreen(
    onEarnPointsClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onHistoryClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    DashboardScreenContent(
        uiState = uiState,
        onEarnPointsClick = onEarnPointsClick,
        onWithdrawClick = onWithdrawClick,
        onHistoryClick = onHistoryClick,
        onRefresh = viewModel::refreshData,
        modifier = modifier
    )
}

@Composable
private fun DashboardScreenContent(
    uiState: DashboardUiState,
    onEarnPointsClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PrimaryGreen,
                        PrimaryGreenDark
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = stringResource(R.string.dashboard_title),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextOnPrimary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                uiState.user?.let { user ->
                    Text(
                        text = "Olá, ${user.name}!",
                        fontSize = 16.sp,
                        color = TextOnPrimary.copy(alpha = 0.9f)
                    )
                }
            }
            
            // Balance Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.dashboard_balance),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp),
                            color = PrimaryGreen
                        )
                    } else {
                        val points = uiState.user?.points ?: 0L
                        val reais = uiState.user?.pointsToReais() ?: 0.0
                        
                        Text(
                            text = "${DecimalFormat("#,###").format(points)}",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                        
                        Text(
                            text = stringResource(R.string.dashboard_points),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "≈ R$ ${"%.2f".format(reais)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Action Buttons
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Earn Points Button
                DashboardActionButton(
                    icon = Icons.Default.PlayArrow,
                    title = stringResource(R.string.dashboard_earn),
                    description = "Assista anúncios e ganhe pontos",
                    onClick = onEarnPointsClick,
                    backgroundColor = PrimaryGreen
                )
                
                // Withdraw Button
                DashboardActionButton(
                    icon = Icons.Default.AttachMoney,
                    title = stringResource(R.string.dashboard_withdraw),
                    description = "Saque seus pontos via PIX",
                    onClick = onWithdrawClick,
                    backgroundColor = MaterialTheme.colorScheme.secondary
                )
                
                // History Button
                DashboardActionButton(
                    icon = Icons.Default.History,
                    title = stringResource(R.string.dashboard_history),
                    description = "Veja seu histórico de transações",
                    onClick = onHistoryClick,
                    backgroundColor = MaterialTheme.colorScheme.tertiary
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Stats Card
            uiState.user?.let { user ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Estatísticas",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatItem(
                                label = "Total Ganho",
                                value = "R$ ${"%.2f".format(user.totalEarned)}"
                            )
                            
                            StatItem(
                                label = "Total Sacado",
                                value = "R$ ${"%.2f".format(user.totalWithdrawn)}"
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun DashboardActionButton(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen
        )
        
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    PlixMoneyTheme {
        DashboardScreenContent(
            uiState = DashboardUiState(
                isLoading = false,
                user = User(
                    name = "João Silva",
                    points = 2500L,
                    totalEarned = 25.0,
                    totalWithdrawn = 10.0
                )
            ),
            onEarnPointsClick = { },
            onWithdrawClick = { },
            onHistoryClick = { },
            onRefresh = { }
        )
    }
}