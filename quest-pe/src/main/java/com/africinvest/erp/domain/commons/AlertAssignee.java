package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.enumerations.AssigneeTypeEnum;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Audited
public class AlertAssignee extends Assignee {

  @OneToOne
  private Deal deal;

  public AlertAssignee(Deal deal, AssigneeTypeEnum type) {
    super(type);
    this.deal = deal;
  }

  public AlertAssignee(Deal deal, AssigneeTypeEnum type, String name) {
    super(name, type);
    this.deal = deal;
  }

  public AlertAssignee(AfricinvestEntity assignee, AssigneeTypeEnum type) {
    super(assignee, type);
  }
}
