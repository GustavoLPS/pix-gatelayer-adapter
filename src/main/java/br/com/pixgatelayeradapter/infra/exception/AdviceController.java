package br.com.pixgatelayeradapter.infra.exception;

import br.com.pixgatelayeradapter.exceptions.IdempotencyLockException;
import br.com.pixgatelayeradapter.exceptions.TransactionNotFoundException;
import br.com.pixgatelayeradapter.exceptions.TransferInterruptedException;
import br.com.pixgatelayeradapter.requests.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class AdviceController {

    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTransactionNotFoundException(TransactionNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("TRANSACTION_NOT_FOUND", e.getMessage()));
    }

    @ExceptionHandler(IdempotencyLockException.class)
    public ResponseEntity<ErrorResponse> handleIdempotencyLockException(IdempotencyLockException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("TRANSACTION_IN_PROGRESS", e.getMessage()));
    }

    @ExceptionHandler(TransferInterruptedException.class)
    public ResponseEntity<ErrorResponse> handleTransferInterruptedException(TransferInterruptedException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse("TRANSACTION_INTERRUPTED", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<FieldValidationErrors>> methodArgumentNotValidError400(MethodArgumentNotValidException ex) {
        var errors = ex.getFieldErrors();
        return ResponseEntity.badRequest().body(errors.stream().map(FieldValidationErrors::new).toList());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("INTERNAL_ERROR", "Unexpected error"));
    }

    public record FieldValidationErrors(String field, String message) {
        public FieldValidationErrors(FieldError fieldError) {
            this(fieldError.getField(), fieldError.getDefaultMessage());
        }
    }
}
