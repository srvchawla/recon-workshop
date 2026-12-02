package com.example.reconciliation;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(ReconciliationRuns.DuplicatePaymentReferenceException.class)
    ResponseEntity<Map<String, String>> handleDuplicateReference() {
        return ResponseEntity.unprocessableEntity().body(Map.of("error", "Duplicate payment references in batch"));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers);
        responseHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        String message = exception instanceof HttpMessageNotReadableException
                ? "Invalid JSON request"
                : knownStatus != null ? knownStatus.getReasonPhrase() : "Request failed";
        return new ResponseEntity<>(Map.of("error", message), responseHeaders, status);
    }
}
