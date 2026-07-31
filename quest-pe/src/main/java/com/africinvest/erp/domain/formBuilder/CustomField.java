package com.africinvest.erp.domain.formBuilder;

import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.enumerations.SearchableEntityEnum;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "custom_field")
@Getter
@Setter
@Audited
public class CustomField {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String fieldName;

  @Column
  private int fieldOrder;

  @Column
  private String description;

  @Column(columnDefinition = "tinyint(1) default 1")
  private boolean required;

  @Enumerated(EnumType.STRING)
  private CustomFieldTypeEnum fieldType;

  @ElementCollection(targetClass = SearchableEntityEnum.class)
  @CollectionTable(name = "field_searchableEntity", joinColumns = @JoinColumn(name = "field_id"))
  @Enumerated(EnumType.STRING)
  @Column(name = "relatedTo")
  private Set<SearchableEntityEnum> relatedTo;

  @ManyToOne
  @JoinColumn(name = "parent_fieldset_id")
  private CustomFieldset parentFieldSet;

  @OneToMany(mappedBy = "parentField", cascade = CascadeType.ALL)
  @OrderBy("optionOrder ASC")
  private Set<FieldOption> options;

  @OneToMany(mappedBy = "customField", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private List<CustomFieldValue> customFieldValues;

  @OneToOne(cascade = CascadeType.REMOVE)
  private OverviewFields relatedOverviewField;

  @ManyToOne
  private OverviewFields retrievedOverviewField;

  @OneToOne(cascade = CascadeType.REMOVE)
  private EnvironmentOverviewFields relatedEnvironmentOverviewField;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinTable(name = "custom_field_subfield",
      joinColumns = @JoinColumn(name = "parent_field_id"),
      inverseJoinColumns = @JoinColumn(name = "subfield_id"))
  @OrderBy("fieldOrder ASC")
  private List<CustomField> subFields;

  @OneToOne(cascade = CascadeType.ALL)
  private VisibilityConfiguration visibilityConfiguration;

  private Boolean updateVisibilityOnChange = false;
  private String formula;
  private String formulaDetails;
  private String htmlId;
  private String frenchFieldName;

  public CustomField() {
    options = new HashSet<>();
    customFieldValues = new ArrayList<>();
    relatedTo = new HashSet<>();
    subFields = new ArrayList<>();
  }


}
