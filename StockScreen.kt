package com.example.stockmonitor.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockmonitor.data.model.PricePoint
import com.example.stockmonitor.data.model.StockQuote
import com.example.stockmonitor.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(viewModel: StockViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Monitor de Ativos", fontWeight = FontWeight.Bold)
                        Text(
                            "Acompanhe preços da bolsa",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { SearchSection(state, viewModel) }

            state.error?.let { error ->
                item { ErrorCard(error) }
            }

            state.currentQuote?.let { quote ->
                item { QuoteSection(quote, state.priceHistory, state.lastUpdate) }
            }

            item { WatchlistSection(state, viewModel) }

            item { InfoSection() }
        }
    }
}

@Composable
private fun SearchSection(state: StockUiState, viewModel: StockViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Consultar Ativo",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = state.inputSymbol,
                    onValueChange = viewModel::onSymbolChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ex: PETR4.SA, VALE3.SA") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters
                    )
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.refreshQuote() },
                    modifier = Modifier.height(56.dp),
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Search, contentDescription = "Buscar")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { viewModel.addToWatchlist() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Adicionar à Watchlist")
            }
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            message,
            modifier = Modifier.padding(16.dp),
            color = Color(0xFFD32F2F)
        )
    }
}

@Composable
private fun QuoteSection(quote: StockQuote, history: List<PricePoint>, lastUpdate: String?) {
    val isPositive = quote.change >= 0
    val trendColor = if (isPositive) Color(0xFF4CAF50) else Color(0xFFF44336)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        quote.symbol,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        Formatters.currency(quote.price),
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .background(trendColor, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        "${Formatters.signedCurrency(quote.change)} (${Formatters.percent(quote.changePercent)})",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            lastUpdate?.let {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Última atualização: $it",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            if (history.size > 1) {
                Spacer(Modifier.height(16.dp))
                Text("Variação Recente", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                PriceChart(
                    data = history.map { it.price.toFloat() },
                    color = trendColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "Detalhes do Ativo",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            DetailRow("Abertura", Formatters.currency(quote.open))
            DetailRow("Fechamento Anterior", Formatters.currency(quote.previousClose))
            DetailRow("Alta do Dia", Formatters.currency(quote.high))
            DetailRow("Baixa do Dia", Formatters.currency(quote.low))
            DetailRow("Volume", Formatters.number(quote.volume))
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PriceChart(data: List<Float>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (data.size < 2) return@Canvas
        val min = data.minOrNull() ?: 0f
        val max = data.maxOrNull() ?: 1f
        val range = (max - min).takeIf { it > 0 } ?: 1f
        val stepX = size.width / (data.size - 1)

        val path = Path()
        data.forEachIndexed { index, value ->
            val x = index * stepX
            val y = size.height - ((value - min) / range) * size.height
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )

        // Pontos
        data.forEachIndexed { index, value ->
            val x = index * stepX
            val y = size.height - ((value - min) / range) * size.height
            drawCircle(color = color, radius = 6f, center = Offset(x, y))
        }
    }
}

@Composable
private fun WatchlistSection(state: StockUiState, viewModel: StockViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Minha Watchlist",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))

            if (state.watchlist.isEmpty()) {
                Text("Nenhum ativo na watchlist", color = Color.Gray)
            } else {
                state.watchlist.forEach { item ->
                    val isSelected = item == state.currentQuote?.symbol
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { viewModel.selectFromWatchlist(item) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            else Color(0xFFF9F9F9)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    "Toque para detalhes",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                            IconButton(onClick = { viewModel.removeFromWatchlist(item) }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remover",
                                    tint = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8EAF6))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Como usar:",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            listOf(
                "Digite o símbolo do ativo (ex: PETR4.SA)",
                "Toque no ícone de busca para consultar",
                "Adicione ativos à watchlist para acompanhar",
                "Preços são atualizados automaticamente a cada 30s"
            ).forEach {
                Text("• $it", fontSize = 14.sp, modifier = Modifier.padding(vertical = 2.dp))
            }
        }
    }
}
