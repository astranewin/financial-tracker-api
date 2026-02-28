package astranewin.dev.financemanagement.transactions;

import java.math.BigDecimal;

public interface TransactionReportCategoryProjection {
    String getCategoryName();
    BigDecimal getTotalAmount();
    TransactionType getType();
}
