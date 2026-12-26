package br.com.minhasfinancas.transactions.navigation

object TransactionsRoutes {
    const val LIST = "movimentacoes"
    const val NEW = "transactions/new"
    const val EDIT = "transactions/edit/{transactionId}"
    const val DETAIL = "transactions/detail/{transactionId}"
    const val DUPLICATE = "transactions/duplicate/{duplicateFromId}"
    const val TRANSFER_DETAIL = "transfers/detail/{transferId}"

    fun edit(transactionId: Long): String = "transactions/edit/$transactionId"
    fun detail(transactionId: Long): String = "transactions/detail/$transactionId"
    fun duplicate(duplicateFromId: Long): String = "transactions/duplicate/$duplicateFromId"
    fun transferDetail(transferId: Long): String = "transfers/detail/$transferId"
}
