package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.dto.commons.AlertAssigneeDto;
import com.africinvest.erp.dto.commons.MessageReceiverDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.AfricinvestEntityNotFoundException;
import java.util.List;

public interface IAfricinvestEntityService {

  public AfricinvestEntityDto getAfricinvestEntity(Long id)
      throws AfricinvestEntityNotFoundException;

  List<AfricinvestEntityDto> getEntitySummariesByTypesNoAccessRights(String searchTerm, List<AfricinvestEntityEnumType> types);

  List<AfricinvestEntityDto> getEntitySummariesByFundAndTypes(Long fundId, boolean isDebtFilterEnabled,
      String word, List<AfricinvestEntityEnumType> types);

  public List<AfricinvestEntityDto> getFoundInvestorsCompaniesContactsUsers(
      String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getEntitySummariesByTypes(String word, List<AfricinvestEntityEnumType> types);

  public List<Object> getEntitySummariesAndDeal(String word, List<AfricinvestEntityEnumType> types, boolean includeAccessRights)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundInvestorsCompaniesContactsFund(
      String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundInvestorsCompaniesContactsTagsFunds(
      String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundInvestorsVehiclesCompaniesContactsTagsFunds(
      String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundInvestorsCompaniesOtherCompanies(String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundInvestorsContacts(String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundContacts(String word) throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundCompaniesContacts(String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundContactsUsers(String word) throws InterruptedException;

  List<AfricinvestEntityDto> getFoundFunds(String word);

  List<AfricinvestEntityDto> getFundsWithEditPermissionOnInvestorSection(String word);

  public List<AfricinvestEntityDto> getFoundInvestorsFundsCompaniesContactsUsers(
      String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundInvestors(String word) throws InterruptedException;

  List<AfricinvestEntityDto> getFoundInvestorsShareholdersPerFund(Long fundId, boolean isDebtFilterEnabled, String word)
      throws InterruptedException;

  List<AfricinvestEntityDto> getFoundInvestorsShareholdersDebt() throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundCompanies(String word) throws InterruptedException;

  List<AfricinvestEntityDto> getFoundSicarCompanies(String word);


  List<AfricinvestEntityDto> getFoundCompaniesOtherCategoryDealCategory(String word)
      throws InterruptedException;

  List<AfricinvestEntityDto> getFoundCompaniesByDealCategory(String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundUsers(String word) throws InterruptedException;

  public List<AIUserDto> getFoundUserName(String word) throws InterruptedException;

  List<InvestorDto> getInvestorName(String word) throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundOtherCompaniesContacts(String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundInvestorsFundsCompaniesContactsUsersSPV(
      String word) throws InterruptedException;

  List<AfricinvestEntityDto> getCompaniesCategoryInvestorAndContacts(String word)
      throws InterruptedException;

  List<AfricinvestEntityDto> getFoundParentInvestor()
      throws InterruptedException;

  List<InvestorDto> getFoundParentInvestor(String word)
      throws InterruptedException;

  public List<AfricinvestEntityDto> getInvestorsFundsContactsCompanies(String word)
      throws InterruptedException;

  List<AfricinvestEntityDto> getRelatedToAlertEntities(String searchTerm) throws InterruptedException;

  public List<AfricinvestEntityDto> getFoundInvestorsContactsUsersOtherCompanies(String word)
      throws InterruptedException;

  void deleteAfricinvestEntity(AfricinvestEntity africinvestEntity);

  public List<AfricinvestEntityDto> getOtherCompanies(String word);

  List<MessageReceiverDto> getMessageReceivers(String word);

  List<AlertAssigneeDto> getUsersFundsTeamDealsTeam(String word);

  List<AfricinvestEntityDto> getFundsInvestorsContactsUsersOtherCompanies(String word) throws InterruptedException;

  List<AfricinvestEntityDto> getAfricInvestEntityByType(AfricinvestEntityEnumType type,
      String... word) throws InterruptedException;

  List<AfricinvestEntityDto> getMeetingParticipants();


  List<AfricinvestEntityDto> getEntitiesByTypesAndName(String word,
      List<AfricinvestEntityEnumType> types);

  List<AfricinvestEntityDto> getEntitiesByIds(List<Long> ids);

  List<Object> getFoundDeals(String word) throws InterruptedException;

  List<Object> getDealsRelatedToFund(String word, Long fundId) throws InterruptedException;

  List<AfricinvestEntityDto> getFundsRelatedToDealCompanies(String word, Long companyId);
}
