package com.idz.talkstock.data.repository

import android.util.Log
import com.idz.talkstock.data.networking.FinnhubCandleDto
import com.idz.talkstock.data.networking.FinnhubQuoteDto
import com.idz.talkstock.data.networking.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class StockDetailsRepository {

    suspend fun loadQuote(symbol: String): FinnhubQuoteDto =
        withContext(Dispatchers.IO) {
            val res = NetworkClient.finnhubClient.finnhubQuote(symbol)
            Log.d("StockDetails", "quote $symbol => c=${res.c} d=${res.d} dp=${res.dp}")
            res
        }

    suspend fun loadCandles(symbol: String, range: Range): FinnhubCandleDto {
        val nowMs = System.currentTimeMillis()
        val to = TimeUnit.MILLISECONDS.toSeconds(nowMs)

        val (fromSeconds, resolution) = when (range) {
            Range.D1 -> TimeUnit.MILLISECONDS.toSeconds(nowMs - TimeUnit.DAYS.toMillis(1)) to "15"
            Range.W1 -> TimeUnit.MILLISECONDS.toSeconds(nowMs - TimeUnit.DAYS.toMillis(7)) to "60"
            Range.M1 -> TimeUnit.MILLISECONDS.toSeconds(nowMs - TimeUnit.DAYS.toMillis(30)) to "D"
            Range.M3 -> TimeUnit.MILLISECONDS.toSeconds(nowMs - TimeUnit.DAYS.toMillis(90)) to "D"
            Range.Y1 -> TimeUnit.MILLISECONDS.toSeconds(nowMs - TimeUnit.DAYS.toMillis(365)) to "W"
        }

        return withContext(Dispatchers.IO) {
            try {
                val res = NetworkClient.finnhubClient.finnhubCandles(
                    symbol = symbol,
                    resolution = resolution,
                    from = fromSeconds,
                    to = to
                )

                Log.d(
                    "StockDetails",
                    "candles $symbol range=$range resolution=$resolution status=${res.s} points=${res.c?.size ?: 0}"
                )

                if (res.s != "ok" || res.c.isNullOrEmpty()) {
                    FinnhubCandleDto(
                        c = emptyList(),
                        t = emptyList(),
                        s = res.s ?: "no_data"
                    )
                } else {
                    res
                }
            } catch (e: Exception) {
                Log.e("StockDetails", "loadCandles failed for $symbol", e)
                FinnhubCandleDto(
                    c = emptyList(),
                    t = emptyList(),
                    s = "error"
                )
            }
        }
    }

    enum class Range { D1, W1, M1, M3, Y1 }
}