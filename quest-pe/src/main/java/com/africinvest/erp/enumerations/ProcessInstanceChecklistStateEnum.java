package com.africinvest.erp.enumerations;

public enum ProcessInstanceChecklistStateEnum {


  FINISHED, PENDING, SKIPPED, // in progress
  OBSOLETE, WAITING, WAITING_FOR_FULL_FILL, WAITING_FOR_VALIDATION, // process in progress amendation
  REFUSED, VALIDATED // process dead
}
