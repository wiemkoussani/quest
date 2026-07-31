package com.africinvest.erp.domain.crm;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.enumerations.FatcaStatusEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.utils.annotations.EnumField;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@RuleEntity(customFieldScopes = {
    SubModuleScopeEnum.CONTACT_KYC}, attributeName = "contact", show = false)
@Getter
@Setter
public class KycContact {


  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String pepDescription;

  @RuleField(name = "PEP")
  @Column
  private Boolean isPep;

  @Column(columnDefinition = "TEXT")
  private String issuesDescription;

  @RuleField(name = "Reputation issues")
  @Column
  private Boolean haveReputationIssues;
  @RuleField(name = "Facta")
  @EnumField(useDefault = false, values = {"US", "non US", "maybe US"}, EnumStringValues = {"US", "NON_US", "MAY_BE_US"})
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private FatcaStatusEnum fatcaStatusType;

  @Column(columnDefinition = "TEXT")
  private String fatcaDescription;

  @OneToMany(targetEntity = Document.class, mappedBy = "kycContact")
  private List<Document> documents;

  @OneToOne
  private Contact contact;

  @OneToOne
  private SubmittedForm submittedForm;

  public KycContact(String pepDescription, boolean isPep, String issuesDescription,
      boolean haveReputationIssues,
      FatcaStatusEnum fatcaStatusType, String fatcaDescription, List<Document> documents,
      Contact contact) {

    this.pepDescription = pepDescription;
    this.isPep = isPep;
    this.issuesDescription = issuesDescription;
    this.haveReputationIssues = haveReputationIssues;
    this.fatcaDescription = fatcaDescription;
    this.fatcaStatusType = fatcaStatusType;
    this.documents = documents;
    this.contact = contact;
  }

  public KycContact() {
    this.documents = new ArrayList<>();
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    KycContact that = (KycContact) o;
    return haveReputationIssues == that.haveReputationIssues && Objects.equals(pepDescription,
        that.pepDescription) && Objects.equals(isPep, that.isPep) && Objects.equals(
        issuesDescription, that.issuesDescription) && fatcaStatusType == that.fatcaStatusType
        && Objects.equals(fatcaDescription, that.fatcaDescription);
  }

  @Override
  public int hashCode() {
    return Objects.hash(pepDescription, isPep, issuesDescription, haveReputationIssues,
        fatcaStatusType, fatcaDescription);
  }
}
