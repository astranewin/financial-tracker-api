package astranewin.dev.financemanagement.transactions;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionSpecifications {
    public static Specification<TransactionEntity> hasFromDate(LocalDateTime fromDate){
        return ((root, query, cb) ->
                fromDate == null ? null : cb.greaterThanOrEqualTo(root.get("time"), fromDate));
    }

    public static Specification<TransactionEntity> hasToDate(LocalDateTime toDate) {
        return ((root, query, cb) ->
                toDate == null ? null : cb.lessThanOrEqualTo(root.get("time"), toDate));
    }

    public static Specification<TransactionEntity> hasUserId(Long userId) {
        return ((root, query, cb) ->
                userId == null ? null : cb.equal(root.get("user").get("id"), userId));
    }

    public static Specification<TransactionEntity> hasCategoryId(Long categoryId) {
        return ((root, query, cb) ->
                categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId));
    }

    public static Specification<TransactionEntity> hasType(TransactionType type) {
        return ((root, query, cb) ->
                type == null ? null : cb.equal(root.get("type"), type));
    }

    public static Specification<TransactionEntity> hasFromAmount(BigDecimal fromAmount){
        return ((root, query, cb) ->
                fromAmount == null ? null : cb.greaterThanOrEqualTo(root.get("amount"), fromAmount));
    }

    public static Specification<TransactionEntity> hasToAmount(BigDecimal toAmount) {
        return ((root, query, cb) ->
                toAmount == null ? null : cb.lessThanOrEqualTo(root.get("amount"), toAmount));
    }
}
