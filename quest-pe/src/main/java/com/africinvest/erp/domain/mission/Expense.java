package com.africinvest.erp.domain.mission;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.task.ExpenseTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.MissionRequestStatusEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.utils.annotations.RuleField;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Getter
@Setter
@Entity
public class Expense {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column
  private String label;
  @ManyToOne
  @RuleField(parameterTypes = {ParameterTypeEnum.BUDGET_CATEGORIES})
  private Parameter category;
  @Column
  private Date date;
  @Column
  private Double cost;
  @ManyToOne
  private Currency currency;
  @OneToMany
  private List<Document> bill = new ArrayList<Document>();
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private MissionRequestStatusEnum status;
  @OneToOne(mappedBy = "expense", cascade = CascadeType.REMOVE)
  private ExpenseTask task;
  @ManyToOne
  private AIUser validator;

  public Expense() {
  }
}
