package com.africinvest.erp.aspects.controllerAdvices;

import com.africinvest.erp.exception.ErrorInfo;
import com.africinvest.erp.exception.ProcessEmptyAssigneesListException;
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
public class TeamWorkflowControllerAdvice {

  @ExceptionHandler(ProcessEmptyAssigneesListException.class)
  @ResponseStatus(value = HttpStatus.BAD_REQUEST)
  @ResponseBody
  public ResponseEntity<String> handleException(ProcessEmptyAssigneesListException exception)
      throws JsonProcessingException {

    Logger logger = LoggerFactory.getLogger(getClass());
    logger.error("ProcessEmptyAssigneesListException occurred", exception);
    ErrorInfo errorInfo = new ErrorInfo(
        exception.getClass().getSimpleName(),
        exception.getMessage()
    );

    return new ResponseEntity<>(errorInfo.toJson(), HttpStatus.BAD_REQUEST);
  }
}
