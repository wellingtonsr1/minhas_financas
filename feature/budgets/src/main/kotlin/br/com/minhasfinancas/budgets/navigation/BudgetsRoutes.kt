package br.com.minhasfinancas.budgets.navigation

object BudgetsRoutes {
    const val LIST = "budgets/list"
    const val NEW = "budgets/new"
    const val COMPARISON = "budgets/comparison"
    const val CAPACITY = "budgets/capacity"
    fun detail(id: Long) = "budgets/detail/$id"
    fun edit(id: Long) = "budgets/edit/$id"
}