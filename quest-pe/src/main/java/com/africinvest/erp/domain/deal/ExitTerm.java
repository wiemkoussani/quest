package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@Getter
@Setter
public class ExitTerm {

  @OneToOne(targetEntity = Deal.class, mappedBy = "exitTerm")
  @NotAudited
  private Deal deal;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private Parameter exitType;

  @Column(columnDefinition = "TEXT")
  private String exitCharacteristics;

  @OneToMany(targetEntity = Document.class)
  private List<Document> documents = new ArrayList<Document>();

  @Column
  private Long withholdingTax;

  @Column
  private Double salaries;

  @Column
  private Double sales;

  @Column
  private Double premoneyEval;

  @Column
  private Double postmoneyEval;

  @Column
  private Double netIncome;

  @Column
  private Long numberOfEmployees;

  @Column
  private Double netEquity;

  @Column
  private Double netDebt;

  @Column
  private Double totalAssets;

  @Column
  private Date asOfDate;

  @ManyToOne
  private Currency currency;

  @Column
  private Double multipleEbitda;

  @Column
  private Double priceEarning;

  @Column
  private Double priceToBook;

  @Column
  private Double multipleSales;

  @Column(columnDefinition = "TEXT")
  private String multipleComment;

}
