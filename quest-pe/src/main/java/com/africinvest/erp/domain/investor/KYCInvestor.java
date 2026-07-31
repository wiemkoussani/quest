package com.africinvest.erp.domain.investor;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.utils.annotations.RuleEntity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Audited
@RuleEntity(customFieldScopes = SubModuleScopeEnum.INVESTOR_KYC, show = false)
@Getter
@Setter
public class KYCInvestor {

  @OneToMany(mappedBy = "kycInvestor", fetch = FetchType.LAZY)
  private Set<BenificialOwner> benificialOwners;

  @Column(columnDefinition = "TEXT")
  private String comment;

  @Column
  private String crsStatus;

  @OneToMany(targetEntity = Document.class, cascade = {CascadeType.MERGE})
  private List<Document> documents;

  @Column
  private String fatcaStatus;


  @OneToOne
  private SubmittedForm submittedForm;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne
  private Investor investor;

  @OneToOne
  private InvestorVehicle investorVehicle;

  @ManyToOne
  private Parameter kycRisk;

  public KYCInvestor() {
    this.benificialOwners = new HashSet<>();
    this.documents = new ArrayList<>();
  }
}
