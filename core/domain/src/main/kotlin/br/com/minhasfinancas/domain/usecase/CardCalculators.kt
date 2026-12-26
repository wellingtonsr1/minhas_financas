package br.com.minhasfinancas.domain.usecase

import java.time.LocalDate
import java.time.YearMonth

object CardInstallmentCalculator {
    /**
     * Divide [totalAmountCents] em [installmentsCount] parcelas, alocando os centavos
     * restantes na primeira parcela para garantir soma exata.
     */
    fun split(totalAmountCents: Long, installmentsCount: Int): List<Long> {
        require(totalAmountCents > 0) { "O valor total deve ser maior que zero." }
        require(installmentsCount >= 1) { "A quantidade de parcelas deve ser pelo menos 1." }
        val base = totalAmountCents / installmentsCount
        val remainder = totalAmountCents % installmentsCount
        return List(installmentsCount) { index ->
            if (index == 0) base + remainder else base
        }
    }
}

object CardInvoiceCycle {
    /**
     * Determina o YearMonth da fatura para uma compra em [purchaseDate] dado o [closingDay].
     * Compras realizadas após o dia de fechamento entram no ciclo do mês seguinte.
     */
    fun invoiceYearMonth(purchaseDate: LocalDate, closingDay: Int): YearMonth {
        val currentYm = YearMonth.from(purchaseDate)
        val effectiveClosing = closingDay.coerceIn(1, currentYm.lengthOfMonth())
        return if (purchaseDate.dayOfMonth > effectiveClosing) {
            currentYm.plusMonths(1)
        } else {
            currentYm
        }
    }

    fun closingDateFor(ym: YearMonth, closingDay: Int): LocalDate =
        ym.atDay(closingDay.coerceIn(1, ym.lengthOfMonth()))

    fun dueDateFor(ym: YearMonth, closingDay: Int, dueDay: Int): LocalDate {
        val dueYm = if (dueDay <= closingDay) ym.plusMonths(1) else ym
        return dueYm.atDay(dueDay.coerceIn(1, dueYm.lengthOfMonth()))
    }
}
