package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.utils.annotations.AfricinvestEnumValue;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@AfricinvestEnumValue(AfricinvestEntityEnumType.USER)
public class FundRaising extends AfricinvestEntity implements OwnedEntity {

  @OneToMany(targetEntity = Action.class, mappedBy = "fundRaising")
  @Cascade(value = CascadeType.DELETE)
  private List<Action> actions;

  @Column
  private Double amount;

  @Column(columnDefinition = "TEXT")
  private String approach;

  @OneToMany(targetEntity = BankAccount.class, mappedBy = "fundRaising")
  private List<BankAccount> bankAccount;

  @Column
  private Date creationDate;

  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "FUNDRAISING_CONTACTS", joinColumns = @JoinColumn(name = "FUNDRAISING_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "CONTACT_ID", referencedColumnName = "id"))
  private List<Contact> leadContacts;

  @ManyToOne
  private Fund fundName;

  @ManyToOne
  private Parameter fundRaisingStatus;

  @ManyToOne
  private Investor investor;

  @ManyToOne(fetch = FetchType.LAZY)
  private InvestorVehicle investorVehicle;

  @Column
  private Double low;

  @Column
  private Double high;

  @Column
  private Boolean AuditRelated = false;

  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "FUNDRAISING_PLACEMENTAGENT", joinColumns = @JoinColumn(name = "FUNDRAISING_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PLACEMENTAGENT_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> placementAgent;
  @ManyToOne
  private Parameter temperature;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "FUNDRAISING_SOURCE", joinColumns = @JoinColumn(name = "FUNDRAISING_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SOURCE_ID", referencedColumnName = "id"))
  private List<AIUser> source;

  public FundRaising() {
    this.actions = new ArrayList<>();
    this.source = new ArrayList<>();
    this.leadContacts = new ArrayList<>();
    this.bankAccount = new ArrayList<>();
    this.placementAgent = new ArrayList<>();
  }

  public List<AfricinvestEntity> getPlacementAgent() {
    return placementAgent;
  }

  public void setPlacementAgent(List<AfricinvestEntity> placementAgent) {
    this.placementAgent = placementAgent;
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    Set<AfricinvestEntity> owners = new HashSet<>();
    return owners;
  }
}
