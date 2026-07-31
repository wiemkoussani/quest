package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.Objects;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DealSource {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity source;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter sourceType;

  public DealSource(AfricinvestEntity source, Parameter sourceType) {
    this.source = source;
    this.sourceType = sourceType;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DealSource that = (DealSource) o;
    return Objects.equals(id, that.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
