package astranewin.dev.financemanagement.transactions;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionSearchFilter(
        LocalDateTime fromDate,
        LocalDateTime toDate,
        Long userId,
        Long categoryId,
        TransactionType type,
        BigDecimal fromAmount,
        BigDecimal toAmount
) {
}
