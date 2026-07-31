package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.service.Deal.IDealStaticFieldsDataIntegrityService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class DealStaticFieldsDataIntegrityServiceImpl implements IDealStaticFieldsDataIntegrityService {


  private final DealRepository dealRepository;
  private final StatusRepository statusRepository;

  @Transactional
  @Override
  public List<MandatoryFieldsEnum> getNotFilledMandatoryFields(Long dealId,
      Set<OverviewFields> mandatoryFields, Long requestedStatusId) {
    List<MandatoryFieldsEnum> unfilledKeyList = new ArrayList<>();
    Set<MandatoryFieldsEnum> mandatoryFieldsEnumList = new HashSet<>();
    mandatoryFieldsEnumList.addAll(mandatoryFields.stream().map(OverviewFields::getMandatoryFieldsEnum).collect(Collectors.toSet()));
    Deal deal = dealRepository.findById(dealId).orElse(null);
    Status reqStatus = statusRepository.findById(requestedStatusId).orElse(null);
    if (reqStatus.getRelatedConcreteStatus() != null && reqStatus.getRelatedConcreteStatus().equals(DealStatusEnum.IN_PORTFOLIO)) {
      mandatoryFieldsEnumList.add(MandatoryFieldsEnum.AboutDeal_investmentEntity);
    }
    for (MandatoryFieldsEnum mandatoryFieldsEnum : mandatoryFieldsEnumList) {
      if (isMandatoryFieldNotFilled(mandatoryFieldsEnum, deal)) {
        unfilledKeyList.add(mandatoryFieldsEnum);
      }
    }
    return unfilledKeyList;
  }

  public boolean isMandatoryFieldNotFilled(MandatoryFieldsEnum mandatoryFieldsEnum,
      Deal deal) {
    return isCompanyMandatoryFieldNotFilled(mandatoryFieldsEnum, deal) || isDealMandatoryFieldNotFilled(mandatoryFieldsEnum, deal);
  }


  public boolean isCompanyMandatoryFieldNotFilled(MandatoryFieldsEnum mandatoryFieldsEnum,
      Deal deal) {

    return switch (mandatoryFieldsEnum) {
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

      case AboutCompany_name -> (deal.getCompany().getName() == null || deal.getCompany().getName().isEmpty());
      case AboutCompany_shortName -> (deal.getCompany().getShortName() == null || deal.getCompany().getShortName().isEmpty());
      case AboutCompany_alias -> (deal.getCompany().getAlias() == null || deal.getCompany().getAlias().isEmpty());
      case AboutCompany_anticipatedOwnership -> (deal.getCompany().getAnticipatedOwnership() == null
          || deal.getCompany().getAnticipatedOwnership().isEmpty());
      case AboutCompany_femaleLed -> (deal.getCompany().getFemaleLed() == null);
      case AboutCompany_youthLed -> (deal.getCompany().getYouthLed() == null);
      case AboutCompany_parentGroup -> (deal.getCompany().getParentGroup() == null);
      case AboutCompany_monitoringCategory -> (deal.getCompany().getMonitoringCategory() == null);
      case AboutCompany_logo -> (deal.getCompany().getCompanyLogo() == null);
      case AboutCompany_tags -> (deal.getCompany().getTags().isEmpty());
      case AboutCompany_phone -> (deal.getCompany().getPhone() == null || deal.getCompany().getPhone().isEmpty());
      case AboutCompany_rib -> (deal.getCompany().getRib() == null || deal.getCompany().getRib().isEmpty());
      case AboutCompany_uniqueIdentifier ->
          (deal.getCompany().getUniqueIdentifier() == null || deal.getCompany().getUniqueIdentifier().isEmpty());
      /* +------------------------- Region --------------------------------+ */

      case AboutCompany_office -> (deal.getCompany().getOffice() == null);
      case AboutCompany_country -> (deal.getCompany().getFullAddress() == null || deal.getCompany().getFullAddress().getCountry() == null);
      case AboutCompany_address -> (deal.getCompany().getFullAddress() == null || deal.getCompany().getFullAddress().getAddress() == null);
      case AboutCompany_city -> (deal.getCompany().getFullAddress() == null || deal.getCompany().getFullAddress().getCity() == null);
      case AboutCompany_state -> (deal.getCompany().getFullAddress() == null || deal.getCompany().getFullAddress().getState() == null);
      case AboutCompany_zipcode ->
          (deal.getCompany().getFullAddress() == null || (deal.getCompany().getFullAddress().getZip() == null || deal.getCompany()
              .getFullAddress().getZip().isEmpty()));
      case AboutDeal_countriesOfOperations ->
          (deal.getCompany().getCountriesOfOperations() == null || deal.getCompany().getCountriesOfOperations().isEmpty());
      case AboutCompany_governorate ->
          (deal.getCompany().getFullAddress() == null || deal.getCompany().getFullAddress().getGovernorate() == null);
      case AboutCompany_delegation ->
          (deal.getCompany().getFullAddress() == null || deal.getCompany().getFullAddress().getDelegation() == null);

      /*
       * +------------------------- Other information
       * --------------------------------+
       */

      case AboutCompany_website -> (deal.getCompany().getWebsite() == null || deal.getCompany().getWebsite().isEmpty());
      case AboutCompany_auditors -> (deal.getCompany().getAuditors() == null);
      case AboutCompany_eAndgCategory -> (deal.getCompany().getEAndgCategory() == null);
      case AboutCompany_legalFiles -> (deal.getCompany().getLegalFiles() == null || deal.getCompany().getLegalFiles().isEmpty());
      case AboutCompany_legalForm -> (deal.getCompany().getLegalForm() == null);
      case AboutDeal_investmentRange -> (deal.getInvestmentRange() == null);
      case AboutDeal_allocationCriteria -> (deal.getAllctCrit() == null || deal.getAllctCrit().equals(""));
      case AboutDeal_singleInvestment -> (deal.getSingleCountryInvest() == null);
      case AboutCompany_mainContacts -> (deal.getCompany().getContacts() == null || deal.getCompany().getContacts().isEmpty());
      case AboutCompany_businessModelType -> (deal.getCompany().getBusinessModelType() == null);
      case AboutCompany_description -> (deal.getCompany().getDescription() == null || deal.getCompany().getDescription().isEmpty());
      case AboutCompany_stakeholders ->
          (deal.getCompany().getKeyStakeholders() == null || deal.getCompany().getKeyStakeholders().isEmpty());
      /* +------------------------- Activity --------------------------------+ */
      case AboutCompany_dropDownSectors ->
          ((deal.getCompany().getCompanySector() == null || deal.getCompany().getCompanyGroupIndustry() == null
              || deal.getCompany().getCompanySector().isEmpty() || deal.getCompany().getCompanyGroupIndustry().isEmpty()));
      case AboutCompany_treeSectors -> (deal.getCompany().getSectors() == null || deal.getCompany().getSectors().isEmpty());
      case AboutCompany_financialESGSector -> (deal.getCompany().getFinancialESGSector() == null);
      case AboutCompany_africinvestSector -> (deal.getCompany().getAfricinvestSector() == null);
      case AboutCompany_businessDescription ->
          (deal.getCompany().getBusinessDescription() == null || deal.getCompany().getBusinessDescription().isEmpty());
      /* +------------------- Main financials (in Thousands) -----------------+ */
      case AboutCompany_asOfYear -> (deal.getCompany().getAsOfYear() == null);
      case AboutCompany_companyCurrency -> (deal.getCompany().getCurrency() == null);
      case AboutCompany_turnover -> (deal.getCompany().getTurnover() == null);
      case AboutCompany_numberOfEmployees -> (deal.getCompany().getNumberOfEmployees() == null);
      case AboutCompany_totalAssets -> (deal.getCompany().getTotalAssets() == null);
      case AboutCompany_ebitda -> (deal.getCompany().getEbitda() == null);
      case AboutCompany_netIncome -> (deal.getCompany().getNetIncome() == null);
      case AboutCompany_netDebt -> (deal.getCompany().getNetDebt() == null);
      case AboutCompany_equity -> (deal.getCompany().getEquity() == null);
      /* +----------------------- Shareholding --------------------------------+ */
      case AboutCompany_shareholdingText ->
          (deal.getCompany().getShareholdingText() == null || deal.getCompany().getShareholdingText().isEmpty());
      /* +---------------------------- Dates --------------------------------+ */
      case AboutCompany_identificationYear -> (deal.getCompany().getIdentificationYear() == null);
      case AboutCompany_dateOfStartOfActivity -> (deal.getCompany().getDateOfStartOfActivity() == null);
      case AboutCompany_incorporationDate -> (deal.getCompany().getIncorporationDate() == null);
      case AboutCompany_closingDate -> (deal.getCompany().getClosingDate() == null);
      default -> false;
    };
  }

  public boolean isDealMandatoryFieldNotFilled(MandatoryFieldsEnum mandatoryFieldsEnum,
      Deal deal) {

    boolean coinv =
        deal.getInvestmentTypeParameter() != null && deal.getInvestmentTypeParameter().getInvestmentType().equals(DealTypeEnum.COINV);
    return switch (mandatoryFieldsEnum) {

      /*
       * +--------------------------------------------------------------------------+
       */
      /* +----------------- ABOUT DEAL --------------------------+ */
      /*
       * +--------------------------------------------------------------------------+
       */

      /* +------------------------- Deal Profile --------------------------------+ */
      case AboutDeal_investmentType -> deal.getInvestmentTypeParameter() == null;
      case AboutDeal_revenue -> deal.getCompany().getRevenue() == null;
      case AboutDeal_investmentEntity -> (deal.getFirstInvestment().getInvestmentEntity() == null ||
          (coinv && !deal.getCoInvestments().stream().map(InvestmentEntity::getInvestmentEntity).filter(Objects::isNull).toList()
              .isEmpty()));
      case AboutDeal_investmentSize -> (deal.getFirstInvestment().getInvestmentSize() == null ||
          (coinv && !deal.getCoInvestments().stream().map(InvestmentEntity::getInvestmentSize).filter(Objects::isNull).toList().isEmpty()));
      case AboutDeal_investmentSizeLcy -> (deal.getFirstInvestment().getInvestmentSizeLcy() == null ||
          (coinv && !deal.getCoInvestments().stream().map(InvestmentEntity::getInvestmentSizeLcy).filter(Objects::isNull).toList()
              .isEmpty()));
      case AboutDeal_kpis -> (deal.getKpis() == null || deal.getKpis().isEmpty());
      case AboutDeal_initialTicket -> (deal.getFirstInvestment().getInitialTicket() == null ||
          coinv && !deal.getCoInvestments().stream().map(InvestmentEntity::getInitialTicket).filter(Objects::isNull).toList().isEmpty());
      case AboutDeal_initialTicketLcy -> (deal.getFirstInvestment().getInitialTicketLcy() == null ||
          coinv && !deal.getCoInvestments().stream().map(InvestmentEntity::getInitialTicketLcy).filter(Objects::isNull).toList().isEmpty());
      case AboutDeal_potentialFollowOnInvestment -> (deal.getFirstInvestment().getPotentialFollowOnInvestment() == null ||
          (coinv && !deal.getCoInvestments().stream().map(InvestmentEntity::getPotentialFollowOnInvestment).filter(Objects::isNull)
              .toList().isEmpty()));
      case AboutDeal_currency -> (deal.getCurrency() == null);
      case AboutDeal_operationType -> (deal.getOperationType() == null);
      case AboutDeal_cashInAmount -> (deal.getCashInAmount() == null);
      case AboutDeal_cashOutAmount -> (deal.getCashOutAmount() == null);
      case AboutDeal_hotDeal -> (deal.getHotDeal() == null);
      case AboutDeal_subStatus -> (deal.getSubStatus() == null);
      case AboutDeal_quality -> (deal.getQuality() == null);
      case AboutDeal_exchangeRate -> (deal.getExchangeRate() == null);
      /* +------------------------- Main terms --------------------------------+ */
      case AboutDeal_investmentThesis -> (deal.getInvestmentThesis() == null || deal.getInvestmentThesis().isEmpty());
      case AboutDeal_sourcingContext -> (deal.getSourcingContext() == null || deal.getSourcingContext().isEmpty());
      case AboutDeal_impactThesis -> (deal.getImpactThesis() == null || deal.getImpactThesis().isEmpty());
      case AboutDeal_useOfFunds -> (deal.getUseOfFunds() == null || deal.getUseOfFunds().isEmpty());
      case AboutDeal_identifiedRisk -> (deal.getIdentifiedRisk() == null || deal.getIdentifiedRisk().isEmpty());
      case AboutDeal_soughtTransaction -> (deal.getSoughtTransaction() == null || deal.getSoughtTransaction().isEmpty());
      case AboutDeal_descriptionApprovedTransaction -> (deal.getDescriptionApprovedTransaction() == null
          || deal.getDescriptionApprovedTransaction().isEmpty());
      /* +------------------------- IC Approval --------------------------------+ */
      case AboutDeal_icApproval -> (deal.getIcApproval() == null);
      case AboutDeal_icApprovalDate -> (deal.getIcApprovalDate() == null);
      case AboutDeal_eqLcy -> (deal.getEqLcy() == null);
      case AboutDeal_quasiEqLcy -> (deal.getQuasiEqLcy() == null);
      case AboutDeal_eqFcy -> (deal.getEqFcy() == null);
      case AboutDeal_quasiEqFcy -> (deal.getQuasiEqFcy() == null);
      /*
       * +------------------------- Financials at entry
       * --------------------------------+
       */
      case AboutDeal_asOfDate -> (deal.getAsOfDate() == null);
      case AboutDeal_financialsCurrency -> (deal.getCompany().getFinancialsCurrency() == null);
      case AboutDeal_premoneyEval -> (deal.getPremoneyEval() == null);
      case AboutDeal_postmoneyEval -> (deal.getPostmoneyEval() == null);
      case AboutDeal_sales -> (deal.getSales() == null);
      case AboutDeal_ebitda -> (deal.getCompany().getEbitda() == null);
      case AboutDeal_netIncome -> (deal.getCompany().getNetIncome() == null);
      case AboutDeal_netEquity -> (deal.getCompany().getNetEquity() == null);
      case AboutDeal_netDebt -> (deal.getCompany().getNetDebt() == null);
      case AboutDeal_totalAssets -> (deal.getCompany().getTotalAssets() == null);
      case AboutDeal_salaries -> (deal.getCompany().getSalaries() == null);
      case AboutDeal_numberOfEmployees -> (deal.getCompany().getNumberOfEmployees() == null);
      /*
       * +------------------------- Multiples at entry
       * --------------------------------+
       */
      case AboutDeal_turnover -> (deal.getCompany().getTurnover() == null);
      case AboutDeal_priceEarning -> (deal.getPriceEarning() == null);
      case AboutDeal_priceToBook -> (deal.getPriceToBook() == null);
      case AboutDeal_comments -> (deal.getComments() == null);
      case AboutDeal_documents -> (deal.getDocuments() == null || deal.getDocuments().isEmpty());
      /*
       * +------------------------- Other information
       * --------------------------------+
       */
      case AboutDeal_dealLead -> (deal.getDealLead() == null);
      case AboutDeal_dealSources -> (deal.getDealSources() == null || deal.getDealSources().isEmpty());
      case AboutDeal_sellers -> (deal.getSellers() == null || deal.getSellers().isEmpty());
      case AboutDeal_dealOwners -> (deal.getDealOwners() == null || deal.getDealOwners().isEmpty());
      case AboutDeal_spv -> (deal.getSpv() == null);
      case AboutDeal_dropboxLink -> (deal.getCompany().getDropboxLink() == null);
      default -> false;
    };
  }


}
