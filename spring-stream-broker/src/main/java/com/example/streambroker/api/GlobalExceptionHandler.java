package com.example.streambroker.api;

import com.example.streambroker.api.dto.ApiError;
import com.example.streambroker.exception.BrokerOverloadedException;
import com.example.streambroker.exception.OffsetOutOfRangeException;
import com.example.streambroker.exception.PartitionNotAssignedException;
import com.example.streambroker.exception.TopicNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TopicNotFoundException.class)
    public ResponseEntity<ApiError> handleTopicNotFound(TopicNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiError.of("TOPIC_NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(PartitionNotAssignedException.class)
    public ResponseEntity<ApiError> handlePartitionNotAssigned(PartitionNotAssignedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiError.of("PARTITION_NOT_ASSIGNED", ex.getMessage()));
    }

    @ExceptionHandler(OffsetOutOfRangeException.class)
    public ResponseEntity<ApiError> handleOffsetOutOfRange(OffsetOutOfRangeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError(
                        "OFFSET_OUT_OF_RANGE",
                        ex.getMessage(),
                        Map.of(
                                "minReadableOffset", ex.getMinReadableOffset(),
                                "endOffset", ex.getEndOffset()
                        )
                ));
    }

    @ExceptionHandler(BrokerOverloadedException.class)
    public ResponseEntity<ApiError> handleOverloaded(BrokerOverloadedException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header("Retry-After", String.valueOf(Math.max(1, ex.getRetryAfterMs() / 1000)))
                .body(new ApiError(
                        "BROKER_OVERLOADED",
                        ex.getMessage(),
                        Map.of("retryAfterMs", ex.getRetryAfterMs())
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest()
                .body(ApiError.of("INVALID_REQUEST", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest()
                .body(ApiError.of("INVALID_REQUEST", ex.getMessage()));
    }
}
