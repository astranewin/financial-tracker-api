package astranewin.dev.financemanagement.reports;

import java.time.LocalDateTime;

public record ReportRequest(
        LocalDateTime fromDate,
        LocalDateTime toDate
) {
}
