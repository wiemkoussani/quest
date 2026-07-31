package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.List;


public class DealTeamDto {

  private List<AIUserDto> boardRepresentatives;

  private List<AIUserDto> boardRepresentativesBackup;

  private AIUserDto complianceOfficer;

  private List<AIUserDto> dueDiligence;

  private AIUserDto executiveManager;

  private List<AIUserDto> execution;

  private AIUserDto esgOfficer;

  private List<AIUserDto> exit;

  private AIUserDto fundOfficer;

  private List<AIUserDto> investmentOfficers;

  private Long id;

  private AIUserDto legalOfficer;

  private List<AIUserDto> monitoring;

  private List<AIUserDto> sourcing;

  private AIUserDto teamLead;

  private OfficeDto office;

  public List<AIUserDto> getBoardRepresentatives() {
    return boardRepresentatives;
  }

  public void setBoardRepresentatives(List<AIUserDto> boardRepresentatives) {
    this.boardRepresentatives = boardRepresentatives;
  }

  public List<AIUserDto> getBoardRepresentativesBackup() {
    return boardRepresentativesBackup;
  }

  public void setBoardRepresentativesBackup(List<AIUserDto> boardRepresentativesBackup) {
    this.boardRepresentativesBackup = boardRepresentativesBackup;
  }

  public AIUserDto getComplianceOfficer() {
    return complianceOfficer;
  }

  public void setComplianceOfficer(AIUserDto complianceOfficer) {
    this.complianceOfficer = complianceOfficer;
  }

  public List<AIUserDto> getDueDiligence() {
    return dueDiligence;
  }

  public void setDueDiligence(List<AIUserDto> dueDiligence) {
    this.dueDiligence = dueDiligence;
  }

  public AIUserDto getExecutiveManager() {
    return executiveManager;
  }

  public void setExecutiveManager(AIUserDto executiveManager) {
    this.executiveManager = executiveManager;
  }

  public List<AIUserDto> getExecution() {
    return execution;
  }

  public void setExecution(List<AIUserDto> execution) {
    this.execution = execution;
  }

  public AIUserDto getEsgOfficer() {
    return esgOfficer;
  }

  public void setEsgOfficer(AIUserDto esgOfficer) {
    this.esgOfficer = esgOfficer;
  }

  public List<AIUserDto> getExit() {
    return exit;
  }

  public void setExit(List<AIUserDto> exit) {
    this.exit = exit;
  }

  public AIUserDto getFundOfficer() {
    return fundOfficer;
  }

  public void setFundOfficer(AIUserDto fundOfficer) {
    this.fundOfficer = fundOfficer;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public List<AIUserDto> getInvestmentOfficers() {
    return investmentOfficers;
  }

  public void setInvestmentOfficers(List<AIUserDto> investmentOfficers) {
    this.investmentOfficers = investmentOfficers;
  }

  public AIUserDto getLegalOfficer() {
    return legalOfficer;
  }

  public void setLegalOfficer(AIUserDto legalOfficer) {
    this.legalOfficer = legalOfficer;
  }

  public List<AIUserDto> getMonitoring() {
    return monitoring;
  }

  public void setMonitoring(List<AIUserDto> monitoring) {
    this.monitoring = monitoring;
  }

  public List<AIUserDto> getSourcing() {
    return sourcing;
  }

  public void setSourcing(List<AIUserDto> sourcing) {
    this.sourcing = sourcing;
  }

  public AIUserDto getTeamLead() {
    return teamLead;
  }

  public void setTeamLead(AIUserDto teamLead) {
    this.teamLead = teamLead;
  }

  public OfficeDto getOffice() {
    return office;
  }

  public void setOffice(OfficeDto office) {
    this.office = office;
  }

}
