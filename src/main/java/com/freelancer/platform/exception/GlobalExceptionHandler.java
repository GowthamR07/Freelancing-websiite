package com.freelancer.platform.exception;

import com.freelancer.platform.dto.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Turns every exception into an {@link ErrorResponse}. The parent class already knows the right
 * status for Spring's own exceptions, such as 405 for an unsupported method.
 *
 * <p>Messages must never repeat user input, because the pages insert them as HTML.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String INVALID_DATA = "Some of the submitted data is not valid";
    private static final String UNEXPECTED_ERROR = "Something went wrong. Please try again later.";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
        return respond(ex, HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<Object> handleDuplicateEmail(DuplicateEmailException ex, WebRequest request) {
        return respond(ex, HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    /** The database has the final say, for example when two people register the same email at once. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleDatabaseRejection(DataIntegrityViolationException ex, WebRequest request) {
        if (isUniqueViolation(ex)) {
            return respond(ex, HttpStatus.CONFLICT, "This conflicts with existing data", request);
        }
        log.warn("The database rejected the data: {}", ex.getMostSpecificCause().getMessage());
        return respond(ex, HttpStatus.BAD_REQUEST, INVALID_DATA, request);
    }

    /** Thrown when an entity breaks its own rules while being saved, such as a blank skill name. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleInvalidEntity(ConstraintViolationException ex, WebRequest request) {
        return respond(ex, HttpStatus.BAD_REQUEST, INVALID_DATA, request);
    }

    /** Details go to the log only. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        return respond(ex, HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_ERROR, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fieldErrors = new TreeMap<>(); // sorted, so the message order is predictable
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return respond(ex, HttpStatus.BAD_REQUEST, String.join("; ", fieldErrors.values()), request, headers, fieldErrors);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return respond(ex, HttpStatus.BAD_REQUEST, "Request body is missing or has an invalid format", request, headers, Map.of());
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return respond(ex, HttpStatus.BAD_REQUEST, "Invalid value in the request", request, headers, Map.of());
    }

    /** Every other Spring MVC exception ends up here. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        HttpStatus status = HttpStatus.valueOf(statusCode.value());
        String message = status.is5xxServerError() ? UNEXPECTED_ERROR : status.getReasonPhrase();
        return respond(ex, status, message, request, headers, Map.of());
    }

    private ResponseEntity<Object> respond(Exception ex, HttpStatus status, String message, WebRequest request) {
        return respond(ex, status, message, request, HttpHeaders.EMPTY, Map.of());
    }

    private ResponseEntity<Object> respond(Exception ex, HttpStatus status, String message, WebRequest request,
                                           HttpHeaders headers, Map<String, String> fieldErrors) {
        String path = ((ServletWebRequest) request).getRequest().getRequestURI();
        if (status.is5xxServerError()) {
            log.error("Unexpected error for {}", path, ex);
        }
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers);
        responseHeaders.setContentType(MediaType.APPLICATION_JSON);
        // The parent also checks whether part of the response has already been sent
        return super.handleExceptionInternal(
                ex, ErrorResponse.of(status, message, path, fieldErrors), responseHeaders, status, request);
    }

    private static boolean isUniqueViolation(DataIntegrityViolationException ex) {
        return ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException violation
                && violation.getKind() == org.hibernate.exception.ConstraintViolationException.ConstraintKind.UNIQUE;
    }
}
