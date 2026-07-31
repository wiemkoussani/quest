package com.africinvest.erp.enumerations;

public enum ProcessInstanceArtifactStateEnum {
  VALIDATED, PENDING, SKIPPED, // in progress
  OBSOLETE, WAITING, WAITING_FOR_UPLOAD, WAITING_FOR_VALIDATION, // process in progress amendation
  REFUSED // process dead
}
