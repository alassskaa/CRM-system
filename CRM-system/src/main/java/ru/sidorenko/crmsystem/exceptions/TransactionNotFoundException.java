package ru.sidorenko.crmsystem.exceptions;

public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(Long id) {
        super("Транзакция с id " + id + " не найдена");
    }
}