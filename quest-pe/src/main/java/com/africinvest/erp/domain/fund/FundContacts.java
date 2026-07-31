package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Audited
@Getter
@Setter
public class FundContacts {

  @ManyToMany(targetEntity = Contact.class)
  @JoinTable(name = "FUNDCONTACTS_ACMEMBER", joinColumns = @JoinColumn(name = "FUNDCONTACTS_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ACMEMBER_ID", referencedColumnName = "id"))
  private List<Contact> acMember;

  @ManyToMany(targetEntity = Contact.class)
  @JoinTable(name = "FUNDCONTACTS_ADMINISTRATION", joinColumns = @JoinColumn(name = "FUNDCONTACTS_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ADMINISTRATION_ID", referencedColumnName = "id"))
  private List<Contact> administration;

  @ManyToMany(targetEntity = Contact.class)
  @JoinTable(name = "FUNDCONTACTS_CAPITALCALLS", joinColumns = @JoinColumn(name = "FUNDCONTACTS_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "CAPITALCALLS_ID", referencedColumnName = "id"))
  private List<Contact> capitalCalls;

  @Column
  private Date creationDate;

  @ManyToOne
  private Fund fund;

  @ManyToMany(targetEntity = Contact.class)
  @JoinTable(name = "FUNDCONTACTS_FUNDRAISING", joinColumns = @JoinColumn(name = "FUNDCONTACTS_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "FUNDRAISING_ID", referencedColumnName = "id"))
  private List<Contact> fundRaising;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;


  @ManyToOne(fetch = FetchType.LAZY)
  private Investor investor;


  @ManyToOne(fetch = FetchType.LAZY)
  private InvestorVehicle vehicle;

  @ManyToMany(targetEntity = Contact.class)
  @JoinTable(name = "FUNDCONTACTS_LEGAL", joinColumns = @JoinColumn(name = "FUNDCONTACTS_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "LEGAL_ID", referencedColumnName = "id"))
  private List<Contact> legal;

  @ManyToMany(targetEntity = Contact.class)
  @JoinTable(name = "FUNDCONTACTS_MONITORING", joinColumns = @JoinColumn(name = "FUNDCONTACTS_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "MONITORING_ID", referencedColumnName = "id"))
  private List<Contact> monitoring;

  @ManyToMany(targetEntity = Contact.class)
  @JoinTable(name = "FUNDCONTACTS_PROXYACMEMBER", joinColumns = @JoinColumn(name = "FUNDCONTACTS_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PROXYACMEMBER_ID", referencedColumnName = "id"))
  private List<Contact> proxyAcMember;

  @ManyToMany(targetEntity = Contact.class)
  @JoinTable(name = "FUNDCONTACTS_SIGNATORY", joinColumns = @JoinColumn(name = "FUNDCONTACTS_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SIGNATORY_ID", referencedColumnName = "id"))
  private List<Contact> signatory;

  public FundContacts() {
    this.acMember = new ArrayList<>();
    this.administration = new ArrayList<>();
    this.capitalCalls = new ArrayList<>();
    this.fundRaising = new ArrayList<>();
    this.legal = new ArrayList<>();
    this.monitoring = new ArrayList<>();
    this.proxyAcMember = new ArrayList<>();
    this.signatory = new ArrayList<>();
  }
}
