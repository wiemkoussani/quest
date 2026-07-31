package com.africinvest.erp.domain.esg;

import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.parameter.SynonymParameter;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ESGActionPlan implements OwnedEntityDealOrFundRelated {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String deliverable;

  @Column(columnDefinition = "TEXT")
  private String correctiveAction;

  @Column(columnDefinition = "TEXT")
  private String comment;

  @ManyToOne
  private SynonymParameter completionIndicator;

  @ManyToOne
  private Company company;

  @Column
  private Date creationDate;

  @OneToMany(fetch = FetchType.LAZY)
  private List<ESGActionPlanHistory> history = new ArrayList<ESGActionPlanHistory>();

  @ManyToOne
  private Parameter standardPerformance;

  @Column
  private Date plannedStartDate;

  @Column
  private Date plannedCompletionDate;

  @Column
  private Double progress;


  @Column(name = "responsible")
  private String otherResponsible;

  @Deprecated(since = "09-03-2023, use responsible Category instead")
  @ManyToMany
  @JoinTable(name = "ESGActionPlan_Responsibles", joinColumns = @JoinColumn(name = "ESGActionPlan_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "responsibles_id", referencedColumnName = "id"))
  private List<Parameter> responsibles = new ArrayList<>();

  @ManyToOne
  private Parameter responsibleCategory;

  @Column
  private Date reviewDate;

  @ManyToOne
  private Parameter severity;

  @OneToMany
  private List<Document> documents = new ArrayList<Document>();

  @Column
  private String plannedCompletionDateState;

  @ManyToOne(fetch = FetchType.LAZY)
  private Location concernedCountry;

  @Column(columnDefinition = "TEXT")
  private String issue;

  @Column
  private Double resourcesOpEx;

  @Column
  private Double resourcesCapEx;

  @Column
  @org.hibernate.annotations.Generated
  private Integer finding;

  @ManyToOne
  private ActionPlanCategoryParameter actionPlanCategory;

  @ManyToOne
  private Parameter quarterProgress;

  @Column
  private Double expectedCost;

  @Column
  private Date realStartDate;

  @Column
  private Date realEndDate;

  @Column(columnDefinition = "TEXT")
  private String benefitsForCompany;

  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(
      name = "CONTACTS_USERS_RESPONSIBLES",
      joinColumns = @JoinColumn(name = "ACTION_PLAN_ID", referencedColumnName = "id"),
      inverseJoinColumns = @JoinColumn(name = "RESPONSIBLE_ID", referencedColumnName = "id")
  )
  private List<AfricinvestEntity> responsiblesIdentities;

  @Deprecated(since = "09-03-2023, use responsible Category instead")
  public List<Parameter> getResponsibles() {
    return responsibles;
  }

  @Deprecated(since = "09-03-2023, use responsible Category instead")
  public void setResponsibles(List<Parameter> responsibles) {
    this.responsibles = responsibles;
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    return null;
  }

  @Override
  public List<Deal> getDeals() {
    List<Deal> deals = new ArrayList<>();
    if (company != null) {
      List<Deal> companyDeals = company.getDeals();
      if (companyDeals != null) {
        deals.addAll(companyDeals);
      }
    }
    return deals;
  }

  @Override
  public List<Fund> getFunds() {
    return null;
  }
}
