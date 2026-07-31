package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.Objects;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Embeddable
@Audited
@Getter
@Setter
public class TemplatePeriod {

  @OneToOne
  private Template template;

  @Column
  private String period;

  @OneToOne
  private OrderedParameter scenario;

  @ManyToOne
  private Parameter category;

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof TemplatePeriod)) {
      return false;
    }
    TemplatePeriod that = (TemplatePeriod) o;
    return Objects.equals(getTemplate().getId(), that.getTemplate().getId())
        && Objects.equals(getPeriod(), that.getPeriod())
        && Objects.equals(getScenario().getId(), that.getScenario().getId())
        && Objects.equals(getCategory().getId(), that.getCategory().getId());
  }

  @Override
  public int hashCode() {
    return Objects.hash(getTemplate(), getPeriod(), getScenario(), getCategory());
  }
}
