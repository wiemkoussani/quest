package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.parameter.Parameter;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "ICApprovalInstrumentType", uniqueConstraints = @UniqueConstraint(columnNames = {
    "value", "active"}))
@Audited
@Getter
@Setter
public class ICApprovalInstrumentType {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active;

  @Column(name = "value")
  private String value;

  @Column
  private Integer sortRank;

  @Column(name = "hasFcy", columnDefinition = "boolean default true")
  private boolean hasFcy;

  @OneToMany(targetEntity = Parameter.class, cascade = CascadeType.ALL)
  private Set<Parameter> subInstrumentType;

  public ICApprovalInstrumentType() {
    this.subInstrumentType = new HashSet<Parameter>();
  }
}
