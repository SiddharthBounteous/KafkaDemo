package com.example.streambroker.exception;

public class PartitionNotAssignedException extends RuntimeException {
    public PartitionNotAssignedException(String message) {
        super(message);
    }
}
