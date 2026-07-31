package com.africinvest.erp.enumerations.grantmanagement;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum GrantProcessStepNameEnum {
  RECEIVE_UNLOCK_REQUEST(0),
  CHECKLIST_DOCUMENT_VERIFICATION(1),
  DATA_VERIFICATION(2),
  FOLDER_VERIFICATION_FINANCIAL_DIRECTION(3),
  TRANSFER_ORDER_GENERATION(4),
  TRANSFER_ORDER_VALIDATION(5),
  NOTIFY(6),

  UPLOAD_DOCUMENT(7);

  private final int value;
}
