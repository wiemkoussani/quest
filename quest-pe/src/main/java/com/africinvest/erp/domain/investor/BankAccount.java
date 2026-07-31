package com.africinvest.erp.domain.investor;

import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.FundRaising;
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
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class BankAccount {

  @Column
  private String ibanNumber;

  @Column(columnDefinition = "TEXT")
  private String adress;

  @Column
  private String beneficiaryName;

  @Column
  private String beneficiaryBank;

  @Column
  private String codeSWIFT;

  @Column
  private Date creationDate;

  @OneToMany
  private List<Document> documents;

  @ManyToOne(targetEntity = FundRaising.class)
  private FundRaising fundRaising;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private Investor investor;

  @ManyToOne
  private SPV spv;

  @Column
  private String correspondentBank;

  @Column
  private String correspondentBankAddress;

  @Column
  private String correspondentBankCodeSWIFT;

  public BankAccount() {
    this.documents = new ArrayList<Document>();
  }

}
