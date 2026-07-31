package com.africinvest.erp.controller.commons;

import com.africinvest.erp.dto.commons.AlertAssigneeDto;
import com.africinvest.erp.dto.commons.MessageReceiverDto;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.AfricinvestEntityNotFoundException;
import com.africinvest.erp.service.Commons.IAfricinvestEntityCompanyService;
import com.africinvest.erp.service.Commons.IAfricinvestEntitySearsh;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.Crm.IContactSearchService;
import com.africinvest.erp.service.Fund.IFundService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/africinvest-entities")
public class AfricinvestEntityController {

  private final IAfricinvestEntityService africinvestEntityService;
  private final IFundService fundService;
  private final IAfricinvestEntitySearsh africinvestEntitySearshImpl;
  private final IContactSearchService contactSearchService;
  private final IAfricinvestEntityCompanyService africinvestEntityCompanyService;


  @GetMapping(value = "/{id}")
  public ResponseEntity<AfricinvestEntityDto> getAfricinvestEntity(@PathVariable Long id) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getAfricinvestEntity(id), HttpStatus.OK);
    } catch (AfricinvestEntityNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/investors-companies-other-companies-contacts-users")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundInvestorsCompaniesOtherCompaniesContactsUsers(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsCompaniesContactsUsers(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/investors-other-companies-contacts-users")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundInvestorsOtherCompaniesContactsUsers(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsContactsUsersOtherCompanies(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/investors-funds-companies-other-companies-contacts-users")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsers(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsFundsCompaniesContactsUsers(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  //**modified(not used)
  @GetMapping(value = "/investors-companies-other-companies-contacts-funds")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundInvestorsFundsCompaniesOtherCompaniesContacts(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsCompaniesContactsFund(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/investors-companies-other-companies-contacts-tags-funds")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundInvestorsCompaniesOtherCompaniesContactsTagsFunds(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsCompaniesContactsTagsFunds(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/investors-vehicles-companies-other-companies-contacts-tags-funds")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundInvestorsVehiclesCompaniesOtherCompaniesContactsTagsFunds(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsVehiclesCompaniesContactsTagsFunds(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/tags")
  public ResponseEntity<List<AfricinvestEntityDto>> getAfricInvestEntityTags(@RequestParam(name = "word", required = true) String word)
      throws InterruptedException {
    return new ResponseEntity<>(africinvestEntityService.getAfricInvestEntityByType(AfricinvestEntityEnumType.TAG, word), HttpStatus.OK);
  }

  //**modified:inv & cmp & other cmp
  // contact (employed by - parent group) && relation (name)
  @GetMapping(value = "/investors-companies-other-companies")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundInvestorsCompaniesOtherCompanies(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsCompaniesOtherCompanies(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }


  @GetMapping(value = "/investors-contacts")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundInvestorsContacts(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsContacts(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/contacts")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundContacts(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundContacts(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  //**modified:cmp & other cmp
  @GetMapping(value = "/companies-other-companies-contacts")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundCompaniesOtherCompaniesContacts(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundCompaniesContacts(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  //**modified:other cmp
  @GetMapping(value = "/other-companies-contacts")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundOtherCompaniesContacts(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundOtherCompaniesContacts(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/investor-companies-contacts")
  public ResponseEntity<List<AfricinvestEntityDto>> getCompaniesCategoryInvestorAndContacts(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getCompaniesCategoryInvestorAndContacts(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/contacts-users")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundContactsUsers(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundContactsUsers(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/funds")
  public ResponseEntity<List<AfricinvestEntityDto>> getFunds(@RequestParam(name = "word", required = true) String word) {
    return new ResponseEntity<>(africinvestEntityService.getFoundFunds(word), HttpStatus.OK);
  }

  @GetMapping(value = "/related-to-company/funds")
  public ResponseEntity<List<AfricinvestEntityDto>> getFunds(
      @RequestParam(name = "word", required = true) String word,
      @RequestParam(name = "companyId", required = true) Long companyId) {
    return new ResponseEntity<>(africinvestEntityService.getFundsRelatedToDealCompanies(word, companyId), HttpStatus.OK);
  }

  @GetMapping(value = "/notice/funds")
  public ResponseEntity<List<AfricinvestEntityDto>> getFundRelatedToNotice(@RequestParam(name = "word", required = true) String word) {

    return new ResponseEntity<>(africinvestEntityService.getFundsWithEditPermissionOnInvestorSection(word), HttpStatus.OK);

  }

  //**modified: investor
  @GetMapping(value = "/investors")
  public ResponseEntity<List<AfricinvestEntityDto>> getInvestors(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestors(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/investors/shareholders")
  public ResponseEntity<List<AfricinvestEntityDto>> getInvestorsShareholdersPerFund(
      @RequestParam(name = "word", required = true) String word, @RequestParam(name = "fundId", required = true) Long fundId,
      @RequestParam(name = "isDebtFilterEnabled", required = false) boolean isDebtFilterEnabled) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsShareholdersPerFund(fundId, isDebtFilterEnabled, word),
          HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/investors/debt")
  public ResponseEntity<List<AfricinvestEntityDto>> getInvestorsShareholders() {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsShareholdersDebt(), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  //**modified:other cmp & cmp
  @GetMapping(value = "/companies")
  public ResponseEntity<List<AfricinvestEntityDto>> getCompanies(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundCompanies(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/sicar/companies")
  public ResponseEntity<List<AfricinvestEntityDto>> getSicarCompanies(@RequestParam(name = "word") String word) {
    return new ResponseEntity<>(africinvestEntityService.getFoundSicarCompanies(word), HttpStatus.OK);
  }


  @GetMapping(value = "/companies/other-category-deal-category")
  public ResponseEntity<List<AfricinvestEntityDto>> getCompaniesotherCatgeoryDealCategory(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundCompaniesOtherCategoryDealCategory(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/in-portfolio-companies")
  public ResponseEntity<List<AfricinvestEntityDto>> getInPortfolioCompanies(@RequestParam(name = "word", required = true) String word) {
    return new ResponseEntity<>(africinvestEntityCompanyService.getInPortfolioDealCompanies(word), HttpStatus.OK);
  }

  @GetMapping(value = "/users")
  public ResponseEntity<List<AfricinvestEntityDto>> getUsers(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundUsers(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/found-contacts")
  public ResponseEntity<List<ContactNameDto>> getFoundContact(@RequestParam(name = "word", required = true) String word) {
    return new ResponseEntity<>(contactSearchService.getContactDtosByWord(word), HttpStatus.OK);

  }

  @GetMapping(value = "/found-investors-names")
  public ResponseEntity<List<InvestorDto>> getFoundInvestorsNames(@RequestParam(name = "word", required = true) String word,
      @RequestParam(name = "parent", defaultValue = "false") boolean parent) {
    try {
      if (parent) {
        return new ResponseEntity<>(africinvestEntityService.getFoundParentInvestor(word), HttpStatus.OK);
      } else {
        return new ResponseEntity<>(africinvestEntityService.getInvestorName(word), HttpStatus.OK);
      }
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/found-funds")
  public ResponseEntity<List<FundNameDto>> getFoundFunds(@RequestParam(name = "word", required = true) String word) {
    return new ResponseEntity<>(fundService.getFundList(word), HttpStatus.OK);
  }

  @GetMapping(value = "/found-users")
  public ResponseEntity<List<AIUserDto>> getFoundUsers(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundUserName(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  //**modified: all
  @GetMapping(value = "/investors-funds-companies-other-companies-contacts-users-spv")
  public ResponseEntity<List<AfricinvestEntityDto>> getFoundInvestorsFundsCompaniesOtherCompaniesContactsUsersSPV(
      @RequestParam(name = "word", required = true) String word) throws InterruptedException {
    return new ResponseEntity<>(africinvestEntityService.getFoundInvestorsFundsCompaniesContactsUsersSPV(word), HttpStatus.OK);
  }

  //**modified: all
  @GetMapping(value = "/investors-funds-contacts-companies")
  public ResponseEntity<List<AfricinvestEntityDto>> getInvestorsFundsContactsCompanies(
      @RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getInvestorsFundsContactsCompanies(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  //**modified: investor
  @GetMapping(value = "/investors-contacts/all")
  public ResponseEntity<List<AfricinvestEntityDto>> getInvestorsContacts(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntitySearshImpl.getInvestorsContacts(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  //**modified: other cmp & cmp
  @GetMapping(value = "/other-companies")
  public ResponseEntity<List<AfricinvestEntityDto>> getOtherCompanies(@RequestParam(name = "word", required = true) String word) {

    return new ResponseEntity<>(africinvestEntityService.getOtherCompanies(word), HttpStatus.OK);

  }

  @GetMapping(value = "/chat-receivers")
  public ResponseEntity<List<MessageReceiverDto>> getFoundReceivers(@RequestParam(name = "word", required = true) String word) {
    return new ResponseEntity<>(africinvestEntityService.getMessageReceivers(word), HttpStatus.OK);
  }

  @GetMapping(value = "/users-funds-teams-deals-teams")
  public ResponseEntity<List<AlertAssigneeDto>> getFoundAlertAssignees(@RequestParam(name = "word", required = true) String word) {
    return new ResponseEntity<>(africinvestEntityService.getUsersFundsTeamDealsTeam(word), HttpStatus.OK);
  }

  @GetMapping(value = "/companies/deal-category")
  public ResponseEntity<List<AfricinvestEntityDto>> getCompaniesDealCategory(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundCompaniesByDealCategory(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  /**** Investor Portal ****/
  @GetMapping(value = "/inv-portal/funds")
  public ResponseEntity<List<AfricinvestEntityDto>> getPortalFunds(@RequestParam(name = "word", required = true) String word) {
    return new ResponseEntity<>(africinvestEntityService.getFoundFunds(word), HttpStatus.OK);
  }

  //**modified:inv & otherCompany

  @GetMapping(value = "/funds-investors-other-companies-contacts-users")
  public ResponseEntity<List<AfricinvestEntityDto>> getFundsInvestorsOtherCompaniesContactsUsers(
      @RequestParam(name = "word", required = true) String word) throws InterruptedException {
    return new ResponseEntity<>(africinvestEntityService.getFundsInvestorsContactsUsersOtherCompanies(word), HttpStatus.OK);
  }

  @PostMapping(value = "/mixed-types")
  public ResponseEntity<List<AfricinvestEntityDto>> getEntitiesByTypesAndName(@RequestParam(name = "word", required = true) String word,
      @RequestBody List<AfricinvestEntityEnumType> types) {

    return new ResponseEntity<>(africinvestEntityService.getEntitiesByTypesAndName(word, types), HttpStatus.OK);
  }

  @PostMapping(value = "/types")
  public ResponseEntity<List<AfricinvestEntityDto>> getEntitiesByEnum(@RequestParam(name = "word", required = true) String word,
      @RequestParam(name = "includeAccessRights", required = false, defaultValue = "true") boolean includeAccessRights,
      @RequestBody List<AfricinvestEntityEnumType> types) throws InterruptedException {

    if (includeAccessRights) {
      return new ResponseEntity<>(africinvestEntityService.getEntitySummariesByTypes(word, types), HttpStatus.OK);
    } else {
      return new ResponseEntity<>(africinvestEntityService.getEntitySummariesByTypesNoAccessRights(word, types), HttpStatus.OK);
    }
  }

  @PostMapping(value = "/types-deals")
  public ResponseEntity<List<Object>> getEntitiesAndDeals(@RequestParam(name = "word", required = true) String word,
      @RequestParam(name = "includeAccessRights", required = false, defaultValue = "true") boolean includeAccessRights,
      @RequestBody List<AfricinvestEntityEnumType> types) throws InterruptedException {

    return new ResponseEntity<>(africinvestEntityService.getEntitySummariesAndDeal(word, types, includeAccessRights), HttpStatus.OK);
  }

  @PostMapping(value = "/ids")
  public ResponseEntity<List<AfricinvestEntityDto>> getEntitiesByIds(@RequestBody List<Long> ids) {
    return new ResponseEntity<>(africinvestEntityService.getEntitiesByIds(ids), HttpStatus.OK);
  }

  @PostMapping(value = "/companies-cashflow")
  public ResponseEntity<List<CompanyDto>> getDealListFundCashFlowValidated(@RequestBody(required = false) Long fundId) {
    return new ResponseEntity<>(africinvestEntityCompanyService.getCompaniesByDealWithActiveFundCashflowAccess(fundId), HttpStatus.OK);
  }

  @PostMapping(value = "/companies-fees")
  public ResponseEntity<List<AfricinvestEntityDto>> getDealListFeesValidated(@RequestBody(required = false) Long fundId) {
    return new ResponseEntity<>(africinvestEntityCompanyService.getCompaniesByDealWithActiveFeesAccess(fundId), HttpStatus.OK);
  }

  @PostMapping(value = "/companies-loan")
  public ResponseEntity<List<AfricinvestEntityDto>> getDealListLoanValidated(@RequestBody(required = false) Long fundId) {
    return new ResponseEntity<>(africinvestEntityCompanyService.getCompaniesByDealWithActiveLoanAccess(fundId), HttpStatus.OK);
  }

  @GetMapping(value = "/alert-relatedTo")
  public ResponseEntity<List<AfricinvestEntityDto>> getAlertsRelatedToEntities(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getRelatedToAlertEntities(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/deals")
  public ResponseEntity<List<Object>> getDeals(@RequestParam(name = "word", required = true) String word) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getFoundDeals(word), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }

  @GetMapping(value = "/related-to-fund/deals")
  public ResponseEntity<List<Object>> getDealsRelatedToFund(
      @RequestParam(name = "word", required = true) String word,
      @RequestParam(name = "fundId", required = true) Long fundId) {
    try {
      return new ResponseEntity<>(africinvestEntityService.getDealsRelatedToFund(word, fundId), HttpStatus.OK);
    } catch (InterruptedException e) {
      return new ResponseEntity<>(HttpStatus.SERVICE_UNAVAILABLE);
    }
  }
}
