package com.africinvest.integration.affinity;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealSource;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DealStaticFieldsDataIntegrityAffinityServiceImpl implements IDealStaticFieldsDataIntegrityAffinityService {

  private final DealRepository dealRepository;
  private final StatusRepository statusRepository;

  @Override
  public List<MandatoryFieldsEnum> getNotFilledMandatoryFields(Long dealId,
      Long requestedStatusId) {
    List<MandatoryFieldsEnum> unfilledKeyList = new ArrayList<>();
    List<MandatoryFieldsEnum> mandatoryFieldsEnumList = new ArrayList<>();
    Deal deal = dealRepository.findById(dealId).orElse(null);
    String currentStatus = deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus()
        .getLabel();
    Status reqStatus = statusRepository.findById(requestedStatusId).orElse(null);
    String reqStatusLabel = reqStatus.getLabel();
    List<TransitionItem> transitionItemList = deal.getDynamicLifeCycle().getWorkflowDefinition()
        .getTransitionSnapshot().getTransitionItemList();
    for (TransitionItem transitionItem : transitionItemList) {
      if (transitionItem.getSource().getLabel().equals(currentStatus)
          && transitionItem.getDestination().getLabel().equals(reqStatusLabel)) {
        mandatoryFieldsEnumList.addAll(transitionItem.getMandatoryFields());
        break;
      }
    }
    if (reqStatus.getRelatedConcreteStatus() != null && reqStatus.getRelatedConcreteStatus().equals(DealStatusEnum.IN_PORTFOLIO)) {
      mandatoryFieldsEnumList.add(MandatoryFieldsEnum.AboutDeal_investmentEntity);
    }
    for (MandatoryFieldsEnum mandatoryFieldsEnum : mandatoryFieldsEnumList) {
      switch (mandatoryFieldsEnum) {

        /*
         * +--------------------------------------------------------------------------+
         */
        /* +----------------- ABOUT DEAL --------------------------+ */
        /*
         * +--------------------------------------------------------------------------+
         */

        /* +------------------------- Deal Profile --------------------------------+ */
        case AboutDeal_investmentType:
          InvestmentTypeParameter dealType = deal.getInvestmentTypeParameter();
          if (dealType == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_revenue:
          if (deal.getCompany().getRevenue() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_investmentEntity:
          Fund investmentEntity = deal.getFirstInvestment().getInvestmentEntity();
          if (investmentEntity == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
            break;
          }
          if (deal.getInvestmentTypeParameter().equals(DealTypeEnum.COINV)) {
            investmentEntity = deal.getSecondInvestment().getInvestmentEntity();
            if (investmentEntity == null) {
              unfilledKeyList.add(mandatoryFieldsEnum);
            }
          }
          break;
        case AboutDeal_investmentSize:
          Double investmentSize = deal.getFirstInvestment().getInvestmentSize();
          if (investmentSize == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
            break;
          }
          if (deal.getInvestmentTypeParameter().equals(DealTypeEnum.COINV)) {
            investmentSize = deal.getSecondInvestment().getInvestmentSize();
            if (investmentSize == null) {
              unfilledKeyList.add(mandatoryFieldsEnum);
            }
          }
          break;
        case AboutDeal_investmentSizeLcy:
          Double investmentSizeLcy = deal.getFirstInvestment().getInvestmentSizeLcy();
          if (investmentSizeLcy == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          if (deal.getInvestmentTypeParameter().equals(DealTypeEnum.COINV)) {
            investmentSize = deal.getSecondInvestment().getInvestmentSizeLcy();
            if (investmentSize == null) {
              unfilledKeyList.add(mandatoryFieldsEnum);
            }
          }
          break;

        case AboutDeal_kpis:
          if (deal.getKpis() == null || deal.getKpis().isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);

          }
          break;
        case AboutDeal_initialTicket:
          Double initialTicket = deal.getFirstInvestment().getInitialTicket();
          if (initialTicket == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
            break;
          }
          if (deal.getInvestmentTypeParameter().equals(DealTypeEnum.COINV)) {
            initialTicket = deal.getSecondInvestment().getInitialTicket();
            if (initialTicket == null) {
              unfilledKeyList.add(mandatoryFieldsEnum);
            }
          }
          break;
        case AboutDeal_initialTicketLcy:
          Double initialTicketLcy = deal.getFirstInvestment().getInitialTicketLcy();
          if (initialTicketLcy == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
            break;
          }
          if (deal.getInvestmentTypeParameter().equals(DealTypeEnum.COINV)) {
            initialTicket = deal.getSecondInvestment().getInitialTicketLcy();
            if (initialTicket == null) {
              unfilledKeyList.add(mandatoryFieldsEnum);
            }
          }
          break;
        case AboutDeal_potentialFollowOnInvestment:
          Double potentialFollowOnInvestment = deal.getFirstInvestment()
              .getPotentialFollowOnInvestment();
          if (potentialFollowOnInvestment == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
            break;
          }
          if (deal.getInvestmentTypeParameter().equals(DealTypeEnum.COINV)) {
            potentialFollowOnInvestment = deal.getSecondInvestment()
                .getPotentialFollowOnInvestment();
            if (potentialFollowOnInvestment == null) {
              unfilledKeyList.add(mandatoryFieldsEnum);
            }
          }
          break;
        case AboutDeal_currency:
          Currency currency = deal.getCurrency();
          if (currency == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_operationType:
          Parameter operationType = deal.getOperationType();
          if (operationType == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_cashInAmount:
          Double cashInAmount = deal.getCashInAmount();
          if (cashInAmount == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_cashOutAmount:
          Double cashOutAmount = deal.getCashOutAmount();
          if (cashOutAmount == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_hotDeal:
          OrderedParameter orderedParameter = deal.getHotDeal();
          if (orderedParameter == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_subStatus:
          Parameter subSTatus = deal.getSubStatus();
          if (subSTatus == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_quality:
          Parameter quality = deal.getQuality();
          if (quality == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_exchangeRate:
          if (deal.getExchangeRate() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /* +------------------------- Main terms --------------------------------+ */
        case AboutDeal_investmentThesis:
          String investmentThesis = deal.getInvestmentThesis();
          if (investmentThesis == null || investmentThesis.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_sourcingContext:
          String sourcingContext = deal.getSourcingContext();
          if (sourcingContext == null || sourcingContext.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_impactThesis:
          String impactThesis = deal.getImpactThesis();
          if (impactThesis == null || impactThesis.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_useOfFunds:
          String useOfFunds = deal.getUseOfFunds();
          if (useOfFunds == null || useOfFunds.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_identifiedRisk:
          String identifiedRisk = deal.getIdentifiedRisk();
          if (identifiedRisk == null || identifiedRisk.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_soughtTransaction:
          String soughtTransaction = deal.getSoughtTransaction();
          if (soughtTransaction == null || soughtTransaction.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_descriptionApprovedTransaction:
          String descriptionApprovedTransaction = deal.getDescriptionApprovedTransaction();
          if (descriptionApprovedTransaction == null
              || descriptionApprovedTransaction.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /* +------------------------- IC Approval --------------------------------+ */
        case AboutDeal_icApproval:
          Boolean icApproval = deal.getIcApproval();
          if (icApproval == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_icApprovalDate:
          Date icApprovalDate = deal.getIcApprovalDate();
          if (icApprovalDate == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_eqLcy:
          Double eqLcy = deal.getEqLcy();
          if (eqLcy == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_quasiEqLcy:
          Double quasiEqLcy = deal.getQuasiEqLcy();
          if (quasiEqLcy == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_eqFcy:
          Double eqFcy = deal.getEqFcy();
          if (eqFcy == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_quasiEqFcy:
          Double quasiEqFcy = deal.getQuasiEqFcy();
          if (quasiEqFcy == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /*
         * +------------------------- Financials at entry
         * --------------------------------+
         */
        case AboutDeal_asOfDate:
          Date asOfDate = deal.getAsOfDate();
          if (asOfDate == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_financialsCurrency:
          Currency financialsCurrency = deal.getCompany().getFinancialsCurrency();
          if (financialsCurrency == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_premoneyEval:
          Double premoneyEval = deal.getPremoneyEval();
          if (premoneyEval == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_postmoneyEval:
          Double postmoneyEval = deal.getPostmoneyEval();
          if (postmoneyEval == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_sales:
          Double sales = deal.getSales();
          if (sales == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_ebitda:
          Double ebitda = deal.getCompany().getEbitda();
          if (ebitda == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_netIncome:
          Double netIncome = deal.getCompany().getNetIncome();
          if (netIncome == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_netEquity:
          Double netEquity = deal.getCompany().getNetEquity();
          if (netEquity == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_netDebt:
          Double netDebt = deal.getCompany().getNetDebt();
          if (netDebt == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_totalAssets:
          Double totalAssets = deal.getCompany().getTotalAssets();
          if (totalAssets == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_salaries:
          Double salaries = deal.getCompany().getSalaries();
          if (salaries == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_numberOfEmployees:
          Long numberOfEmployees = deal.getCompany().getNumberOfEmployees();
          if (numberOfEmployees == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /*
         * +------------------------- Multiples at entry
         * --------------------------------+
         */
        case AboutDeal_turnover:
          Double turnover = deal.getCompany().getTurnover();
          if (turnover == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_priceEarning:
          Double priceEarning = deal.getPriceEarning();
          if (priceEarning == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_priceToBook:
          Double priceToBook = deal.getPriceToBook();
          if (priceToBook == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_comments:
          String comments = deal.getComments();
          if (comments == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_documents:
          List<Document> documents = deal.getDocuments();
          if (documents == null || documents.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /*
         * +------------------------- Other information
         * --------------------------------+
         */
        case AboutDeal_dealLead:
          AIUser dealLead = deal.getDealLead();
          if (dealLead == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_dealSources:
          Set<DealSource> dealSources = deal.getDealSources();
          if (dealSources == null || dealSources.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_sellers:
          Set<AfricinvestEntity> sellers = deal.getSellers();
          if (sellers == null || sellers.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_dealOwners:
          Set<AIUser> dealOwners = deal.getDealOwners();
          if (dealOwners == null || dealOwners.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_spv:
          SPV spv = deal.getSpv();
          if (spv == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_dropboxLink:
          String dropboxLink = deal.getCompany().getDropboxLink();
          if (dropboxLink == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;

        /*
         * +--------------------------------------------------------------------------+
         */
        /* +----------------- ABOUT COMPANY ------------------------+ */
        /*
         * +--------------------------------------------------------------------------+
         */

        /*
         * +------------------------- Main information --------------------------------+
         */

        case AboutCompany_name:
          String name = deal.getCompany().getName();
          if (name == null || name.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_shortName:
          String shortName = deal.getCompany().getShortName();
          if (shortName == null || shortName.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_alias:
          String alias = deal.getCompany().getAlias();
          if (alias == null || alias.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_anticipatedOwnership:
          if (deal.getCompany().getAnticipatedOwnership() == null
              || deal.getCompany().getAnticipatedOwnership().isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_femaleLed:
          if (deal.getCompany().getFemaleLed() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_youthLed:
          if (deal.getCompany().getYouthLed() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_parentGroup:
          AfricinvestEntity parentGroup = deal.getCompany().getParentGroup();
          if (parentGroup == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_monitoringCategory:
          Parameter monitoringCategory = deal.getCompany().getMonitoringCategory();
          if (monitoringCategory == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_logo:
          Document document = deal.getCompany().getCompanyLogo();
          if (document == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_tags:
          if (deal.getCompany().getTags().isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_phone:
          if (deal.getCompany().getPhone().isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_rib:
          if (deal.getCompany().getRib().isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_uniqueIdentifier:
          if (deal.getCompany().getUniqueIdentifier().isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /* +------------------------- Region --------------------------------+ */

        case AboutCompany_office:
          Office office = deal.getCompany().getOffice();
          if (office == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_country:
          Address country = deal.getCompany().getFullAddress();
          if (country == null || country.getCountry() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_address:
          Address address = deal.getCompany().getFullAddress();
          if (address == null || address.getAddress() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_city:
          Address fullAddress = deal.getCompany().getFullAddress();
          if (fullAddress == null || fullAddress.getCity() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_state:
          Address companyAddress = deal.getCompany().getFullAddress();
          if (companyAddress == null || companyAddress.getState() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_zipcode:
          Address fullAddress1 = deal.getCompany().getFullAddress();
          if (fullAddress1 == null || (fullAddress1.getZip() == null || fullAddress1.getZip().isEmpty())) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;

        case AboutDeal_countriesOfOperations:
          List<Location> countriesOfOperations = deal.getCompany().getCountriesOfOperations();
          if (countriesOfOperations == null || countriesOfOperations.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_governorate:
          Address fullAddress2 = deal.getCompany().getFullAddress();
          if (fullAddress2 == null || fullAddress2.getGovernorate() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_delegation:
          Address fullAddress3 = deal.getCompany().getFullAddress();
          if (fullAddress3 == null || fullAddress3.getDelegation() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /*
         * +------------------------- Other information
         * --------------------------------+
         */

        case AboutCompany_website:
          String website = deal.getCompany().getWebsite();
          if (website == null || website.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_auditors:
          AfricinvestEntity auditors = deal.getCompany().getAuditors();
          if (auditors == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_eAndgCategory:
          Parameter eAndgCategory = deal.getCompany().getEAndgCategory();
          if (eAndgCategory == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_legalFiles:
          List<Document> legalFiles = deal.getCompany().getLegalFiles();
          if (legalFiles == null || legalFiles.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_legalForm:
          Parameter legalForm = deal.getCompany().getLegalForm();
          if (legalForm == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_investmentRange:
          Parameter investmentRange = deal.getInvestmentRange();
          if (investmentRange == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_allocationCriteria:
          String allctCrit = deal.getAllctCrit();
          if (allctCrit == null || allctCrit.equals("")) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutDeal_singleInvestment:
          Boolean inv = deal.getSingleCountryInvest();
          if (inv == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_mainContacts:
          Set<AfricinvestEntity> africinvestEntities = deal.getCompany().getContacts();
          if (africinvestEntities == null || africinvestEntities.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_businessModelType:
          Parameter businessModelType = deal.getCompany().getBusinessModelType();
          if (businessModelType == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;

        case AboutCompany_description:
          String description = deal.getCompany().getDescription();
          if (description == null || description.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;

        case AboutCompany_stakeholders:
          String stakeholder = deal.getCompany().getKeyStakeholders();
          if (stakeholder == null || stakeholder.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /* +------------------------- Activity --------------------------------+ */
        case AboutCompany_dropDownSectors:
          List<GICS> sectors = deal.getCompany().getCompanySector();
          List<GICS> sectors1 = deal.getCompany().getCompanyGroupIndustry();
          ;
          if ((sectors == null || sectors1 == null || sectors.isEmpty() || sectors1.isEmpty())) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;

        case AboutCompany_treeSectors:
          List<GICS> treeSectors = deal.getCompany().getSectors();
          ;
          if (treeSectors.isEmpty() || treeSectors == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_financialESGSector:
          Parameter financialESGSector = deal.getCompany().getFinancialESGSector();
          if (financialESGSector == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_africinvestSector:
          Parameter africinvestSector = deal.getCompany().getAfricinvestSector();
          if (africinvestSector == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_businessDescription:
          String businessDescription = deal.getCompany().getBusinessDescription();
          if (businessDescription == null || businessDescription.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /* +------------------- Main financials (in Thousands) -----------------+ */
        case AboutCompany_asOfYear:
          Integer asOfYear = deal.getCompany().getAsOfYear();
          if (asOfYear == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_turnover:
          Double turnoverCompany = deal.getCompany().getTurnover();
          if (turnoverCompany == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_numberOfEmployees:
          Long numberOfEmployeesCompany = deal.getCompany().getNumberOfEmployees();
          if (numberOfEmployeesCompany == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_totalAssets:
          Double totalAssetsCompany = deal.getCompany().getTotalAssets();
          if (totalAssetsCompany == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_ebitda:
          Double ebitdaCompany = deal.getCompany().getEbitda();
          if (ebitdaCompany == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_netIncome:
          Double netIncomeCompany = deal.getCompany().getNetIncome();
          if (netIncomeCompany == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_netDebt:
          Double netDebtCompany = deal.getCompany().getNetDebt();
          if (netDebtCompany == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_equity:
          Double equity = deal.getCompany().getEquity();
          if (equity == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /* +----------------------- Shareholding --------------------------------+ */
        case AboutCompany_shareholdingText:
          String shareholdingText = deal.getCompany().getShareholdingText();
          if (shareholdingText == null || shareholdingText.isEmpty()) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        /* +---------------------------- Dates --------------------------------+ */
        case AboutCompany_identificationYear:
          Integer identificationYear = deal.getCompany().getIdentificationYear();
          if (identificationYear == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_dateOfStartOfActivity:
          Date dateOfStartOfActivity = deal.getCompany().getDateOfStartOfActivity();
          if (dateOfStartOfActivity == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_incorporationDate:
          Date incorporationDate = deal.getCompany().getIncorporationDate();
          if (incorporationDate == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
        case AboutCompany_closingDate:
          if (deal.getCompany().getClosingDate() == null) {
            unfilledKeyList.add(mandatoryFieldsEnum);
          }
          break;
      }
    }
    return unfilledKeyList;
  }
}
