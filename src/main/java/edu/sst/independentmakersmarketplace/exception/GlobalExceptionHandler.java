package edu.sst.independentmakersmarketplace.exception;

import edu.sst.independentmakersmarketplace.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.exc.InvalidNullException;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String VALIDATION_FAILED = "Validation failed";

    @ExceptionHandler(SellerProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleSellerProfileNotFound(SellerProfileNotFoundException ex,
                                                                     HttpServletRequest request) {
        return respond(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFound(ProductNotFoundException ex,
                                                               HttpServletRequest request) {
        return respond(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DuplicateSellerProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateSellerProfileEmail(DuplicateSellerProfileEmailException ex,
                                                                           HttpServletRequest request) {
        return respond(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException ex,
                                                              HttpServletRequest request) {
        return respond(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException ex,
                                                              HttpServletRequest request) {
        Map<String, String> errors = new TreeMap<>();
        addFieldErrors(errors, ex.getBindingResult().getFieldErrors());
        return respond(HttpStatus.BAD_REQUEST, VALIDATION_FAILED, request, errors);
    }

    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ErrorResponse> handleParameterValidation(Exception ex, HttpServletRequest request) {
        Map<String, String> errors = new TreeMap<>();
        if (ex instanceof ConstraintViolationException violations) {
            for (ConstraintViolation<?> violation : violations.getConstraintViolations()) {
                addError(errors, lastNodeName(violation.getPropertyPath()), violation.getMessage());
            }
        } else if (ex instanceof HandlerMethodValidationException validation) {
            for (ParameterValidationResult result : validation.getParameterValidationResults()) {
                if (result instanceof ParameterErrors bodyErrors) {
                    addFieldErrors(errors, bodyErrors.getFieldErrors());
                } else {
                    for (MessageSourceResolvable error : result.getResolvableErrors()) {
                        addError(errors, result.getMethodParameter().getParameterName(), error.getDefaultMessage());
                    }
                }
            }
        }
        return respond(HttpStatus.BAD_REQUEST, VALIDATION_FAILED, request, errors);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception ex, HttpServletRequest request) {
        if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            return respond(HttpStatus.BAD_REQUEST, "Invalid parameter value", request,
                    Map.of(mismatch.getName(), "has an invalid value"));
        }
        if (ex instanceof MissingServletRequestParameterException missing) {
            return respond(HttpStatus.BAD_REQUEST, "Missing required parameter", request,
                    Map.of(missing.getParameterName(), "is required"));
        }
        if (ex.getCause() instanceof DatabindException invalid) {
            String field = fieldPath(invalid.getPath());
            if (!field.isEmpty()) {
                String message = invalid instanceof InvalidNullException ? "must not be null" : "has an invalid value";
                return respond(HttpStatus.BAD_REQUEST, "Invalid request body", request, Map.of(field, message));
            }
        }
        return respond(HttpStatus.BAD_REQUEST, "Request body is missing or malformed", request, Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                  HttpServletRequest request) {
        return respond(ex.getStatusCode(), ex.getHeaders(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex,
                                                                     HttpServletRequest request) {
        return respond(ex.getStatusCode(), ex.getHeaders(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotAcceptable(HttpMediaTypeNotAcceptableException ex,
                                                                      HttpServletRequest request) {
        return respond(ex.getStatusCode(), ex.getHeaders(), ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(NoResourceFoundException ex,
                                                               HttpServletRequest request) {
        return respond(HttpStatus.NOT_FOUND, "No endpoint matches this path", request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, Map.of());
    }

    private static ResponseEntity<ErrorResponse> respond(HttpStatusCode status, String message,
                                                         HttpServletRequest request, Map<String, String> errors) {
        return respond(status, HttpHeaders.EMPTY, message, request, errors);
    }

    private static ResponseEntity<ErrorResponse> respond(HttpStatusCode status, HttpHeaders headers, String message,
                                                         HttpServletRequest request, Map<String, String> errors) {
        return ResponseEntity.status(status)
                .headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ErrorResponse(status.value(), message, request.getRequestURI(), errors));
    }

    private static void addFieldErrors(Map<String, String> errors, List<FieldError> fieldErrors) {
        for (FieldError error : fieldErrors) {
            addError(errors, error.getField(), error.getDefaultMessage());
        }
    }

    private static void addError(Map<String, String> errors, String field, String message) {
        errors.merge(field, message, (first, second) -> first + "; " + second);
    }

    private static String lastNodeName(Path path) {
        String name = "";
        for (Path.Node node : path) {
            if (node.getName() != null) {
                name = node.getName();
            }
        }
        return name;
    }

    private static String fieldPath(List<JacksonException.Reference> references) {
        StringBuilder path = new StringBuilder();
        for (JacksonException.Reference reference : references) {
            if (reference.getPropertyName() == null) {
                path.append('[').append(reference.getIndex()).append(']');
            } else {
                if (!path.isEmpty()) {
                    path.append('.');
                }
                path.append(reference.getPropertyName());
            }
        }
        return path.toString();
    }
}
