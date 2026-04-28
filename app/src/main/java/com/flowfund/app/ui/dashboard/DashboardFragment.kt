package com.flowfund.app.ui.dashboard

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.flowfund.app.R
import com.flowfund.app.databinding.FragmentDashboardBinding
import com.flowfund.app.ui.MainActivity
import com.flowfund.app.utils.DateUtils
import com.flowfund.app.utils.ViewModelFactory
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.PercentFormatter
import java.text.NumberFormat
import java.util.*

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: DashboardViewModel
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "ZA"))

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setHasOptionsMenu(true)

        viewModel = ViewModelProvider(this, ViewModelFactory(requireContext()))[DashboardViewModel::class.java]

        setupChart()
        observeData()

        binding.btnPickMonth.setOnClickListener { showMonthPicker() }
        binding.btnLogout.setOnClickListener { (activity as? MainActivity)?.logout() }
    }

    private fun setupChart() {
        binding.pieChart.apply {
            description.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 58f
            setUsePercentValues(true)
            legend.isEnabled = true
            setEntryLabelColor(Color.BLACK)
        }
    }

    private fun observeData() {
        viewModel.dashboardData.observe(viewLifecycleOwner) { data ->
            binding.tvBalance.text = currencyFormat.format(data.balance)
            binding.tvIncome.text = currencyFormat.format(data.totalIncome)
            binding.tvExpenses.text = currencyFormat.format(data.totalExpenses)

            val colors = listOf(
                Color.parseColor("#6200EE"), Color.parseColor("#03DAC5"),
                Color.parseColor("#FF5722"), Color.parseColor("#4CAF50"),
                Color.parseColor("#2196F3"), Color.parseColor("#FF9800"),
                Color.parseColor("#9C27B0"), Color.parseColor("#F44336")
            )

            if (data.categoryBreakdown.isEmpty()) {
                binding.pieChart.visibility = View.GONE
                binding.tvNoCategoryData.visibility = View.VISIBLE
            } else {
                binding.pieChart.visibility = View.VISIBLE
                binding.tvNoCategoryData.visibility = View.GONE
                val entries = data.categoryBreakdown.mapIndexed { i, (name, amount) ->
                    PieEntry(amount.toFloat(), name)
                }
                val dataSet = PieDataSet(entries, "Expenses by Category").apply {
                    this.colors = colors.take(entries.size)
                    sliceSpace = 2f
                    valueFormatter = PercentFormatter(binding.pieChart)
                    valueTextSize = 11f
                }
                binding.pieChart.data = PieData(dataSet)
                binding.pieChart.invalidate()
            }
        }
    }

    private fun showMonthPicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, year, month, _ ->
            viewModel.setMonthYear(month + 1, year)
            binding.tvMonthYear.text = String.format("%02d / %d", month + 1, year)
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), 1).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
