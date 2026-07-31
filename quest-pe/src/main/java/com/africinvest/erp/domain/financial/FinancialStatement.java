package com.africinvest.erp.domain.financial;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.enumerations.FinancialStatementTypeEnum;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Audited
@Getter
@Setter
public class FinancialStatement {

  @Id
  @GeneratedValue(
      generator = "FinancialStatementSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "FinancialStatementSequence",
      allocationSize = 10
  )
  protected Long id;

  @Column
  private Date issueDate;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private FinancialStatementTypeEnum type;

  @ManyToOne(fetch = FetchType.LAZY)
  private Fund fund;

  public FinancialStatement() {
  }
}
