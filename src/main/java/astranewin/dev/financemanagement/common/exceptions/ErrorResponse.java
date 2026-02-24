package astranewin.dev.financemanagement.common.exceptions;

import java.time.LocalDateTime;

public record ErrorResponse(
        String message,
        String detailedMessage,
        LocalDateTime time
) {
    public static ErrorResponse of(String message, Exception e) {
        return new ErrorResponse(message, e.getMessage(), LocalDateTime.now());
    }
}
