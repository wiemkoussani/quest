package com.africinvest.erp.domain.crm;

import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.general.StaticCategory;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.Relation;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.relations.BidirectionalRelation;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.service.quartzMail.IMailReceiver;
import com.africinvest.utils.annotations.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.*;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.JoinFormula;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.javers.core.metamodel.annotation.DiffIgnore;

@RuleEntity(customFieldScopes = {
    SubModuleScopeEnum.CONTACT_PROFILE}, converter = @EntityConverter(converterClass = ContactMapper.class, converterFunctionName = "contactToContactGridDto"))
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Audited
@Getter
@Setter
public class Contact extends AfricinvestEntity implements IMailReceiver, OwnedEntity {


  @Deprecated
  @Column
  private String address;

  @ManyToMany(targetEntity = Activity.class, mappedBy = "extParticipants", fetch = FetchType.LAZY)
  private List<Activity> activities;

  @Column(columnDefinition = "TEXT")
  private String background;

  @ManyToMany(targetEntity = Location.class)
  @JoinTable(
      name = "CONTACT_COUNTRIES",
      joinColumns = @JoinColumn(name = "CONTACT_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "COUNTRY_ID", referencedColumnName = "id"))
  private List<Location> countries;

  @Column
  private boolean exclusivePhone;
  @Column
  private boolean exclusiveMail;
  @Column
  private Date creationDate;

  @RuleField(entityTypes = AIUser.class)
  @TypeIs(classes = AIUser.class)
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(
      name = "CONTACT_CONTACTOWNERS",
      joinColumns = @JoinColumn(name = "CONTACT_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "CONTACTOWNER_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> contactOwner;

  @ManyToMany(targetEntity = AfricinvestEntitySummary.class)
  @JoinTable(
      name = "CONTACT_CONTACTOWNERS_SHORTCUTS",
      joinColumns = @JoinColumn(name = "CONTACT_ID", referencedColumnName = "id"),
      inverseJoinColumns =
      @JoinColumn(name = "CONTACTOWNER_SHORTCUT_ID", referencedColumnName = "id"))
  private List<AfricinvestEntitySummary> contactOwnerShortcut;

  @Column(columnDefinition = "boolean default false")
  private boolean disabled;

  @TypeIs(classes = {Company.class, Investor.class})
  @RuleField(entityTypes = {Company.class, Investor.class})
  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity employee;

  @ManyToOne
  private AfricinvestEntitySummary employerShortcut;

  @Column
  private String firstName;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private FatcaStatusEnum fatcaStatusType;

  @Column(columnDefinition = "TEXT")
  private String fatcaDescription;

  @Column
  private boolean haveReputationIssues;

  @Column
  private String howDoWeMeet;

  @Column
  private Boolean isPep;

  @Column(columnDefinition = "TEXT")
  private String issuesDescription;

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter importance;

  @TypeIs(classes = {Contact.class, AIUser.class})
  @RuleField(entityTypes = {Contact.class, AIUser.class})
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "CONTACT_INTRODUCERS", joinColumns = @JoinColumn(name = "CONTACT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INTRODUCER_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> introducers;

  @ManyToMany(targetEntity = AfricinvestEntitySummary.class)
  @JoinTable(
      name = "ContactTags",
      joinColumns = @JoinColumn(name = "CONTACT_ID", referencedColumnName = "id"),
      inverseJoinColumns =
      @JoinColumn(name = "AFRICINVESTENTITYSUMMARY_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntitySummary> tags;

  @Column
  private Date introducedDate;

  @Column
  private String jobTitle;

  @ManyToOne
  @RuleField(parameterTypes = {ParameterTypeEnum.CONTACT_JOB})
  private Parameter job;

  @Column
  private boolean linkedToPrivateEquity;

  @Column
  private boolean linkedToSFC;

  @Column
  private String linkedInLink;

  @Column
  private String instagramLink;

  @Column
  private String whatsappNumber;

  @Column
  private String pepDescription;

  @RuleField(operators = {"none"})
  @FollowsRule
  @OneToOne(mappedBy = "contact", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST,
      CascadeType.REMOVE})
  private KycContact kyc;

  @Column
  private String lastName;

  @OneToMany(
      targetEntity = ContactInfo.class,
      cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
  private List<ContactInfo> info;

  @Deprecated
  @ElementCollection(fetch = FetchType.LAZY)
  @Cascade(value = org.hibernate.annotations.CascadeType.REMOVE)
  private List<String> mails;

  @Column
  private String mainMail;

  @Column
  private String mainPhone;

  @Deprecated
  @ElementCollection(fetch = FetchType.LAZY)
  @Cascade(value = org.hibernate.annotations.CascadeType.REMOVE)
  private List<String> phones;

  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity parentGroup;

  @OneToMany(targetEntity = Document.class, mappedBy = "contact")
  private List<Document> documents;


  @Deprecated
  @OneToMany(targetEntity = Relation.class, orphanRemoval = true, cascade = {
      CascadeType.ALL}, mappedBy = "relationOwner")
  private Set<Relation> relations;

  @OneToMany
  private Set<BidirectionalRelation> bidirectionalRelations;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter status;

  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "CONTACT_LINKEDTO", joinColumns = @JoinColumn(name = "CONTACT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "LINKEDTO_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> linkedTo;

  @ManyToMany(targetEntity = Parameter.class)
  @JoinTable(name = "CONTACT_LINKEDTO_PARAMETERS", joinColumns = @JoinColumn(name = "CONTACT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PARAMETER_ID", referencedColumnName = "id"))
  private List<Parameter> linkedToParameters;

  @ManyToMany(mappedBy = "followedContacts")
  private List<AIUser> followers;

  @OneToOne
  private Document profilePicture;

  @OneToOne
  private Document businessCard;

  @FollowsRule
  @RuleField(entityName = "address")
  @OneToMany(
      mappedBy = "contact",
      cascade = {CascadeType.REMOVE})
  private List<Address> addresses;

  @OneToOne
  private SubmittedForm submittedForm;
  // audit related members
  @Column
  private Boolean auditRelated = false;
  //  @RuleField
  @EnumField
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private AfricinvestEntityCategoryEnum category = AfricinvestEntityCategoryEnum.OTHER;

  @NotAudited
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinFormula("(SELECT i.id FROM investor i WHERE i.investorEntity_id = id)")
  private Investor investor;

  @Column
  private String cinPassport;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter nationality;

  @RuleField(operators = {"none"})
  @FollowsRule
  @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private Set<StaticCategory> categories;

  @NotAudited
  @RuleField(operators = {"none"})
  @FollowsRule
  @OneToMany(fetch = FetchType.LAZY, mappedBy = "contact")
  private Set<DynamicLink> dynamicLinks;

  @DiffIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  private Office office;

  public Contact() {
    super();
    super.entityType = AfricinvestEntityEnumType.CONTACT;
    this.activities = new ArrayList<>();
    this.countries = new ArrayList<>();
    this.introducers = new ArrayList<>();
    this.mails = new ArrayList<>();
    this.phones = new ArrayList<>();
    this.info = new ArrayList<>();
    this.relations = new HashSet<>();
    this.linkedTo = new ArrayList<>();
    this.followers = new ArrayList<>();
    this.info = new ArrayList<>();
    this.tags = new HashSet<>();
    this.contactOwner = new ArrayList<>();
    this.contactOwnerShortcut = new ArrayList<>();
    this.addresses = new ArrayList<>();
    this.creationDate = new Date();
    this.documents = new ArrayList<>();
    this.linkedToParameters = new ArrayList<>();
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof Contact contact && contact.getId() != null && contact.id.equals(this.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  public String getFullName() {
    return this.firstName + " " + this.lastName;
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    return contactOwner.stream().collect(Collectors.toSet());
  }
}
