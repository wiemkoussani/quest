package com.africinvest.erp.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class ExceptionControllerAdvice {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  @ExceptionHandler(Exception.class)
  @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
  @ResponseBody
  public ResponseEntity<String> handleException(Exception exception)
      throws JsonProcessingException {
    logger.error("An error occurred", exception);
    ErrorInfo errorInfo = new ErrorInfo(exception.getClass().getSimpleName(),
        exception.getMessage());
    return new ResponseEntity<String>(errorInfo.toJson(), HttpStatus.INTERNAL_SERVER_ERROR);
  }

//    @ResponseStatus(value = HttpStatus.CONFLICT)  // 409
//    @ExceptionHandler(DataIntegrityViolationException.class)
//    @ResponseBody
//    public ErrorInfo conflict(HttpServletRequest req, DataIntegrityViolationException e) {
//
//        return logAndGetErrorInfo(req, e, DATA_ERROR);
//    }
}
