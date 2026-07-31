package com.africinvest.erp.domain.formBuilder;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

@Entity
@Setter
@Getter
@Audited
public class SubmittedForm {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @CreatedDate
  @Column(name = "submitted_at", nullable = false, updatable = false)
  private Date submittedAt;

  @LastModifiedDate
  @Column(name = "updated_at")
  private Date updatedAt;

  @OneToMany(mappedBy = "submittedForm", cascade = CascadeType.ALL)
  private List<CustomFieldValue> customFieldValues;

  public SubmittedForm() {
    customFieldValues = new ArrayList<>();
  }

  @Override
  public SubmittedForm clone() {
    SubmittedForm form = new SubmittedForm();
    form.setSubmittedAt(this.submittedAt);
    form.setUpdatedAt(this.updatedAt);
    form.setCustomFieldValues(customFieldValues.stream().map(customFieldValue -> customFieldValue.clone()).collect(Collectors.toList()));
    form.getCustomFieldValues().forEach(customFieldValue -> customFieldValue.setSubmittedForm(form));
    return form;
  }

}
