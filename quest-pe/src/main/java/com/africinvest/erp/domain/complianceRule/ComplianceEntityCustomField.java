package com.africinvest.erp.domain.complianceRule;

import com.africinvest.erp.domain.formBuilder.CustomField;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ComplianceEntityCustomField extends ComplianceEntityField {

  @OneToOne
  private CustomField customField;
  private String submittedFormName;

  public ComplianceEntityCustomField() {
    super();
  }


  @Override
  public String getFieldName() {
    return this.customField.getFieldName();
  }
}
