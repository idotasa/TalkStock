package com.idz.talkstock.features.stockdetails

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.idz.talkstock.R
import com.idz.talkstock.data.repository.StockDetailsRepository

class StockDetailsBottomSheet : BottomSheetDialogFragment(R.layout.bottom_sheet_stock_details) {

    companion object {
        fun newInstance(
            symbol: String,
            company: String,
            isInWatchlist: Boolean,
            priceText: String,
            changeText: String,
            percentText: String,
            isUp: Boolean
        ) = StockDetailsBottomSheet().apply {
            arguments = Bundle().apply {
                putString("symbol", symbol)
                putString("company", company)
                putBoolean("inWatchlist", isInWatchlist)
                putString("priceText", priceText)
                putString("changeText", changeText)
                putString("percentText", percentText)
                putBoolean("isUp", isUp)
            }
        }
    }

    private val vm: StockDetailsViewModel by viewModels()

    private var currentRange = StockDetailsRepository.Range.D1
    private var inWatchlist = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val symbol = requireArguments().getString("symbol").orEmpty()
        val company = requireArguments().getString("company").orEmpty()
        inWatchlist = requireArguments().getBoolean("inWatchlist", false)

        val initialPriceText = requireArguments().getString("priceText").orEmpty()
        val initialChangeText = requireArguments().getString("changeText").orEmpty()
        val initialPercentText = requireArguments().getString("percentText").orEmpty()
        val initialIsUp = requireArguments().getBoolean("isUp", true)

        val tvSymbol = view.findViewById<TextView>(R.id.tvSymbol)
        val tvCompany = view.findViewById<TextView>(R.id.tvCompany)
        val tvPrice = view.findViewById<TextView>(R.id.tvPrice)
        val tvChange = view.findViewById<TextView>(R.id.tvChange)
        val btnToggle = view.findViewById<Button>(R.id.btnToggleWatchlist)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroup)
        val chart = view.findViewById<LineChart>(R.id.lineChart)

        tvSymbol.text = symbol
        tvCompany.text = company

        // show existing data immediately
        tvPrice.text = if (initialPriceText.isBlank()) "--" else initialPriceText
        tvChange.text = buildChangeText(initialChangeText, initialPercentText)
        tvChange.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (initialIsUp) R.color.stock_up else R.color.stock_down
            )
        )

        fun updateBtn() {
            btnToggle.text = if (inWatchlist) "Remove" else "Add"
        }
        updateBtn()

        setupChart(chart)

        view.findViewById<Chip>(R.id.chip1D).isChecked = true

        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val id = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            Log.d("StockDetails", "range changed to $currentRange")
            currentRange = when (id) {
                R.id.chip1W -> StockDetailsRepository.Range.W1
                R.id.chip1M -> StockDetailsRepository.Range.M1
                R.id.chip3M -> StockDetailsRepository.Range.M3
                R.id.chip1Y -> StockDetailsRepository.Range.Y1
                else -> StockDetailsRepository.Range.D1
            }
            vm.load(
                symbol = symbol,
                range = currentRange,
                fallbackPriceText = initialPriceText,
                fallbackChangeText = initialChangeText,
                fallbackPercentText = initialPercentText,
                fallbackIsUp = initialIsUp
            )
        }

        btnToggle.setOnClickListener {
            vm.toggleWatchlist(symbol, company, inWatchlist)
            inWatchlist = !inWatchlist
            updateBtn()
        }

        vm.quoteText.observe(viewLifecycleOwner) { q ->
            tvPrice.text = q.price?.let { "$" + String.format("%.2f", it) } ?: tvPrice.text

            if (q.changeText != "--") {
                tvChange.text = buildChangeText(q.changeText, q.percentText)
                val colorRes = if (q.isUp) R.color.stock_up else R.color.stock_down
                tvChange.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
            }
        }

        vm.chart.observe(viewLifecycleOwner) { data ->
            val isUpNow = tvChange.text.toString().trim().startsWith("+")
            renderChart(chart, data.prices, isUpNow)
        }

        vm.load(
            symbol = symbol,
            range = currentRange,
            fallbackPriceText = initialPriceText,
            fallbackChangeText = initialChangeText,
            fallbackPercentText = initialPercentText,
            fallbackIsUp = initialIsUp
        )
    }

    private fun buildChangeText(changeText: String, percentText: String): String {
        return if (changeText.isBlank() || changeText == "--") {
            "--"
        } else if (percentText.isBlank()) {
            changeText
        } else {
            "$changeText ($percentText)"
        }
    }

    private fun setupChart(chart: LineChart) {
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.axisRight.isEnabled = false
        chart.xAxis.isEnabled = false
        chart.axisLeft.textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
        chart.setTouchEnabled(true)
        chart.setPinchZoom(true)
        chart.setNoDataText("No chart data available")
    }

    private fun renderChart(chart: LineChart, prices: List<Double>, isUp: Boolean) {
        if (prices.isEmpty()) {
            chart.clear()
            chart.setNoDataText("No chart data available")
            chart.invalidate()
            return
        }

        val entries = prices.mapIndexed { index, price ->
            Entry(index.toFloat(), price.toFloat())
        }

        val chartColor = if (isUp) {
            ContextCompat.getColor(requireContext(), R.color.stock_up)
        } else {
            ContextCompat.getColor(requireContext(), R.color.stock_down)
        }

        val dataSet = LineDataSet(entries, "").apply {
            setDrawCircles(false)
            setDrawValues(false)
            lineWidth = 2.5f
            color = chartColor
            setDrawFilled(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        chart.data = LineData(dataSet)
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.axisRight.isEnabled = false
        chart.xAxis.isEnabled = false
        chart.axisLeft.textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
        chart.setTouchEnabled(true)
        chart.setPinchZoom(false)
        chart.invalidate()
    }
}