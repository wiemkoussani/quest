package com.africinvest.erp.domain.formBuilder;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "custom_field_set")
@Getter
@Setter
@NoArgsConstructor
@Audited
public class CustomFieldset {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String htmlId;

  @Column
  private String fieldsetName;

  @Column
  private int fieldsetOrder;

  @Column(columnDefinition = "tinyint(1) default 1")
  private boolean staticFieldset;

  @ManyToOne
  private CustomForm customForm;

  @OneToMany(mappedBy = "parentFieldSet", cascade = CascadeType.ALL)
  @OrderBy("fieldOrder ASC")
  private List<CustomField> fields = new ArrayList<>();

  @OneToOne(cascade = CascadeType.ALL)
  private VisibilityConfiguration visibilityConfiguration;

  private Boolean invisible = false;


  public  CustomFieldset(
          String htmlId,
          String fieldsetName,
          int fieldsetOrder,
          boolean staticFieldset,
          CustomForm customForm,
          Boolean invisible
  ) {
    this.htmlId = htmlId;
    this.fieldsetName = fieldsetName;
    this.fieldsetOrder = fieldsetOrder;
    this.staticFieldset = staticFieldset;
    this.customForm = customForm;
    this.invisible = invisible != null ? invisible : false;
  }
}
