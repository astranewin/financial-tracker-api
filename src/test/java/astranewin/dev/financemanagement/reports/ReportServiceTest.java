package astranewin.dev.financemanagement.reports;

import astranewin.dev.financemanagement.transactions.TransactionReportCategoryProjection;
import astranewin.dev.financemanagement.transactions.TransactionReportProjection;
import astranewin.dev.financemanagement.transactions.TransactionRepository;
import astranewin.dev.financemanagement.transactions.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {
    @Mock private TransactionRepository transactionRepository;
    private ReportService underTest;

    @BeforeEach
    void setUp() {
        underTest = new ReportService(transactionRepository);
    }

    @Test
    void shouldReturnReportOfAllTransactionsInPeriodWithUserId() {
        Long id = 1L;
        LocalDateTime fromDate = LocalDateTime.now().minusDays(10);
        LocalDateTime toDate = LocalDateTime.now().plusDays(10);

        TransactionReportProjection projection1 = mock(TransactionReportProjection.class);
        when(projection1.getType()).thenReturn(TransactionType.EXPENSE);
        when(projection1.getTotalAmount()).thenReturn(BigDecimal.valueOf(2500));

        TransactionReportProjection projection2 = mock(TransactionReportProjection.class);
        when(projection2.getType()).thenReturn(TransactionType.INCOME);
        when(projection2.getTotalAmount()).thenReturn(BigDecimal.valueOf(5000));

        when(transactionRepository.reportAll(id, fromDate, toDate))
                .thenReturn(List.of(projection1, projection2));

        ReportSummaryResponse summary = underTest.summary(id, fromDate, toDate);

        assertThat(summary.balance()).isEqualByComparingTo(BigDecimal.valueOf(2500));
        assertThat(summary.totalExpense()).isEqualByComparingTo(BigDecimal.valueOf(2500));
        assertThat(summary.totalIncome()).isEqualByComparingTo(BigDecimal.valueOf(5000));
    }

    @Test
    void shouldReturnReportOfCategoriesByUserId() {
        Long id = 1L;
        LocalDateTime fromDate = LocalDateTime.now().minusDays(10);
        LocalDateTime toDate = LocalDateTime.now().plusDays(10);

        TransactionReportCategoryProjection projection1 = mock(TransactionReportCategoryProjection.class);
        when(projection1.getCategoryName()).thenReturn("Work");
        when(projection1.getType()).thenReturn(TransactionType.INCOME);
        when(projection1.getTotalAmount()).thenReturn(BigDecimal.valueOf(50_000));

        TransactionReportCategoryProjection projection2 = mock(TransactionReportCategoryProjection.class);
        when(projection2.getCategoryName()).thenReturn("Insurance");
        when(projection2.getType()).thenReturn(TransactionType.EXPENSE);
        when(projection2.getTotalAmount()).thenReturn(BigDecimal.valueOf(75_000));

        when(transactionRepository.reportAllByCategories(id, fromDate, toDate))
                .thenReturn(List.of(projection1, projection2));

        List<ReportCategorySummaryResponse> reportCategorySummaryResponses =
                underTest.summaryCategories(id, fromDate, toDate);

        assertThat(reportCategorySummaryResponses)
                .hasSize(2)
                .extracting(
                        ReportCategorySummaryResponse::getCategoryName,
                        ReportCategorySummaryResponse::getTotalExpense,
                        ReportCategorySummaryResponse::getTotalIncome
                )
                .containsExactlyInAnyOrder(
                        tuple("Work", BigDecimal.ZERO, BigDecimal.valueOf(50_000)),
                        tuple("Insurance", BigDecimal.valueOf(75_000), BigDecimal.ZERO)
                );
    }
}