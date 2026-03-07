package com.idz.talkstock.features.stockdetails

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.idz.talkstock.data.repository.StockDetailsRepository
import com.idz.talkstock.data.repository.WatchlistRepository
import kotlinx.coroutines.launch
import kotlin.math.sin

class StockDetailsViewModel(
    private val repo: StockDetailsRepository = StockDetailsRepository(),
    private val watchlistRepo: WatchlistRepository = WatchlistRepository()
) : ViewModel() {

    private val _quoteText = MutableLiveData<QuoteUi>()
    val quoteText: LiveData<QuoteUi> = _quoteText

    private val _chart = MutableLiveData<ChartUi>()
    val chart: LiveData<ChartUi> = _chart

    fun load(
        symbol: String,
        range: StockDetailsRepository.Range,
        fallbackPriceText: String,
        fallbackChangeText: String,
        fallbackPercentText: String,
        fallbackIsUp: Boolean
    ) {
        viewModelScope.launch {
            var finalPrice: Double? = fallbackPriceText.removePrefix("$").toDoubleOrNull()
            var finalChangeText = fallbackChangeText
            var finalPercentText = fallbackPercentText
            var finalIsUp = fallbackIsUp

            try {
                val q = repo.loadQuote(symbol)
                val change = q.d ?: 0.0
                val pct = q.dp ?: 0.0
                finalPrice = q.c ?: finalPrice
                finalChangeText = String.format("%+.2f", change)
                finalPercentText = String.format("%+.2f%%", pct)
                finalIsUp = change >= 0
            } catch (_: Exception) {
            }

            _quoteText.value = QuoteUi(
                price = finalPrice,
                changeText = finalChangeText,
                percentText = finalPercentText,
                isUp = finalIsUp
            )

            val points = generateFakeChart(
                currentPrice = finalPrice ?: 100.0,
                isUp = finalIsUp,
                range = range
            )
            _chart.value = ChartUi(points)
        }
    }

    fun toggleWatchlist(symbol: String, companyName: String, isInWatchlist: Boolean) {
        viewModelScope.launch {
            try {
                if (isInWatchlist) {
                    watchlistRepo.removeFromWatchlist(symbol)
                } else {
                    watchlistRepo.addToWatchlist(symbol, companyName)
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun generateFakeChart(
        currentPrice: Double,
        isUp: Boolean,
        range: StockDetailsRepository.Range
    ): List<Double> {
        val count = when (range) {
            StockDetailsRepository.Range.D1 -> 24
            StockDetailsRepository.Range.W1 -> 20
            StockDetailsRepository.Range.M1 -> 22
            StockDetailsRepository.Range.M3 -> 24
            StockDetailsRepository.Range.Y1 -> 30
        }

        val trend = when (range) {
            StockDetailsRepository.Range.D1 -> currentPrice * 0.01
            StockDetailsRepository.Range.W1 -> currentPrice * 0.02
            StockDetailsRepository.Range.M1 -> currentPrice * 0.04
            StockDetailsRepository.Range.M3 -> currentPrice * 0.07
            StockDetailsRepository.Range.Y1 -> currentPrice * 0.12
        }

        val direction = if (isUp) 1 else -1
        val start = currentPrice - (trend * direction)

        return List(count) { i ->
            val progress = i.toDouble() / (count - 1).coerceAtLeast(1)
            val base = start + (currentPrice - start) * progress
            val wave = sin(i * 0.55) * (currentPrice * 0.008)
            base + wave
        }
    }

    data class QuoteUi(
        val price: Double?,
        val changeText: String,
        val percentText: String,
        val isUp: Boolean
    )

    data class ChartUi(val prices: List<Double>)
}