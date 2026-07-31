package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import java.util.List;
import java.util.Set;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class TransitionItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "SOURCE_ID")
  private Status source;

  @ManyToOne
  @JoinColumn(name = "DESTINATION_ID")
  private Status destination;

  @ManyToOne
  @JoinColumn(name = "SNAPSHOT_ID")
  private TransitionSnapshot transitionSnapshot;

  @ElementCollection
  @CollectionTable(name = "MandatoryFields", joinColumns = @JoinColumn(name = "TransitionItem_id", referencedColumnName = "id"))
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private Set<MandatoryFieldsEnum> mandatoryFields;

  @ManyToMany
  @JoinTable(name = "TransitionItem_DynamicMandatoryFields", joinColumns = @JoinColumn(name = "TRANSITION_ITEM_ID"), inverseJoinColumns = @JoinColumn(name = "DYNAMIC_ICAPPROVAL_ID"))
  private List<ICApprovalInstrumentType> dynamicICApprovalMandatoryFields;

  @ManyToMany
  @JoinTable(name = "TransitionItem_SubICApprovalMandatoryField", joinColumns = @JoinColumn(name = "TRANSITION_ITEM_ID"), inverseJoinColumns = @JoinColumn(name = "DYNAMIC_SUB_ICAPPROVAL_ID"))
  private List<Parameter> dynamicSubICApprovalMandatoryFields;

  @ManyToMany
  @JoinTable(name = "TransitionItem_TeamMember", joinColumns = @JoinColumn(name = "TRANSITION_ITEM_ID"), inverseJoinColumns = @JoinColumn(name = "TEAM_MEMBER_ID"))
  private List<TeamMember> validators;

  @ManyToOne
  private ProcessDefinition processDefinition;

  @ManyToOne()
  @JoinColumn(name = "CHECKLIST_INSTANCE_ID")
  private ChecklistInstance checklistInstance;

  @ManyToMany
  @JoinTable(name = "TransitionItem_DynamicKeyDateMandatoryFields", joinColumns = @JoinColumn(name = "TRANSITION_ITEM_ID"), inverseJoinColumns = @JoinColumn(name = "DYNAMIC_KEY_DATE_ID"))
  private List<CompanyKeyDateParameter> companyKeyDateMandatoryFields;

  @ManyToMany
  @JoinTable(name = "TransitionItem_DynamicDealMainTermsMandatoryFields", joinColumns = @JoinColumn(name = "TRANSITION_ITEM_ID"), inverseJoinColumns = @JoinColumn(name = "DYNAMIC_DEAL_MAIN_TERM_ID"))
  private List<Parameter> dealMainTermsMandatoryFields;

  @ManyToMany
  @JoinTable(name = "TransitionItem_CustomKeyFigures", joinColumns = @JoinColumn(name = "TRANSITION_ITEM_ID"), inverseJoinColumns = @JoinColumn(name = "CUSTOM_KEY_FIGURE_ID"))
  private List<OverviewFields> customKeyFigureFields;

  @ManyToMany
  @JoinTable(name = "TransitionItem_CustomValuationAtEntry", joinColumns = @JoinColumn(name = "TRANSITION_ITEM_ID"), inverseJoinColumns = @JoinColumn(name = "CUSTOM_VALUATION_AT_ENTRY_ID"))
  private List<OverviewFields> customValuationAtEntryFields;

  @ManyToMany
  @JoinTable(name = "TransitionItem_CustomOtherDealInfos", joinColumns = @JoinColumn(name = "TRANSITION_ITEM_ID"), inverseJoinColumns = @JoinColumn(name = "CUSTOM_OTHER_DEAL_INFO_ID"))
  private List<OverviewFields> customOtherDealInfoFields;

  @ManyToMany
  @JoinTable(name = "TransitionItem_CustomDealOverviewFields", joinColumns = @JoinColumn(name = "TRANSITION_ITEM_ID"), inverseJoinColumns = @JoinColumn(name = "CUSTOM_DEAL_OVERVIEW_ID"))
  private List<OverviewFields> customDealOverviewFields;

  public TransitionItem() {
  }

  public TransitionItem(Status source, Status destination, TransitionSnapshot transitionSnapshot,
      Set<MandatoryFieldsEnum> mandatoryFields, List<TeamMember> validators,
      ChecklistInstance checklistInstance,
      ProcessDefinition processDefinition,
      List<ICApprovalInstrumentType> dynamicICApprovalMandatoryFields,
      List<Parameter> dynamicSubICApprovalMandatoryFields) {
    this.id = null;
    this.source = source;
    this.destination = destination;
    this.transitionSnapshot = transitionSnapshot;
    this.mandatoryFields = mandatoryFields;
    this.validators = validators;
    this.checklistInstance = checklistInstance;
    this.processDefinition = processDefinition;
    this.dynamicICApprovalMandatoryFields = dynamicICApprovalMandatoryFields;
    this.dynamicSubICApprovalMandatoryFields = dynamicSubICApprovalMandatoryFields;
  }
}
