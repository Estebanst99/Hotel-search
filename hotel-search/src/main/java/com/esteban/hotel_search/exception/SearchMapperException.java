package com.esteban.hotel_search.exception;

public class SearchMapperException extends Exception {
  public SearchMapperException(String message) {
    super(message);
  }

  public SearchMapperException(String message, Throwable cause) {
    super(message, cause);
  }
}
