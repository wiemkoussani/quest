package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.committee.CommitteeOperationDto;
import com.africinvest.erp.dto.userManagement.OperationDto;
import java.io.Serial;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.springframework.security.core.GrantedAuthority;

@Entity
@Audited
@Getter
@Setter
public class CommitteeOperation implements GrantedAuthority {

  @Serial
  private static final long serialVersionUID = 1L;

  @Column
  private Date creationDate;

  @Column
  private boolean active;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column
  private String label;

  @Column
  private String operation;

  @OneToOne
  private Parameter committeeMeetingType;

  public CommitteeOperation() {
  }

  @Override
  public String getAuthority() {
    return operation;
  }

  @Override
  public boolean equals(Object obj) {
    if (obj instanceof CommitteeOperation committeeOperation) {
      return (committeeOperation.getId() == this.id);
    } else {
      return false;
    }
  }

  @Deprecated
  public CommitteeOperationDto toCommitteeOperationDto() {
    CommitteeOperationDto operationDto = new CommitteeOperationDto();
    operationDto.setId(this.id);
    operationDto.setOperation(this.operation);
    operationDto.setLabel(this.label);
    operationDto.setActive(this.committeeMeetingType.isActive());
    // operationDto.setCommitteeMeetingType();
    return operationDto;
  }

  @Deprecated
  public OperationDto toOperationDto() {
    OperationDto operationDto = new OperationDto();
    operationDto.setId(this.id);
    operationDto.setOperation(this.operation);
    return operationDto;
  }
}
