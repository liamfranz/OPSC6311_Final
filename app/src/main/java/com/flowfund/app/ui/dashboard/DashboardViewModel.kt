package com.flowfund.app.ui.dashboard

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flowfund.app.data.repository.FlowFundRepository
import com.flowfund.app.utils.DateUtils
import kotlinx.coroutines.launch

data class DashboardData(
    val totalIncome: Double,
    val totalExpenses: Double,
    val balance: Double,
    val categoryBreakdown: List<Pair<String, Double>>
)

class DashboardViewModel(
    private val repo: FlowFundRepository,
    private val userId: Long
) : ViewModel() {

    val dashboardData = MutableLiveData<DashboardData>()
    private var selectedMonth = DateUtils.currentMonth()
    private var selectedYear = DateUtils.currentYear()

    init { loadData() }

    fun setMonthYear(month: Int, year: Int) {
        selectedMonth = month
        selectedYear = year
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            val from = DateUtils.startOfMonth(selectedMonth, selectedYear)
            val to = DateUtils.endOfMonth(selectedMonth, selectedYear)

            val income = repo.totalIncome(userId, from, to)
            val expenses = repo.totalExpenses(userId, from, to)
            val byCat = repo.expenseByCategory(userId, from, to)

            val breakdown = byCat.map { ct ->
                val cat = if (ct.categoryId != null) repo.getCategoryById(ct.categoryId) else null
                (cat?.name ?: "Uncategorised") to ct.total
            }

            dashboardData.postValue(
                DashboardData(income, expenses, income - expenses, breakdown)
            )
        }
    }
}
