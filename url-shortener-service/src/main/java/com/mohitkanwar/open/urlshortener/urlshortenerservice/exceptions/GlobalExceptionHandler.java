package com.mohitkanwar.open.urlshortener.urlshortenerservice.exceptions;

import io.micrometer.tracing.Tracer;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.servlet.http.HttpServletRequest;


import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private final Tracer tracer;
    public GlobalExceptionHandler(Tracer tracer) {
        this.tracer = tracer;
    }

        // ---------- PUBLIC HANDLERS ----------

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ProblemDetail handleValidation(MethodArgumentNotValidException ex,
                                              HttpServletRequest request) {

            List<Map<String, String>> fieldErrors = ex.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(this::toFieldErrorMap)
                    .toList();

            Map<String, Object> details = new HashMap<>();
            details.put("fieldErrors", fieldErrors);

            return buildProblemDetail(
                    HttpStatus.BAD_REQUEST,
                    "VALIDATION_ERROR",
                    "Request validation failed",
                    request,
                    details
            );
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ProblemDetail handleIllegalArgument(IllegalArgumentException ex,
                                                   HttpServletRequest request) {

            return buildProblemDetail(
                    HttpStatus.BAD_REQUEST,
                    "BAD_REQUEST",
                    ex.getMessage(),
                    request,
                    null
            );
        }

        // Example: domain-specific exception
        // Replace with your own (e.g. AliasAlreadyExistsException)
        @ExceptionHandler(InvalidRequestException.class)
        public ProblemDetail handleAliasAlreadyExists(InvalidRequestException ex,
                                                      HttpServletRequest request) {

            return buildProblemDetail(
                    HttpStatus.BAD_REQUEST,
                    ex.getExceptionCode().getCode(),
                    ex.getExceptionCode().getMessage(),
                    request,
                    null
            );
        }

        @ExceptionHandler(Exception.class)
        public ProblemDetail handleGeneric(Exception ex,
                                           HttpServletRequest request) {

            // TODO: log full stack trace here
            return buildProblemDetail(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "INTERNAL_ERROR",
                    "An unexpected error occurred",
                    request,
                    null
            );
        }

        // ---------- PRIVATE HELPERS ----------

        private ProblemDetail buildProblemDetail(HttpStatus status,
                                                 String code,
                                                 String message,
                                                 HttpServletRequest request,
                                                 Map<String, Object> extraDetails) {

            ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, message);

            // Standard RFC 7807 fields
            problem.setTitle(status.getReasonPhrase());
            // Type can be a URL to your error-catalog doc
            problem.setType(URI.create("https://errors.mybank.com/" + code));
            // Instance is usually the request URI
            problem.setInstance(URI.create(request.getRequestURI()));

            // Custom fields (what you asked for)
            problem.setProperty("timestamp", Instant.now().toString());
            problem.setProperty("error", status.getReasonPhrase());
            problem.setProperty("code", code);
            problem.setProperty("path", request.getRequestURI());
            problem.setProperty("traceId", getTraceIdOrNull());

            if (extraDetails != null && !extraDetails.isEmpty()) {
                problem.setProperty("details", extraDetails);
            }

            return problem;
        }

        private String getTraceIdOrNull() {
            // Depends on your tracing setup.
            // Common keys: "traceId", "trace_id", "X-B3-TraceId", etc.
            String traceId = MDC.get("traceId");
            if (traceId == null) {
                traceId = MDC.get("trace_id");
            }

            if (traceId == null) {
                traceId = getTraceId();
            }


            return traceId;
        }

        private Map<String, String> toFieldErrorMap(FieldError fieldError) {
            Map<String, String> map = new HashMap<>();
            map.put("field", fieldError.getField());
            map.put("message", fieldError.getDefaultMessage());
            return map;
        }

    private String getTraceId() {
        var span = tracer.currentSpan();
        if (span == null) {
            return null;
        }
        return span.context().traceId();
    }

}
