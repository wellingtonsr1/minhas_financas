package br.com.minhasfinancas.cards.navigation

object CardsRoutes {
    const val LIST = "cards"
    const val NEW = "cards/new"
    const val EDIT = "cards/edit/{cardId}"
    const val DETAIL = "cards/detail/{cardId}"
    const val PURCHASE_NEW = "cards/{cardId}/purchase/new"
    const val INVOICE_DETAIL = "cards/invoice/{invoiceId}"

    fun edit(cardId: Long): String = "cards/edit/$cardId"
    fun detail(cardId: Long): String = "cards/detail/$cardId"
    fun purchaseNew(cardId: Long): String = "cards/$cardId/purchase/new"
    fun invoiceDetail(invoiceId: Long): String = "cards/invoice/$invoiceId"
}
