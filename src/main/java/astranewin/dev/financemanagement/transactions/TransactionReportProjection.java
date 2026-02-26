package astranewin.dev.financemanagement.transactions;

import java.math.BigDecimal;

public interface TransactionReportProjection{
    TransactionType getType();
    BigDecimal getTotalAmount();
}
