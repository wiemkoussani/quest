package com.africinvest.erp.domain.fund;


import com.africinvest.erp.domain.parameter.CashflowFields;
import java.util.List;
import java.util.Set;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter

public class CashflowFieldValues {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private CashflowFields cashflowField;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @BatchSize(size = 50)
  private List<CashflowFieldSingularValue> values;
}
