package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.utils.annotations.FollowsRule;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@RuleEntity(show = false)
@Entity
@Audited
@Getter
@Setter
public class WorkflowInstance {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @RuleField(operators = {"none"})
  @FollowsRule
  @ManyToOne
  @JoinColumn(name = "STATUS_ID")
  private Status currentStatus;

  @NotAudited
  @ElementCollection(fetch = FetchType.LAZY)
  @MapKeyColumn(name = "label")
  @Column
  private Map<String, Date> history;

  @OneToMany(mappedBy = "workflowInstance")
  @NotAudited
  private List<ChecklistData> checklists;

  @OneToOne(mappedBy = "workflowInstance")
  private DynamicLifeCycle dynamicLifeCycle;

  public WorkflowInstance() {
    this.history = new HashMap<String, Date>();
  }

  public void addHistory(String labelStatus, Date date) {
    this.history.put(labelStatus, date);
  }
}
