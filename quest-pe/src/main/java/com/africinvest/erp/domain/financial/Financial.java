package com.africinvest.erp.domain.financial;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.FinancialType;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.EntryOrExitEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Audited
@Getter
@Setter
public class Financial {

  @Id
  @GeneratedValue(
      generator = "FinancialSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "FinancialSequence",
      allocationSize = 10
  )
  protected Long id;
  @ManyToOne
  private Currency currency;
  @Column
  private Date creationDate;
  @ManyToOne
  private Company company;
  @Column
  private boolean consolidated;
  @ManyToOne
  private FinancialType financialType;
  @ManyToOne
  private Parameter financialSector;
  @ManyToOne
  private Parameter financialStatus;
  @Column
  private Integer year;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private EntryOrExitEnum entryOrExit;

  @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  private List<Document> documents;

  @Column
  private String comment;

  public Financial() {
    this.documents = new ArrayList<Document>();
  }
}
