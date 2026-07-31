package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.enumerations.CashflowSelectionCriteria;
import com.africinvest.erp.enumerations.DerivedFrom;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import com.africinvest.erp.enumerations.AutoDerivationMode;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

/**
 * Represents a cashflow field definition.
 * <p>
 * Each field can have multiple options, be linked to multiple positions, and can have specific configurations depending on transaction
 * nature.
 */
@Entity
@Audited
@Getter
@Setter
@JsonIdentityInfo(
    generator = ObjectIdGenerators.PropertyGenerator.class,
    property = "id")
public class CashflowFields {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @Column
  private Date lastModification;

  @Column
  private String labelKey;

  @Column
  private String visibilityKey;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;


  private Integer sortRank;

  @Column(columnDefinition = "TEXT")
  private String formula;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "cashflow_field_id")
  @OrderBy("optionOrder ASC")
  private Set<CashflowFieldOption> options;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private CashflowFieldTypeEnum fieldType;

  @Column(name = "disabled", columnDefinition = "boolean default false")
  private boolean disabled = false;

  @Column(name = "visible", columnDefinition = "boolean default true")
  private boolean visible;

  @Column(name = "staticField", columnDefinition = "boolean default false")
  private boolean staticField = false;

 @Column(name = "autoDerived", columnDefinition = "boolean default false")
 private boolean autoDerived;

 @Enumerated(EnumType.STRING)
 private DerivedFrom derivedFrom;

 @Enumerated(EnumType.STRING)
 private AutoDerivationMode autoDerivationMode;

 @Enumerated(EnumType.STRING)
 private CashflowSelectionCriteria cashflowSelectionCriteria;

 @ManyToOne
 private CashflowFields autoDerivedSourceField;

 @ManyToOne
 private PositionFields autoDerivedSourcePositionField;

 @Column(name = "derivedValueFromTheSameInstrument", columnDefinition = "boolean default true")
 private boolean derivedValueFromTheSameInstrument;

 @ManyToOne
 private InvestementCashflowType autoDerivedTransactionNature;

 @ManyToOne
 private CashflowFields autoDerivationSelectionField;

 @ManyToOne
 private InvestementCashflowType transactionTypeFilter;

 private String displayLabel;

 @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
 @JoinColumn(name = "cashflowFields_id")
 private List<CashflowListFieldConfiguration> cashflowListFieldConfigurations= new ArrayList<>();


    /** Transaction nature-specific configurations */
  @OneToMany(targetEntity = CashflowParametersConfiguration.class, mappedBy = "associatedField")
  private List<CashflowParametersConfiguration> transactionNatureParameters;

  /**
   * Links to position fields
   */
  @OneToMany(mappedBy = "cashflowField", cascade = CascadeType.REMOVE, orphanRemoval = true)
  private List<CashflowPositionFieldsLink> cashflowPositionFieldsLinks = new ArrayList<>();

  @ManyToMany
  @JoinTable(
      name = "cashflow_field_dependencies",
      joinColumns = @JoinColumn(name = "cashflow_field_id"),
      inverseJoinColumns = @JoinColumn(name = "dependent_field_id")
  )
  private List<CashflowFields> dependents;

  private boolean isPrincipalField;

  public CashflowFields() {
    transactionNatureParameters = new ArrayList<CashflowParametersConfiguration>();
  }

  public CashflowFields(String label, Date lastModification, String labelKey, String visibilityKey) {
    this.label = label;
    this.lastModification = lastModification;
    this.labelKey = labelKey;
    this.visibilityKey = visibilityKey;
  }
}
