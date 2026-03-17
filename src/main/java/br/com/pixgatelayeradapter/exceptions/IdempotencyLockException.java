package br.com.pixgatelayeradapter.exceptions;

public class IdempotencyLockException extends RuntimeException {
    public IdempotencyLockException() {
        super("Transaction is already being processed");
    }
}
