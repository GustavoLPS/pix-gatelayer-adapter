package br.com.pixgatelayeradapter.exceptions;

public class TransferInterruptedException extends RuntimeException {
    public TransferInterruptedException() {
        super("Transfer processing interrupted");
    }
}
