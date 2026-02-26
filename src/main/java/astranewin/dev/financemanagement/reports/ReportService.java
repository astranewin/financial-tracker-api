package astranewin.dev.financemanagement.reports;

import astranewin.dev.financemanagement.transactions.TransactionReportCategoryProjection;
import astranewin.dev.financemanagement.transactions.TransactionReportProjection;
import astranewin.dev.financemanagement.transactions.TransactionRepository;
import astranewin.dev.financemanagement.transactions.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    private final TransactionRepository transactionRepository;

    public ReportService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public ReportSummaryResponse summary(Long id,
                                         LocalDateTime fromDate,
                                         LocalDateTime toDate) {
        List<TransactionReportProjection> projection = transactionRepository
                .reportAll(id, fromDate, toDate);

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (TransactionReportProjection proj : projection) {
            if (proj.getTotalAmount() == null)
                throw new RuntimeException("Couldn't get total amount. ID: " + id);
            if (proj.getType() == null)
                throw new RuntimeException("Couldn't get type. ID: " + id);

            if (proj.getType() == TransactionType.EXPENSE) {
                totalExpense = proj.getTotalAmount();
            } else if (proj.getType() == TransactionType.INCOME) {
                totalIncome = proj.getTotalAmount();
            }
        }

        return new ReportSummaryResponse(totalIncome, totalExpense, totalIncome.subtract(totalExpense));
    }

    public List<ReportCategorySummaryResponse> summaryCategories(Long id,
                                                           LocalDateTime fromDate,
                                                           LocalDateTime toDate) {
        List<TransactionReportCategoryProjection> projection = transactionRepository
                .reportAllByCategories(id, fromDate, toDate);

        Map<String, ReportCategorySummaryResponse> map = new HashMap<>();

        for(TransactionReportCategoryProjection proj : projection) {
            if (proj.getCategoryName() == null)
                throw new RuntimeException("Couldn't get category name. ID: " + id);
            if (proj.getTotalAmount() == null)
                throw new RuntimeException("Couldn't get total amount. ID: " + id);
            if (proj.getType() == null)
                throw new RuntimeException("Couldn't get type. ID: " + id);

            ReportCategorySummaryResponse existing =
                    map.getOrDefault(
                            proj.getCategoryName(),
                            new ReportCategorySummaryResponse(
                                    proj.getCategoryName(),
                                    BigDecimal.ZERO,
                                    BigDecimal.ZERO
                            )
                    );

            if (proj.getType() == TransactionType.EXPENSE) {
                existing.setTotalExpense(proj.getTotalAmount());
            } else if (proj.getType() == TransactionType.INCOME) {
                existing.setTotalIncome(proj.getTotalAmount());
            }

            map.put(proj.getCategoryName(), existing);
        }

        return new ArrayList<>(map.values());
    }
}
