package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.parameter.OverviewFieldsStatusConfiguration;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import java.util.Objects;
import java.util.Set;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@RuleEntity(show = false)
@Entity
@Audited
@Getter
@Setter
public class Status {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @RuleField
  @Column
  private String label;

  @Column(name = "status_rank")
  private Integer rank;

  @OneToOne
  @JoinColumn(name = "ORIGINAL_STATUS_ID")
  private Status originalStatus;

  @Column
  private String color;

  @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE, mappedBy = "status")
  private Set<OverviewFieldsStatusConfiguration> overviewFieldsStatusConfigurations;


  private DealStatusEnum relatedConcreteStatus;

  private boolean deletable = true;


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Status)) {
      return false;
    }
    Status status = (Status) o;
    return Objects.equals(getId(), status.getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId());
  }
}
