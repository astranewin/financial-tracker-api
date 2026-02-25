package astranewin.dev.financemanagement.transactions;

import astranewin.dev.financemanagement.categories.CategoryResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
    Long id,
    BigDecimal amount,
    TransactionType type,
    String description,
    LocalDateTime time,
    CategoryResponse category
){
}
