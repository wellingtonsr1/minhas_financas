package br.com.minhasfinancas.accounts.navigation

object AccountsRoutes {
    const val LIST = "contas"
    const val NEW = "contas/nova"
    const val DETAIL = "contas/{id}"
    const val EDIT = "contas/{id}/editar"
    const val HISTORY = "contas/{id}/historico"
    const val TRANSFER = "contas/{id}/transferir"
    const val ARG_ID = "id"

    fun detail(id: Long) = "contas/$id"
    fun edit(id: Long) = "contas/$id/editar"
    fun history(id: Long) = "contas/$id/historico"
    fun transfer(id: Long) = "contas/$id/transferir"
}
