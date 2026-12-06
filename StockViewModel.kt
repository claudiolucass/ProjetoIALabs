package com.example.stockmonitor.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockmonitor.data.model.PricePoint
import com.example.stockmonitor.data.model.StockQuote
import com.example.stockmonitor.data.repository.StockRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class StockUiState(
    val inputSymbol: String = "PETR4.SA",
    val currentQuote: StockQuote? = null,
    val priceHistory: List<PricePoint> = emptyList(),
    val watchlist: List<String> = listOf("PETR4.SA", "VALE3.SA", "ITUB4.SA", "BBDC4.SA"),
    val isLoading: Boolean = false,
    val error: String? = null,
    val lastUpdate: String? = null
)

class StockViewModel : ViewModel() {

    private val repository = StockRepository()

    private val _uiState = MutableStateFlow(StockUiState())
    val uiState: StateFlow<StockUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        refreshQuote(_uiState.value.inputSymbol)
        startAutoRefresh()
    }

    fun onSymbolChange(value: String) {
        _uiState.update { it.copy(inputSymbol = value.uppercase()) }
    }

    fun refreshQuote(symbol: String = _uiState.value.inputSymbol) {
        if (symbol.isBlank()) {
            _uiState.update { it.copy(error = "Digite um símbolo válido") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            repository.fetchQuote(symbol)
                .onSuccess { quote ->
                    val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                    val newHistory = (_uiState.value.priceHistory + PricePoint(now, quote.price))
                        .takeLast(10)

                    _uiState.update { state ->
                        state.copy(
                            currentQuote = quote,
                            priceHistory = newHistory,
                            isLoading = false,
                            error = null,
                            lastUpdate = now,
                            watchlist = if (symbol !in state.watchlist)
                                state.watchlist + symbol else state.watchlist
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, error = err.message ?: "Erro ao buscar dados")
                    }
                }
        }
    }

    fun selectFromWatchlist(symbol: String) {
        _uiState.update { it.copy(inputSymbol = symbol, priceHistory = emptyList()) }
        refreshQuote(symbol)
    }

    fun addToWatchlist() {
        val symbol = _uiState.value.inputSymbol
        if (symbol.isNotBlank() && symbol !in _uiState.value.watchlist) {
            _uiState.update { it.copy(watchlist = it.watchlist + symbol) }
        }
    }

    fun removeFromWatchlist(symbol: String) {
        val newList = _uiState.value.watchlist - symbol
        _uiState.update { state ->
            if (symbol == state.currentQuote?.symbol && newList.isNotEmpty()) {
                state.copy(watchlist = newList, inputSymbol = newList.first())
            } else {
                state.copy(watchlist = newList)
            }
        }
    }

    private fun startAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            while (true) {
                delay(30_000) // Atualização a cada 30 segundos
                val symbol = _uiState.value.currentQuote?.symbol ?: _uiState.value.inputSymbol
                if (symbol.isNotBlank()) {
                    // Refresh silencioso (sem loading explícito)
                    repository.fetchQuote(symbol).onSuccess { quote ->
                        val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                        val newHistory = (_uiState.value.priceHistory + PricePoint(now, quote.price))
                            .takeLast(10)
                        _uiState.update {
                            it.copy(
                                currentQuote = quote,
                                priceHistory = newHistory,
                                lastUpdate = now
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        refreshJob?.cancel()
    }
}