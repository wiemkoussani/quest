package com.africinvest.erp.domain.formBuilder;

import java.io.Serializable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class CustomFieldValueCompositeKey implements Serializable {

  @Column(name = "custom_field_id")
  Long customFieldId;

  @Column(name = "submitted_form_id")
  Long submittedFormId;
}
