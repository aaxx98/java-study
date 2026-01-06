package com.example.issue.exception;

public class SoldoutException extends RuntimeException{
  private static final long serialVersionUID = 1L;

  public SoldoutException(String message) {
    super(message);
  }
}
