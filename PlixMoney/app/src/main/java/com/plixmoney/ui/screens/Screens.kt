package com.plixmoney.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.plixmoney.data.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(Color(0xFF0F1115)),
		contentAlignment = Alignment.Center
	) {
		Column(horizontalAlignment = Alignment.CenterHorizontally) {
			Text(
				text = "Plix Money",
				style = MaterialTheme.typography.headlineLarge,
				color = Color(0xFF18C088),
				fontWeight = FontWeight.Bold
			)
			Spacer(Modifier.height(8.dp))
			Text(text = "Ganhe pontos e saque via Pix", color = Color.White)
			Spacer(Modifier.height(24.dp))
			Button(onClick = onStart, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18C088))) {
				Text("Começar", color = Color.Black, fontWeight = FontWeight.Bold)
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(repository: UserRepository, onContinue: () -> Unit) {
	val scope = rememberCoroutineScope()
	var name by remember { mutableStateOf("") }
	var email by remember { mutableStateOf("") }
	var pix by remember { mutableStateOf("") }

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(Color(0xFF0F1115)),
		contentAlignment = Alignment.Center
	) {
		Card(modifier = Modifier.padding(16.dp)) {
			Column(Modifier.padding(16.dp)) {
				Text("Cadastro / Login", fontWeight = FontWeight.Bold)
				Spacer(Modifier.height(12.dp))
				OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") })
				Spacer(Modifier.height(8.dp))
				OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-mail") })
				Spacer(Modifier.height(8.dp))
				OutlinedTextField(value = pix, onValueChange = { pix = it }, label = { Text("Chave Pix") })
				Spacer(Modifier.height(16.dp))
				Button(onClick = {
					scope.launch {
						repository.quickLogin(name, email, pix)
						onContinue()
					}
				}, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18C088))) {
					Text("Salvar e continuar", color = Color.Black, fontWeight = FontWeight.Bold)
				}
				TextButton(onClick = {
					scope.launch {
						repository.quickLogin("Usuário", "user@example.com", "000")
						onContinue()
					}
				}) {
					Text("Login rápido")
				}
			}
		}
	}
}

@Composable
fun DashboardScreen(repository: PointsRepository, onEarn: () -> Unit, onWithdraw: () -> Unit, onHistory: () -> Unit) {
	val balance by repository.balanceState.collectAsState()
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(Color(0xFF0F1115)),
		contentAlignment = Alignment.Center
	) {
		Column(horizontalAlignment = Alignment.CenterHorizontally) {
			Text("Saldo em pontos", color = Color.White)
			Text(balance.points.toString(), color = Color(0xFF18C088), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
			Text("≈ R$ "+String.format(Locale.getDefault(), "%.2f", balance.toBRL()), color = Color.Gray)
			Spacer(Modifier.height(24.dp))
			Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
				Button(onClick = onEarn, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18C088))) {
					Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
					Spacer(Modifier.width(6.dp))
					Text("Ganhar Pontos", color = Color.Black)
				}
				Button(onClick = onWithdraw) {
					Icon(Icons.Default.AttachMoney, contentDescription = null)
					Spacer(Modifier.width(6.dp))
					Text("Sacar")
				}
			}
			TextButton(onClick = onHistory) { Icon(Icons.Default.History, contentDescription = null); Spacer(Modifier.width(6.dp)); Text("Histórico") }
		}
	}
}

@Composable
fun EarningsScreen(repository: PointsRepository, adsRepository: AdsRepository, onBack: () -> Unit) {
	val scope = rememberCoroutineScope()
	var msg by remember { mutableStateOf("") }
	val context = LocalContext.current
	val activity = context as? android.app.Activity
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(Color(0xFF0F1115)),
		contentAlignment = Alignment.Center
	) {
		Column(horizontalAlignment = Alignment.CenterHorizontally) {
			Button(onClick = {
				activity?.let {
					adsRepository.showRewarded(it, onReward = {
						scope.launch { repository.addPoints(POINTS_PER_REWARDED.toLong()) }
						msg = "+10 pontos adicionados!"
					}, onError = { msg = it })
				} ?: run { msg = "Atividade indisponível" }
			}, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18C088))) {
				Text("Vídeo recompensado (10 pts)", color = Color.Black)
			}
			Spacer(Modifier.height(12.dp))
			Button(onClick = {
				activity?.let {
					adsRepository.showInterstitial(it, onShown = {
						scope.launch { repository.addPoints(POINTS_PER_INTERSTITIAL.toLong()) }
						msg = "+5 pontos adicionados!"
					}, onError = { msg = it })
				} ?: run { msg = "Atividade indisponível" }
			}) {
				Text("Anúncio intersticial (5 pts)")
			}
			Spacer(Modifier.height(12.dp))
			if (msg.isNotEmpty()) Text(msg, color = Color.White)
			Spacer(Modifier.height(24.dp))
			TextButton(onClick = onBack) { Text("Voltar") }
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawScreen(repository: PointsRepository, userRepository: UserRepository, onBack: () -> Unit) {
	val scope = rememberCoroutineScope()
	val balance by repository.balanceState.collectAsState()
	var value by remember { mutableStateOf(POINTS_PER_REAL.toString()) }
	var info by remember { mutableStateOf("") }

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(Color(0xFF0F1115)),
		contentAlignment = Alignment.Center
	) {
		Card(modifier = Modifier.padding(16.dp)) {
			Column(Modifier.padding(16.dp)) {
				Text("Saque via Pix", fontWeight = FontWeight.Bold)
				Spacer(Modifier.height(8.dp))
				OutlinedTextField(value = value, onValueChange = { value = it.filter { c -> c.isDigit() } }, label = { Text("Valor em pontos (mínimo 1000)") })
				Spacer(Modifier.height(8.dp))
				Text("1000 pontos = R$ 1,00")
				Text("Pagamento automático em até 24h além de um sistema de pagamentos automáticos 100 % Reais")
				Spacer(Modifier.height(16.dp))
				Button(onClick = {
					scope.launch {
						try {
							val user = userRepository.userState.value ?: return@launch
							val pts = value.toLongOrNull() ?: return@launch
							val tx = repository.withdraw(user.id, pts)
							info = "Solicitado saque de R$ "+String.format(Locale.getDefault(), "%.2f", tx.valueBRL)
						} catch (e: Exception) { info = e.message ?: "Erro" }
					}
				}, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF18C088))) {
					Text("Confirmar Saque via Pix", color = Color.Black)
				}
				if (info.isNotEmpty()) Text(info)
				Spacer(Modifier.height(8.dp))
				TextButton(onClick = onBack) { Text("Voltar") }
			}
		}
	}
}

@Composable
fun HistoryScreen(repository: TransactionRepository, onBack: () -> Unit) {
	val scope = rememberCoroutineScope()
	val txs by repository.transactionsState.collectAsState()

	LaunchedEffect(Unit) { scope.launch { repository.loadTransactions("any") } }

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(Color(0xFF0F1115))
	) {
		Column(Modifier.fillMaxSize()) {
			TopAppBar(title = { Text("Histórico de Pagamentos") })
			LazyColumn(Modifier.fillMaxSize()) {
				items(txs) { tx ->
					ListItem(
						headlineContent = {
							Text(
								text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(tx.dateMillis))
							)
						},
						supportingContent = { Text("Status: "+tx.status.name) },
						overlineContent = { Text("R$ "+String.format(Locale.getDefault(), "%.2f", tx.valueBRL)) }
					)
					Divider()
				}
			}
			TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp)) { Text("Voltar") }
		}
	}
}