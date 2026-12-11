package com.sharecircle.dao;

/**
 * Unchecked wrapper for database access failures across DAO classes.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
