package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.domain.userManagement.Operation;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OperationDto {

  // @NotNull
  private Integer id;

  // @NotBlank
  private String operation;

  public OperationDto() {
  }

  public OperationDto(Operation operation) {
    this.id = operation.getId();
    this.operation = operation.getOperation();
  }

  @Deprecated
  public Operation ConvertToOperation() {
    Operation operation = new Operation();
    operation.setId(this.id);
    operation.setOperation(this.operation);
    return operation;
  }
}
