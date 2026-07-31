package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.utils.annotations.RuleEntity;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@RuleEntity(customFieldScopes = SubModuleScopeEnum.EXIT_OUTLOOK, show = false)
@Getter
@Setter
public class ExitOutlook {

  @Column
  private Boolean active;

  // @OneToOne(targetEntity = Company.class)
  // private Company company;

  @OneToOne(targetEntity = Deal.class)
  private Deal deal;

  @Column(columnDefinition = "TEXT")
  private String done;

  @Column
  private Date dateStartProcess;

  @Column
  private String expectedExitQuarter;

  @ManyToOne
  private Parameter expectedExitOne;

  @ManyToOne
  private Parameter expectedExitTwo;

  @Column
  private String expectedExitThree;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "ExitOutlook_ExpectedExitOne", joinColumns = @JoinColumn(name = "EXITOUTLOOK_ID"), inverseJoinColumns = @JoinColumn(name = "EXPECTEDEXITONE_ID"))
  private List<Parameter> expectedExitsOne = new ArrayList<>();

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "ExitOutlook_ExpectedExitTwo", joinColumns = @JoinColumn(name = "EXITOUTLOOK_ID"), inverseJoinColumns = @JoinColumn(name = "EXPECTEDEXITTWO_ID"))
  private List<Parameter> expectedExitsTwo = new ArrayList<>();

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToMany(targetEntity = TodoItem.class)
  private List<TodoItem> nextStep;

  @Column
  private String potential;

  @Column
  private Integer year;

  @NotAudited
  @OneToMany(targetEntity = ExpectedExitsOutlook.class, cascade = CascadeType.ALL)
  private List<ExpectedExitsOutlook> expectedExitsOutlookList = new ArrayList<>();

  @OneToOne
  private SubmittedForm submittedCustomFields;

  public ExitOutlook() {
    this.nextStep = new ArrayList<TodoItem>();
  }
}
