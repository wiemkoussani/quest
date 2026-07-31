package com.africinvest.erp.domain.userManagement;

import com.africinvest.erp.dto.userManagement.OperationDto;
import java.io.Serial;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.springframework.security.core.GrantedAuthority;

@Entity
@Table(name = "operations")
@Audited
@Getter
@Setter
public class Operation implements GrantedAuthority {

  @Serial
  private static final long serialVersionUID = 1L;

  @Id
  @GeneratedValue
  private Integer id;

  private String operation;

  public Operation() {
  }

  public Operation(String operation) {
    this.operation = operation;
  }

  /*
   * (non-Javadoc)
   *
   * @see org.springframework.security.core.GrantedAuthority#getAuthority()
   */
  @Override
  public String getAuthority() {
    return operation;
  }

  @Override
  public boolean equals(Object obj) {
    if (obj instanceof Operation operation1) {
      return (operation1.getId() == this.id);
    } else {
      return false;
    }
  }

  @Deprecated
  public OperationDto toOperationDto() {
    OperationDto operationDto = new OperationDto();
    operationDto.setId(this.id);
    operationDto.setOperation(this.operation);
    return operationDto;
  }

}
