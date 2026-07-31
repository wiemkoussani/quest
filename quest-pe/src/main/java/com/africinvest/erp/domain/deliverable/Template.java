package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.TemplateDisplayModeEnum;
import jakarta.persistence.*;
import java.util.Date;
import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.Audited;

@Entity
@BatchSize(size = 20)
@Audited
@Getter
@Setter
public class Template {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String name;

  @Column
  private String description;

  @Column
  private Date creationTime;

  @ManyToOne
  private Parameter categoryParam;

  @Enumerated(EnumType.STRING)
  private TemplateDisplayModeEnum displayMode;

  @OneToOne(fetch = FetchType.LAZY)
  private SpecificMetricMeta specificMetricMeta;

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Template template = (Template) o;
    return Objects.equals(id, template.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
