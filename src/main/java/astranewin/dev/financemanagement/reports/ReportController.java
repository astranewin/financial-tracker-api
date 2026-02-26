package astranewin.dev.financemanagement.reports;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/report")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary/{id}")
    public ResponseEntity<ReportSummaryResponse> reportSummary(
            @PathVariable Long id,
            @RequestParam() LocalDateTime fromDate,
            @RequestParam() LocalDateTime toDate
    ) {
        ReportSummaryResponse summaryResponse = reportService.summary(id, fromDate, toDate);

        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(summaryResponse);
    }

    @GetMapping("/summary/categories/{id}")
    public ResponseEntity<List<ReportCategorySummaryResponse>> reportCategoriesSummary(
            @PathVariable Long id,
            @RequestParam() LocalDateTime fromDate,
            @RequestParam() LocalDateTime toDate
    ) {
        List<ReportCategorySummaryResponse> summaryResponse = reportService.summaryCategories(id, fromDate, toDate);
        return ResponseEntity
                .status(HttpStatus.OK) // 200
                .body(summaryResponse);
    }
}
