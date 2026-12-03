package com.inspirecamp7.myspringboot4lab.exception.advice;

import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class DefaultExceptionAdvice {

    // BusinessException 처리
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorObject> handleResourceNotFoundException(
            BusinessException ex) {

        ErrorObject errorObject = new ErrorObject();
        errorObject.setStatusCode(ex.getHttpStatus().value());
        errorObject.setMessage(ex.getMessage());

        log.error(ex.getMessage(), ex);

        return new ResponseEntity<>(
                errorObject,
                ex.getHttpStatus()
        );
    }

    // JSON 형식이나 입력값의 타입이 잘못된 경우
    @ExceptionHandler(HttpMessageNotReadableException.class)
    protected ResponseEntity<Object> handleException(
            HttpMessageNotReadableException e) {

        Map<String, Object> result = new HashMap<>();
        result.put("message", e.getMessage());
        result.put("httpStatus", HttpStatus.BAD_REQUEST.value());

        return new ResponseEntity<>(
                result,
                HttpStatus.BAD_REQUEST
        );
    }

    // 그 밖의 RuntimeException 처리
    @ExceptionHandler(RuntimeException.class)
    protected ResponseEntity<ErrorObject> handleException(
            RuntimeException e) {

        ErrorObject errorObject = new ErrorObject();
        errorObject.setStatusCode(
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );
        errorObject.setMessage(e.getMessage());

        log.error(e.getMessage(), e);

        return new ResponseEntity<>(
                errorObject,
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    // @Valid로 검사한 입력값의 검증 오류 처리
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse>
    handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        log.error(ex.getMessage(), ex);

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getAllErrors()
                .forEach(error -> {
                    String fieldName =
                            error instanceof FieldError fieldError
                                    ? fieldError.getField()
                                    : error.getObjectName();

                    errors.put(
                            fieldName,
                            error.getDefaultMessage()
                    );
                });

        ValidationErrorResponse response =
                new ValidationErrorResponse(
                        400,
                        "입력항목 검증 오류",
                        LocalDateTime.now(),
                        errors
                );

        return ResponseEntity.badRequest().body(response);
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class ValidationErrorResponse {

        private int status;
        private String message;
        private LocalDateTime timestamp;
        private Map<String, String> errors;
    }
}