package astranewin.dev.financemanagement.reports;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ReportCategorySummaryResponse {
    private String categoryName;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
}
