package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import java.util.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.proxy.HibernateProxy;

@Entity
@Audited
@Getter
@Setter
public class ProcessMandatoryFieldsDefinition {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;
  @Column
  private String label;

  @Column
  private String description;
  @Column
  private boolean isRequired;

  @Column
  private int requiredValidations;


  @OneToOne(fetch = FetchType.LAZY)
  private ProcessStepDefinition processStepDefinition;

  @ElementCollection
  @CollectionTable(name = "ProcessMandatoryFieldsForm", joinColumns = @JoinColumn(name = "ProcessMandatoryFieldsDefinition_id", referencedColumnName = "id"))
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private Set<MandatoryFieldsEnum> mandatoryFields;

  @ManyToMany
  @JoinTable(name = "Process_Dynamic_Mandatory_Fields_Definition", joinColumns = @JoinColumn(name = "PROCESS_MF_ID"), inverseJoinColumns = @JoinColumn(name = "DYNAMIC_ICAPPROVAL_ID"))
  private List<ICApprovalInstrumentType> dynamicICApprovalMandatoryFields;
  @ManyToMany
  @JoinTable(name = "Process__SubICApproval_Mandatory_Field_Definition", joinColumns = @JoinColumn(name = "PROCESS_MF_ID"), inverseJoinColumns = @JoinColumn(name = "DYNAMIC_SUB_ICAPPROVAL_ID"))
  private List<Parameter> dynamicSubICApprovalMandatoryFields;

  @ManyToMany
  @JoinTable(name = "Process_DynamicKeyDate_Mandatory_Fields_Definition", joinColumns = @JoinColumn(name = "PROCESS_MF_ID"), inverseJoinColumns = @JoinColumn(name = "DYNAMIC_KEY_DATE_ID"))
  private List<CompanyKeyDateParameter> dynamicCompanyKeyDatesMandatoryFields;

  @ManyToMany
  @JoinTable(name = "Process_DynamicDealMainTerms_Mandatory_Fields_Definition", joinColumns = @JoinColumn(name = "PROCESS_MF_ID"), inverseJoinColumns = @JoinColumn(name = "DYNAMIC_DEAL_MAIN_TERM_ID"))
  private List<Parameter> dynamicDealMainTermMandatoryFields;
  @ManyToMany
  @JoinTable(name = "ProcessMandatoryFieldsForm_Preparers", joinColumns = @JoinColumn(name = "PROCESS_MF_ID"), inverseJoinColumns = @JoinColumn(name = "PREPARER_ID"))
  private List<TeamMember> assignees;

  @ManyToMany
  @JoinTable(name = "ProcessMandatoryFieldsForm_validators", joinColumns = @JoinColumn(name = "PROCESS_MF_ID"), inverseJoinColumns = @JoinColumn(name = "VALIDATOR_ID"))
  private List<TeamMember> validators;

  @ManyToMany
  @JoinTable(name = "Process_CustomKeyFigures_Mandatory_Fields_Definition", joinColumns = @JoinColumn(name = "PROCESS_MF_ID"), inverseJoinColumns = @JoinColumn(name = "CUSTOM_KEY_FIGURE_ID"))
  private List<OverviewFields> customKeyFigureFields;

  @ManyToMany
  @JoinTable(name = "Process_CustomValuationAtEntry_Mandatory_Fields_Definition", joinColumns = @JoinColumn(name = "PROCESS_MF_ID"), inverseJoinColumns = @JoinColumn(name = "CUSTOM_VALUATION_AT_ENTRY_ID"))
  private List<OverviewFields> customValuationAtEntryFields;

  @ManyToMany
  @JoinTable(name = "Process_CustomOtherDealInfos_Mandatory_Fields_Definition", joinColumns = @JoinColumn(name = "PROCESS_MF_ID"), inverseJoinColumns = @JoinColumn(name = "CUSTOM_OTHER_DEAL_INFO_ID"))
  private List<OverviewFields> customOtherDealInfoFields;

  @ManyToMany
  @JoinTable(name = "Process_CustomDealOverviewFields_Mandatory_Fields_Definition", joinColumns = @JoinColumn(name = "PROCESS_MF_ID"), inverseJoinColumns = @JoinColumn(name = "CUSTOM_DEAL_OVERVIEW_ID"))
  private List<OverviewFields> customDealOverviewFields;

  public ProcessMandatoryFieldsDefinition() {
    mandatoryFields = new HashSet<>();
    dynamicICApprovalMandatoryFields = new ArrayList<>();
    dynamicSubICApprovalMandatoryFields = new ArrayList<>();
    dynamicCompanyKeyDatesMandatoryFields = new ArrayList<>();
    customKeyFigureFields = new ArrayList<>();
    customValuationAtEntryFields = new ArrayList<>();
    dynamicDealMainTermMandatoryFields = new ArrayList<>();
    customOtherDealInfoFields = new ArrayList<>();
    customDealOverviewFields = new ArrayList<>();
    assignees = new ArrayList<>();
    validators = new ArrayList<>();
  }


  /* public List<Parameter> getDealMainTermsMandatoryFields() {
     return dynamicDealMainTermMandatoryFields;
   }
 */
 /* public void setDealMainTermsMandatoryFields(List<Parameter> dealMainTermsMandatoryFields) {
    this.dynamicDealMainTermMandatoryFields = dealMainTermsMandatoryFields;
  }*/

  @Override
  public final boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null) {
      return false;
    }
    Class<?> oEffectiveClass =
        o instanceof HibernateProxy hp ? hp.getHibernateLazyInitializer()
            .getPersistentClass() : o.getClass();
    Class<?> thisEffectiveClass =
        this instanceof HibernateProxy hp ? hp.getHibernateLazyInitializer()
            .getPersistentClass() : this.getClass();
    if (thisEffectiveClass != oEffectiveClass) {
      return false;
    }
    ProcessMandatoryFieldsDefinition that = (ProcessMandatoryFieldsDefinition) o;
    return getId() != null && Objects.equals(getId(), that.getId());
  }

  @Override
  public final int hashCode() {
    return this instanceof HibernateProxy hp ? hp.getHibernateLazyInitializer().getPersistentClass().hashCode()
        : getClass().hashCode();
  }
}
