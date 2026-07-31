package com.africinvest.erp.domain.relations;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.utils.annotations.EnumField;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import jakarta.persistence.*;
import java.util.Arrays;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Audited
@Entity
@RuleEntity(show = false)
public class DynamicLink extends GenericDynamicLink {

  @ManyToOne
  private Company company;

  @ManyToOne
  private Contact contact;

  @ManyToOne
  private Deal deal;

  @ManyToOne
  private Fund fund;

  @ManyToOne
  private Investor investor;

  @ManyToOne
  private AIUser user;

  @ManyToOne
  private FundRaising fundRaising;

  @Deprecated
  @RuleField(show = false)
  private String linkType;

  @RuleField
  @EnumField
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private LinkTypeScopeEnum linkScopeType;

  /**
   * the relation owner
   */
  @RuleField(name = "Entity")
  @OneToOne
  private AfricinvestEntitySummary entitySummary;

  @OneToOne
  private FundContacts fundContacts;
  @RuleField(show = false)
  private String linkSubType;
  private String typeIdentifier;
  private boolean relationRelated = false;


  @RuleField
  @EnumField
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private LinkTypeEnum linkSubScopeType;

  public DynamicLink(Company company, AfricinvestEntitySummary entitySummary, String linkType, String linkSubType, String entityName,
      AfricinvestEntityEnumType entityType, String typeIdentifier) {
    this.typeIdentifier = typeIdentifier;
    this.company = company;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.updateEnum();
  }

  public DynamicLink(Contact contact, AfricinvestEntitySummary entitySummary, String linkType, String linkSubType, String entityName,
      AfricinvestEntityEnumType entityType, String typeIdentifier) {
    this.typeIdentifier = typeIdentifier;
    this.contact = contact;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.updateEnum();
  }

  public DynamicLink(Contact contact, AfricinvestEntitySummary entitySummary, String linkType, String linkSubType, String entityName,
      AfricinvestEntityEnumType entityType, String typeIdentifier, boolean relationRelated) {
    this.typeIdentifier = typeIdentifier;
    this.contact = contact;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.relationRelated = relationRelated;
    this.updateEnum();
  }

  public DynamicLink(Fund fund, AfricinvestEntitySummary entitySummary, String linkType, String linkSubType, String entityName,
      AfricinvestEntityEnumType entityType, String typeIdentifier) {
    this.typeIdentifier = typeIdentifier;
    this.fund = fund;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.updateEnum();
  }

  public DynamicLink(Investor investor, AfricinvestEntitySummary entitySummary, String linkType, String linkSubType, String entityName,
      AfricinvestEntityEnumType entityType, String typeIdentifier) {
    this.typeIdentifier = typeIdentifier;
    this.investor = investor;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.updateEnum();
  }

  public DynamicLink(AIUser user, AfricinvestEntitySummary entitySummary, String linkType, String linkSubType, String entityName,
      AfricinvestEntityEnumType entityType, String typeIdentifier, boolean relationRelated) {
    this.typeIdentifier = typeIdentifier;
    this.user = user;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.relationRelated = relationRelated;
    this.updateEnum();
  }

  public DynamicLink(FundRaising fundRaising, AfricinvestEntitySummary entitySummary, String linkType, String linkSubType,
      String entityName, AfricinvestEntityEnumType entityType, String typeIdentifier) {
    this.typeIdentifier = typeIdentifier;
    this.fundRaising = fundRaising;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.updateEnum();
  }

  public DynamicLink(AfricinvestEntitySummary entitySummary, String linkType, String linkSubType, String entityName,
      AfricinvestEntityEnumType entityType, String typeIdentifier) {
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.typeIdentifier = typeIdentifier;
    this.updateEnum();
  }

  public DynamicLink(String typeIdentifier, Deal deal, AfricinvestEntitySummary entitySummary, String linkType, String linkSubType,
      String entityName, AfricinvestEntityEnumType entityType) {
    this.typeIdentifier = typeIdentifier;
    this.deal = deal;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.updateEnum();
  }

  public DynamicLink() {
  }

  public DynamicLink(FundContacts fundContacts, Investor investor, Fund fund, AfricinvestEntitySummary entitySummary, String linkType,
      String linkSubType, String entityName, AfricinvestEntityEnumType entityType, String typeIdentifier) {
    this.fundContacts = fundContacts;
    this.fund = fund;
    this.typeIdentifier = typeIdentifier;
    this.investor = investor;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.updateEnum();
  }

  public DynamicLink(FundContacts fundContacts, Contact contact, Fund fund, AfricinvestEntitySummary entitySummary, String linkType,
      String linkSubType, String entityName, AfricinvestEntityEnumType entityType, String typeIdentifier) {
    this.fundContacts = fundContacts;
    this.typeIdentifier = typeIdentifier;
    this.contact = contact;
    this.fund = fund;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.updateEnum();
  }

  public DynamicLink(FundContacts fundContacts, Contact contact, Investor investor, AfricinvestEntitySummary entitySummary, String linkType,
      String linkSubType, String entityName, AfricinvestEntityEnumType entityType, String typeIdentifier) {
    this.fundContacts = fundContacts;
    this.typeIdentifier = typeIdentifier;
    this.contact = contact;
    this.investor = investor;
    this.entitySummary = entitySummary;
    this.setLinkType(linkType);
    this.linkSubType = linkSubType;
    this.setEntityName(entityName);
    this.setEntityType(entityType);
    this.updateEnum();
  }

  public void setLinkType(String linkType) {
    this.linkType = linkType;
    this.setLinkScopeType(Arrays.stream(LinkTypeScopeEnum.values())
        .filter(linkTypeScopeEnum -> linkTypeScopeEnum.getLabelKey().equals(linkType)).findFirst().orElse(null));
  }

  public void setLinkSubType(String linkSubType) {
    this.linkSubType = linkSubType;
    this.linkSubScopeType = Arrays.stream(LinkTypeEnum.values())
        .filter(linkTypeScopeEnum -> linkTypeScopeEnum.getLabelKey().equals(linkSubType)).findFirst().orElse(null);
    if (this.getLinkScopeType() == null && linkSubScopeType != null) {
      this.setLinkScopeType(this.linkSubScopeType.getParentLinkType());
    }

  }

  //This function is temporarily implemented, it will be removed once linkType and linkSubType are removed
  public void updateEnum() {
    this.setLinkScopeType(Arrays.stream(LinkTypeScopeEnum.values())
        .filter(linkTypeScopeEnum -> linkTypeScopeEnum.getLabelKey().equals(getLinkType())).findFirst().orElse(null));
    this.linkSubScopeType = Arrays.stream(LinkTypeEnum.values())
        .filter(linkTypeScopeEnum -> linkTypeScopeEnum.getLabelKey().equals(linkSubType)).findFirst().orElse(null);
    if (this.linkSubScopeType != null && this.getLinkScopeType() == null) {
      this.setLinkScopeType(this.linkSubScopeType.getParentLinkType());
    }
  }

}
