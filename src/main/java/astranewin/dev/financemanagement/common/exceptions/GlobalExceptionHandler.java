package astranewin.dev.financemanagement.common.exceptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e) {
        log.error("Handle exception", e);

        ErrorResponse errorResponse = ErrorResponse.of("Internal server error", e);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException e) {
        log.error("Handle handleNotFound exception:", e);
        ErrorResponse errorResponse = ErrorResponse.of("Not found", e);

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND) // 404
                .body(errorResponse);
    }

    @ExceptionHandler(DuplicateException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateException e) {
        log.error("Handle handleDuplicate exception:", e);
        ErrorResponse errorResponse = ErrorResponse.of("Conflicting with data", e);

        return ResponseEntity
                .status(HttpStatus.CONFLICT) // 409
                .body(errorResponse);
    }

    @ExceptionHandler( exception = {
            IllegalArgumentException.class,
            IllegalStateException.class,
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(
            Exception e
    ) {
        log.error("Handle handleBadRequest exception", e);
        ErrorResponse errorResponse = ErrorResponse.of("Bad request", e);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST) // 400
                .body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException e
    ) {

        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList()
                .toString();

        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        "Validation failed",
                        message,
                        LocalDateTime.now()
                ));
    }
}
