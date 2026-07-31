package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.MetricTemplateInstanceReviewDto;
import java.util.Date;
import java.util.Objects;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class MetricTemplateInstanceReview {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser reviewer;

  private String reviewerGhost;

  @ManyToOne(fetch = FetchType.LAZY)
  private MetricTemplateInstance metricTemplateInstance;

  @OneToOne(fetch = FetchType.LAZY)
  private TemplateData templateData;

  @Column
  private String description;

  @Column
  private Date date;

  @Column
  private Date creationDate;

  public MetricTemplateInstanceReview() {
    this.creationDate = new Date();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof MetricTemplateInstanceReview)) {
      return false;
    }
    MetricTemplateInstanceReview that = (MetricTemplateInstanceReview) o;
    return Objects.equals(getId(), that.getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId());
  }

  public void updateDateAndDescription(MetricTemplateInstanceReviewDto reviewDto) {
    setDate(reviewDto.getDate());
    setDescription(reviewDto.getDescription());
  }
}
