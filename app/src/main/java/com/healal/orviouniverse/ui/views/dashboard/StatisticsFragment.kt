package com.healal.orviouniverse.ui.views.dashboard

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.healal.orviouniverse.databinding.FragmentStatisticsBinding
import androidx.core.graphics.toColorInt

class StatisticsFragment : Fragment() {

    private var _binding: FragmentStatisticsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatisticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupLineChart()
        setupBarChart()
        setupPieChart()
        setupHorizontalBarChart()
    }

    private fun setupToolbar() {
        binding.btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupLineChart() {
        val entries = listOf(
            Entry(0f, 2f), Entry(1f, 4f), Entry(2f, 3f),
            Entry(3f, 6f), Entry(4f, 5f), Entry(5f, 8f), Entry(6f, 7f)
        )

        val dataSet = LineDataSet(entries, "Weekly Activity").apply {
            color = "#5851DB".toColorInt()
            setCircleColor("#5851DB".toColorInt())
            lineWidth = 3f
            circleRadius = 5f
            setDrawCircleHole(true)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillColor = "#5851DB".toColorInt()
            fillAlpha = 40
            valueTextSize = 10f
        }

        binding.lineChart.apply {
            data = LineData(dataSet)
            description.isEnabled = false
            xAxis.valueFormatter = IndexAxisValueFormatter(listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"))
            xAxis.position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
            axisRight.isEnabled = false
            animateY(1200, Easing.EaseInOutQuad)
            invalidate()
        }
    }

    private fun setupBarChart() {
        val entries = listOf(
            BarEntry(0f, 60f), BarEntry(1f, 85f),
            BarEntry(2f, 40f), BarEntry(3f, 95f), BarEntry(4f, 70f)
        )

        val dataSet = BarDataSet(entries, "Success Rate").apply {
            colors = listOf("#5851DB".toColorInt(), "#FF7043".toColorInt())
            valueTextColor = "#2E3A59".toColorInt()
            valueTextSize = 10f
        }

        binding.barChart.apply {
            data = BarData(dataSet).apply { barWidth = 0.6f }
            description.isEnabled = false
            setFitBars(true)
            animateY(1000)
            invalidate()
        }
    }

    private fun setupPieChart() {
        val entries = listOf(
            PieEntry(35f, "Study"),
            PieEntry(25f, "Workout"),
            PieEntry(20f, "Health"),
            PieEntry(20f, "Others")
        )

        val dataSet = PieDataSet(entries, "").apply {
            colors = listOf(
                "#5851DB".toColorInt(),
                "#FF7043".toColorInt(),
                "#4CAF50".toColorInt(),
                "#FFC107".toColorInt()
            )
            sliceSpace = 4f
            valueTextColor = Color.WHITE
            valueTextSize = 12f
        }

        binding.pieChart.apply {
            data = PieData(dataSet)
            description.isEnabled = false
            isDrawHoleEnabled = true
            setHoleColor(Color.TRANSPARENT)
            centerText = "Category"
            setCenterTextSize(14f)
            animateY(1400, Easing.EaseInOutQuad)
            invalidate()
        }
    }

    private fun setupHorizontalBarChart() {
        val entries = listOf(
            BarEntry(0f, 45f), BarEntry(1f, 75f), BarEntry(2f, 90f)
        )

        val dataSet = BarDataSet(entries, "Monthly Growth").apply {
            color = "#5851DB".toColorInt()
            valueTextSize = 10f
        }

        binding.horizontalBarChart.apply {
            data = BarData(dataSet)
            description.isEnabled = false
            xAxis.valueFormatter = IndexAxisValueFormatter(listOf("Jan", "Feb", "Mar"))
            xAxis.position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
            animateX(1000)
            invalidate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}