package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DealTeam {

  @ManyToMany
  @JoinTable(name = "DEAL_TEAM_BOARD_REPRESENTATIVES", joinColumns = @JoinColumn(name = "DEAL_TEAM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "BOARD_REPRESENTATIVES_ID", referencedColumnName = "id"))
  private List<AIUser> boardRepresentatives;

  @ManyToMany
  @JoinTable(name = "DEAL_TEAM_BOARD_REPRESENTATIVES_BACKuP", joinColumns = @JoinColumn(name = "DEAL_TEAM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "BOARD_REPRESENTATIVES_ID", referencedColumnName = "id"))
  private List<AIUser> boardRepresentativesBackup;

  @ManyToOne
  private AIUser complianceOfficer;

  @ManyToMany
  @JoinTable(name = "DEAL_TEAM_DUE_DILIGENCE", joinColumns = @JoinColumn(name = "DEAL_TEAM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "DUE_DILIGENCE_ID", referencedColumnName = "id"))
  private List<AIUser> dueDiligence;

  @OneToOne(mappedBy = "team")
  private Deal deal;

  @ManyToMany
  @JoinTable(name = "DEAL_TEAM_EXECUTION", joinColumns = @JoinColumn(name = "DEAL_TEAM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "EXECUTION_ID", referencedColumnName = "id"))
  private List<AIUser> execution;

  @ManyToMany
  @JoinTable(name = "DEAL_TEAM_EXIT", joinColumns = @JoinColumn(name = "DEAL_TEAM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "EXIT_ID", referencedColumnName = "id"))
  private List<AIUser> exit;

  @ManyToOne
  private AIUser esgOfficer;

  @ManyToOne
  private AIUser executiveManager;

  @ManyToOne
  private AIUser fundOfficer;

  @ManyToMany
  @JoinTable(name = "DEAL_TEAM_SOURCING", joinColumns = @JoinColumn(name = "DEAL_TEAM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SOURCING_ID", referencedColumnName = "id"))
  private List<AIUser> sourcing = new ArrayList<AIUser>();

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /*
   * @ManyToOne private AIUser investmentOfficer1;
   *
   * @ManyToOne private AIUser investmentOfficer2;
   */

  @ManyToMany
  @JoinTable(name = "DEAL_TEAM_INVESTMENT_OFFICERS", joinColumns = @JoinColumn(name = "DEAL_TEAM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "OFFICER_ID", referencedColumnName = "id"))
  private List<AIUser> investmentOfficers;

  @ManyToOne
  private AIUser legalOfficer;

  @ManyToMany
  @JoinTable(name = "DEAL_TEAM_MONITORING", joinColumns = @JoinColumn(name = "DEAL_TEAM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "MONITORING_ID", referencedColumnName = "id"))
  private List<AIUser> monitoring;

  @ManyToOne
  private AIUser teamLead;

  @OneToOne
  private Office office;

  public DealTeam() {
    this.boardRepresentatives = new ArrayList<AIUser>();
    this.execution = new ArrayList<AIUser>();
    this.exit = new ArrayList<AIUser>();
    this.investmentOfficers = new ArrayList<AIUser>();
    this.sourcing = new ArrayList<AIUser>();
    this.dueDiligence = new ArrayList<AIUser>();
    this.monitoring = new ArrayList<AIUser>();
  }

  public DealTeam cloneValidators() {
    DealTeam dealTeam = new DealTeam();
    dealTeam.setExecutiveManager(this.executiveManager);
    dealTeam.setTeamLead(this.teamLead);
    dealTeam.setLegalOfficer(this.legalOfficer);
    dealTeam.setEsgOfficer(this.esgOfficer);
    dealTeam.setComplianceOfficer(this.complianceOfficer);
    return dealTeam;
  }

  public List<String> getAllTeamMembersEmails() {
    Set<String> setOfDealTeamEails = new HashSet();
    setOfDealTeamEails.add(this.getTeamLead().getEmail());
    setOfDealTeamEails.add(this.getLegalOfficer().getEmail());
    setOfDealTeamEails.add(this.getComplianceOfficer().getEmail());
    setOfDealTeamEails.add(this.getEsgOfficer().getEmail());
    setOfDealTeamEails.add(this.getFundOfficer().getEmail());
    setOfDealTeamEails.add(this.getExecutiveManager().getEmail());
    // listOfDealTeamEails.add(this.getInvestmentOfficer1().getEmail());
    // listOfDealTeamEails.add(this.getInvestmentOfficer2().getEmail());
    for (AIUser user : this.getInvestmentOfficers()) {
      setOfDealTeamEails.add(user.getEmail());
    }
    for (AIUser user : this.getSourcing()) {
      setOfDealTeamEails.add(user.getEmail());
    }
    for (AIUser user : this.getDueDiligence()) {
      setOfDealTeamEails.add(user.getEmail());
    }
    for (AIUser user : this.getExecution()) {
      setOfDealTeamEails.add(user.getEmail());
    }
    for (AIUser user : this.getMonitoring()) {
      setOfDealTeamEails.add(user.getEmail());
    }
    for (AIUser user : this.getBoardRepresentatives()) {
      setOfDealTeamEails.add(user.getEmail());
    }
    for (AIUser user : this.getExit()) {
      setOfDealTeamEails.add(user.getEmail());
    }
    List<String> listOfDealTeamEails = new ArrayList<String>();
    listOfDealTeamEails.addAll(setOfDealTeamEails);
    return listOfDealTeamEails;
  }

  public List<String> getMembersEmailsForAlertNotifications() {
    Set<String> setOfDealTeamEails = new HashSet();
    setOfDealTeamEails.add(this.getTeamLead().getEmail());
    setOfDealTeamEails.add(this.getLegalOfficer().getEmail());
    setOfDealTeamEails.add(this.getComplianceOfficer().getEmail());
    setOfDealTeamEails.add(this.getFundOfficer().getEmail());
    setOfDealTeamEails.add(this.getExecutiveManager().getEmail());
    // listOfDealTeamEails.add(this.getInvestmentOfficer1().getEmail());
    // listOfDealTeamEails.add(this.getInvestmentOfficer2().getEmail());
    for (AIUser user : this.getInvestmentOfficers()) {
      setOfDealTeamEails.add(user.getEmail());
    }

    List<String> listOfDealTeamEails = new ArrayList<String>();
    listOfDealTeamEails.addAll(setOfDealTeamEails);
    return listOfDealTeamEails;
  }

  public List<String> getMembersEmailsForReceivableNotifications() {
    Set<String> setOfDealTeamEails = new HashSet();
    // setOfDealTeamEails.add(this.getTeamLead().getEmail());
    // setOfDealTeamEails.add(this.getComplianceOfficer().getEmail());
    setOfDealTeamEails.add(this.getFundOfficer().getEmail());
    // listOfDealTeamEails.add(this.getInvestmentOfficer1().getEmail());
    // listOfDealTeamEails.add(this.getInvestmentOfficer2().getEmail());
    for (AIUser user : this.getInvestmentOfficers()) {
      setOfDealTeamEails.add(user.getEmail());
    }

    List<String> listOfDealTeamEails = new ArrayList<String>();
    listOfDealTeamEails.addAll(setOfDealTeamEails);
    return listOfDealTeamEails;
  }

  public List<Long> getAllMembersIds() {
    List<Long> listOfDealTeamIds = new ArrayList<Long>();
    listOfDealTeamIds.add(this.getTeamLead().getId());
    listOfDealTeamIds.add(this.getLegalOfficer().getId());
    listOfDealTeamIds.add(this.getComplianceOfficer().getId());
    listOfDealTeamIds.add(this.getEsgOfficer().getId());
    listOfDealTeamIds.add(this.getFundOfficer().getId());
    listOfDealTeamIds.add(this.getExecutiveManager().getId());
    /*
     * listOfDealTeamIds.add(this.getInvestmentOfficer1().getId());
     * listOfDealTeamIds.add(this.getInvestmentOfficer2().getId());
     */
    for (AIUser user : this.getInvestmentOfficers()) {
      listOfDealTeamIds.add(user.getId());
    }
    for (AIUser user : this.getSourcing()) {
      listOfDealTeamIds.add(user.getId());
    }
    for (AIUser user : this.getDueDiligence()) {
      listOfDealTeamIds.add(user.getId());
    }
    for (AIUser user : this.getExecution()) {
      listOfDealTeamIds.add(user.getId());
    }
    for (AIUser user : this.getMonitoring()) {
      listOfDealTeamIds.add(user.getId());
    }
    for (AIUser user : this.getBoardRepresentatives()) {
      listOfDealTeamIds.add(user.getId());
    }
    for (AIUser user : this.getExit()) {
      listOfDealTeamIds.add(user.getId());
    }

    return listOfDealTeamIds;
  }
}
