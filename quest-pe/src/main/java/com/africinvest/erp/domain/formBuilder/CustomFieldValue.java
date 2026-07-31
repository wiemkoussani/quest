package com.africinvest.erp.domain.formBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Setter
@Getter
@Audited
public class CustomFieldValue {

  @EmbeddedId
  private CustomFieldValueCompositeKey id = new CustomFieldValueCompositeKey();

  @ManyToOne
  @MapsId("customFieldId")
  @JoinColumn(name = "custom_field_id")
  private CustomField customField;

  @ManyToOne
  @MapsId("submittedFormId")
  @JoinColumn(name = "submitted_form_id")
  private SubmittedForm submittedForm;

  //Only Used For Excel Import for other purposes use 'values' instead
  @Column(columnDefinition = "TEXT")
  private String value;

  @Deprecated(since = "23-01-23, use 'values' instead")
  @ElementCollection
  @Column(columnDefinition = "TEXT")
  @NotAudited
  private List<String> extraValues;

  @Deprecated(since = "28-02-23, use 'values' instead")
  @ElementCollection
  @Column(columnDefinition = "TEXT")
  @NotAudited
  private List<String> fieldValues;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  private List<SingularValue> values;

  public CustomFieldValue() {
    extraValues = new ArrayList<>();
    fieldValues = new ArrayList<>();
    values = new ArrayList<>();
  }

  public boolean isValueValid() {
    return this.values.size() > 0 &&
        this.values.get(0).getValue() != null &&
        !this.values.get(0).getValue().equals("");
  }

  @Override
  public CustomFieldValue clone() {
    CustomFieldValue clone = new CustomFieldValue();
    clone.setCustomField(this.customField);
    clone.setValue(this.value);
    clone.setValues(this.values.stream().map(singularValue -> new SingularValue(singularValue.getValue())).collect(Collectors.toList()));
    return clone;
  }

}
