package astranewin.dev.financemanagement.transactions;

import java.math.BigDecimal;
import java.math.BigInteger;

public interface TransactionReportCategoryProjection {
    String getCategoryName();
    BigDecimal getTotalAmount();
    TransactionType getType();
}
