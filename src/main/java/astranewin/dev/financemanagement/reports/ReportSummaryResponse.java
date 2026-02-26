package astranewin.dev.financemanagement.reports;

import java.math.BigDecimal;

public record ReportSummaryResponse(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance
) {
}
