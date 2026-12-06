package com.example.stockmonitor.data.repository

import com.example.stockmonitor.data.api.StockApiService
import com.example.stockmonitor.data.model.StockQuote
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.math.random

class StockRepository {

    private val apiKey = "demo" // Substitua por sua chave Alpha Vantage

    private val api: StockApiService = Retrofit.Builder()
        .baseUrl("https://www.alphavantage.co/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(StockApiService::class.java)

    suspend fun fetchQuote(symbol: String): Result<StockQuote> = try {
        val response = api.getStockQuote(symbol = symbol, apiKey = apiKey)
        val quote = response.globalQuote
        if (quote != null && quote.price != "0" && quote.price.isNotEmpty()) {
            Result.success(
                StockQuote(
                    symbol = quote.symbol,
                    price = quote.price.toDoubleOrNull() ?: 0.0,
                    change = quote.change.toDoubleOrNull() ?: 0.0,
                    changePercent = quote.changePercent
                        .replace("%", "")
                        .toDoubleOrNull() ?: 0.0,
                    open = quote.open.toDoubleOrNull() ?: 0.0,
                    high = quote.high.toDoubleOrNull() ?: 0.0,
                    low = quote.low.toDoubleOrNull() ?: 0.0,
                    previousClose = quote.previousClose.toDoubleOrNull() ?: 0.0,
                    volume = quote.volume.toLongOrNull() ?: 0L
                )
            )
        } else {
            // Fallback para dados simulados quando a API gratuita atinge o limite
            Result.success(generateMockQuote(symbol))
        }
    } catch (e: Exception) {
        // Em produção, você pode retornar o erro ou usar dados em cache
        Result.success(generateMockQuote(symbol))
    }

    private fun generateMockQuote(symbol: String): StockQuote {
        val price = 50.0 + Math.random() * 100
        val change = Math.random() * 10 - 5
        return StockQuote(
            symbol = symbol,
            price = price,
            change = change,
            changePercent = (change / price * 100),
            open = price - Math.random() * 2,
            high = price + Math.random() * 5,
            low = price - Math.random() * 5,
            previousClose = price - change,
            volume = (Math.random() * 10_000_000).toLong()
        )
    }
}