package com.plixmoney.app.ui.screens.earnings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plixmoney.app.R
import com.plixmoney.app.ads.UnityAdsManager
import com.plixmoney.app.ui.theme.PlixMoneyTheme
import com.plixmoney.app.ui.theme.PrimaryGreen
import com.plixmoney.app.ui.theme.PrimaryGreenDark
import com.plixmoney.app.ui.theme.TextOnPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarningsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EarningsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    EarningsScreenContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onRewardedVideoClick = {
            if (context is android.app.Activity) {
                viewModel.showRewardedVideo(context)
            }
        },
        onInterstitialClick = {
            if (context is android.app.Activity) {
                viewModel.showInterstitial(context)
            }
        },
        onReloadRewardedVideo = viewModel::loadRewardedVideo,
        onReloadInterstitial = viewModel::loadInterstitial,
        onErrorDismiss = viewModel::clearError,
        onSuccessDismiss = viewModel::clearSuccessMessage,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EarningsScreenContent(
    uiState: EarningsUiState,
    onBackClick: () -> Unit,
    onRewardedVideoClick: () -> Unit,
    onInterstitialClick: () -> Unit,
    onReloadRewardedVideo: () -> Unit,
    onReloadInterstitial: () -> Unit,
    onErrorDismiss: () -> Unit,
    onSuccessDismiss: () -> Unit,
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
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Bar
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.earnings_title),
                        color = TextOnPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = TextOnPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
            
            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Today's Earnings Card
                if (uiState.totalEarnedToday > 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(alpha = 0.9f)
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Pontos ganhos hoje",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Text(
                                text = "${uiState.totalEarnedToday}",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                            
                            Text(
                                text = "pontos",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                // Instructions Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Como ganhar pontos:",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "• Assista vídeos recompensados para ganhar 10 pontos\n" +
                                    "• Visualize anúncios intersticiais para ganhar 5 pontos\n" +
                                    "• 1000 pontos = R$ 1,00",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 20.sp
                        )
                    }
                }
                
                // Rewarded Video Card
                EarningsAdCard(
                    title = stringResource(R.string.earnings_rewarded_video),
                    description = "Assista um vídeo completo",
                    points = stringResource(R.string.earnings_rewarded_points),
                    icon = Icons.Default.PlayArrow,
                    isLoading = uiState.isRewardedVideoLoading,
                    isReady = uiState.isRewardedVideoReady,
                    isShowing = uiState.isRewardedVideoShowing,
                    onClick = onRewardedVideoClick,
                    onReload = onReloadRewardedVideo,
                    backgroundColor = PrimaryGreen
                )
                
                // Interstitial Ad Card
                EarningsAdCard(
                    title = stringResource(R.string.earnings_interstitial),
                    description = "Visualize um anúncio",
                    points = stringResource(R.string.earnings_interstitial_points),
                    icon = Icons.Default.Visibility,
                    isLoading = uiState.isInterstitialLoading,
                    isReady = uiState.isInterstitialReady,
                    isShowing = uiState.isInterstitialShowing,
                    onClick = onInterstitialClick,
                    onReload = onReloadInterstitial,
                    backgroundColor = MaterialTheme.colorScheme.secondary
                )
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
        
        // Success Snackbar
        uiState.successMessage?.let { message ->
            LaunchedEffect(message) {
                kotlinx.coroutines.delay(3000)
                onSuccessDismiss()
            }
            
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = message,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        // Error Snackbar
        uiState.errorMessage?.let { error ->
            LaunchedEffect(error) {
                kotlinx.coroutines.delay(3000)
                onErrorDismiss()
            }
            
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = error,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun EarningsAdCard(
    title: String,
    description: String,
    points: String,
    icon: ImageVector,
    isLoading: Boolean,
    isReady: Boolean,
    isShowing: Boolean,
    onClick: () -> Unit,
    onReload: () -> Unit,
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
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                
                Text(
                    text = points,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            when {
                isShowing -> {
                    Text(
                        text = "Anúncio em exibição...",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
                isLoading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.earnings_loading),
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
                isReady -> {
                    Button(
                        onClick = onClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = backgroundColor
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Assistir Agora",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                else -> {
                    OutlinedButton(
                        onClick = onReload,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp, Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Carregar Anúncio",
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EarningsScreenPreview() {
    PlixMoneyTheme {
        EarningsScreenContent(
            uiState = EarningsUiState(
                isRewardedVideoReady = true,
                isInterstitialReady = true,
                totalEarnedToday = 25L
            ),
            onBackClick = { },
            onRewardedVideoClick = { },
            onInterstitialClick = { },
            onReloadRewardedVideo = { },
            onReloadInterstitial = { },
            onErrorDismiss = { },
            onSuccessDismiss = { }
        )
    }
}