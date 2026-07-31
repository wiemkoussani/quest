package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.MetricPeriodMarkEnum;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.LastModifiedDate;

@Entity
@Audited
@Getter
@Setter
public class MetricTemplateInstance implements OwnedEntityDealOrFundRelated {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(targetEntity = Company.class, fetch = FetchType.LAZY)
  private Company company;

  @ManyToOne(targetEntity = Parameter.class, fetch = FetchType.LAZY)
  private Parameter categoryParam;

  @Embedded
  private Period period;

  @OneToOne(fetch = FetchType.LAZY)
  @Cascade({CascadeType.PERSIST, CascadeType.DELETE})
  private TemplateData templateData;

  @ManyToOne(fetch = FetchType.LAZY)
  private Template template;

  @ManyToOne(fetch = FetchType.LAZY)
  private TemplateInstance templateInstance;

  @OneToOne(fetch = FetchType.LAZY)
  private Document document;

  @ManyToOne(fetch = FetchType.LAZY)
  private TemplateInstance originalTemplateInstance;

  @BatchSize(size = 20)
  @OneToMany(mappedBy = "metricTemplateInstance", orphanRemoval = true)
  private List<MetricTemplateInstanceReview> reviews = new ArrayList<>();

  @Column
  private Date creationDate = new Date();

  @Column
  private Date date = new Date();

  @LastModifiedDate
  private LocalDateTime updatedAt;

  @Enumerated(EnumType.STRING)
  private MetricPeriodMarkEnum mark;

  public MetricTemplateInstance(Parameter category, Company company, Period period,
      TemplateData templateData) {
    this.categoryParam = category;
    this.period = period;
    this.templateData = templateData;
    this.company = company;
  }

  public MetricTemplateInstance(TemplateData templateData, Period period, Parameter category,
      Company company) {
    this.categoryParam = category;
    this.company = company;
    this.period = period;
    this.templateData = templateData;
    this.template = templateData.getTemplateInstance().getTemplate();
  }

  public MetricTemplateInstance() {
  }

  public boolean hasReviews() {
    return !this.getReviews().isEmpty();
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    return null;
  }

  @Override
  public List<Deal> getDeals() {
    List<Deal> deals = new ArrayList<>();
    if (company != null) {
      if (company.getDeals() != null) {
        deals.addAll(company.getDeals());
      }
    }
    return deals;
  }

  @Override
  public List<Fund> getFunds() {
    List<Fund> funds = new ArrayList<>();
    return funds;
  }

  public MetricTemplateInstanceReview getLastReview() {
    if (this.getReviews().size() > 0) {
      return this.getReviews().stream().max(
          (review1, review2) -> review1.getDate().compareTo(review2.getDate())
      ).orElse(null);
    }
    return null;
  }
}
