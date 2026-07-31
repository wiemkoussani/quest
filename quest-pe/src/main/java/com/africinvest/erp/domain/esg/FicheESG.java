package com.africinvest.erp.domain.esg;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Enhancement;
import com.africinvest.erp.domain.deal.Incident;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.utils.annotations.RuleEntity;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@RuleEntity(customFieldScopes = {SubModuleScopeEnum.ESG_SNAPSHOT}, show = false)
@Getter
@Setter
public class FicheESG {

  @Column
  private Date actionPlanDate;

  @Deprecated(since = "since 22-02-2023,  Use apsValuation instead")
  @Embedded
  private APS aps; //Use apsValuation instead

  @OneToOne(cascade = CascadeType.ALL)
  private APSValuation apsValuation;

  @Column
  private String dropboxLink;

  @Embedded
  private ASDG asdg;

  @OneToOne(targetEntity = Company.class, mappedBy = "ficheESG")
  private Company company;

  @OneToMany(targetEntity = Certification.class)
  @JoinTable(name = "FICHEESG_CERTIFICATION", joinColumns = @JoinColumn(name = "FICHEESG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "CERTIFICATION_ID", referencedColumnName = "id"))
  private List<Certification> certifications;

  @ManyToMany(targetEntity = Contact.class)
  @JoinTable(name = "FICHEESG_CONTACTS", joinColumns = @JoinColumn(name = "FICHEESG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "CONTACT_ID", referencedColumnName = "id"))
  private List<Contact> contacts;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter eAndgCategory;

  @OneToMany(targetEntity = Enhancement.class)
  @JoinTable(name = "FICHEESG_ENHANCEMENTS", joinColumns = @JoinColumn(name = "FICHEESG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ENHANCEMENT_ID", referencedColumnName = "id"))
  private List<Enhancement> enhancements;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date investmentDate;

  @OneToMany(targetEntity = Incident.class)
  @JoinTable(name = "FICHEESG_INCIDENTS", joinColumns = @JoinColumn(name = "FICHEESG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INCIDENT_ID", referencedColumnName = "id"))
  private List<Incident> incidents;

  @Column
  private Double kmFromCapital;

  @Column
  private String posInFund;

  @Column(columnDefinition = "TEXT")
  private String developmentImpactStory;

  @OneToMany(targetEntity = RiskRating.class)
  @JoinTable(name = "FICHEESG_RISKRAITINGS", joinColumns = @JoinColumn(name = "FICHEESG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "RISKRAITING_ID", referencedColumnName = "id"))
  private List<RiskRating> riskRatings;

  @Column
  private String towns;

  @OneToMany(targetEntity = Visit.class)
  @JoinTable(name = "FICHEESG_VISITS", joinColumns = @JoinColumn(name = "FICHEESG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "VISIT_ID", referencedColumnName = "id"))
  private List<Visit> visitHistory;

  @OneToMany
  private List<Document> documents;

  @Column
  private Integer numberOfSites;

  @OneToMany(targetEntity = SiteLocation.class)
  @JoinTable(name = "FICHEESG_SITELOCATION", joinColumns = @JoinColumn(name = "FICHEESG_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SITELOCATION_ID", referencedColumnName = "id"))
  private List<SiteLocation> sitesLocation;

  @Column
  private String otherPrimaryMarket;

  @Embedded
  private RiskLevels riskLevels;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter actionPlanStatus;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter scoringAtEntry;

  @Column(columnDefinition = "TEXT")
  private String scoringAtEntryCustom;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter currentScoring;

  @Column(columnDefinition = "TEXT")
  private String currentScoringCustom;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter gradeAtEntry;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter currentGrade;

  @NotAudited
  @OneToOne
  private SubmittedForm submittedForm;

  public FicheESG() {
    this.certifications = new ArrayList<Certification>();
    this.contacts = new ArrayList<Contact>();
    this.enhancements = new ArrayList<Enhancement>();
    this.incidents = new ArrayList<Incident>();
    this.riskRatings = new ArrayList<RiskRating>();
    this.visitHistory = new ArrayList<Visit>();
    this.documents = new ArrayList<Document>();
    this.sitesLocation = new ArrayList<SiteLocation>();
  }
}
