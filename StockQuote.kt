package com.example.stockmonitor.data.model

import com.google.gson.annotations.SerializedName

data class StockQuoteResponse(
    @SerializedName("Global Quote") val globalQuote: GlobalQuote?
)

data class GlobalQuote(
    @SerializedName("01. symbol") val symbol: String = "",
    @SerializedName("02. open") val open: String = "0",
    @SerializedName("03. high") val high: String = "0",
    @SerializedName("04. low") val low: String = "0",
    @SerializedName("05. price") val price: String = "0",
    @SerializedName("06. volume") val volume: String = "0",
    @SerializedName("08. previous close") val previousClose: String = "0",
    @SerializedName("09. change") val change: String = "0",
    @SerializedName("10. change percent") val changePercent: String = "0%"
)

// Modelo de domínio simplificado
data class StockQuote(
    val symbol: String,
    val price: Double,
    val change: Double,
    val changePercent: Double,
    val open: Double,
    val high: Double,
    val low: Double,
    val previousClose: Double,
    val volume: Long
)

// Item para o gráfico
data class PricePoint(val time: String, val price: Double)