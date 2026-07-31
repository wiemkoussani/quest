package com.africinvest.erp.service.impl.process;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.workflow.FillFieldsFormTask;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.deal.DealDetailsDto;
import com.africinvest.erp.dto.deal.InvestmentEntityDto;
import com.africinvest.erp.dto.task.TaskFormFieldsDto;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.service.process.IProcessDealCompanyStaticFieldsDataIntegrityService;
import com.africinvest.erp.service.process.IProcessDealStaticFieldsDataIntegrityService;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProcessDealStaticFieldsDataIntegrityServiceImpl implements IProcessDealStaticFieldsDataIntegrityService {

  private final IProcessDealCompanyStaticFieldsDataIntegrityService processDealCompanyStaticFieldsDataIntegrityService;

  @Override
  public List<MandatoryFieldsEnum> getNotFilledMandatoryFields(FillFieldsFormTask formTask,
      TaskFormFieldsDto taskFormFields, Deal deal) {
    List<MandatoryFieldsEnum> mandatoryFieldsEnumList = formTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition().getMandatoryFields().stream()
        .toList();
    List<MandatoryFieldsEnum> unfilledKeyList = new ArrayList<>();
    DealDetailsDto dealDetailsDto = null;
    CompanyDetailsDto companyDetailsDto = null;
    if (taskFormFields != null) {
      dealDetailsDto = taskFormFields.getDealDetails();
      companyDetailsDto = taskFormFields.getCompanyDetails();
    }

    for (MandatoryFieldsEnum mandatoryFieldsEnum : mandatoryFieldsEnumList) {
      if (isMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, dealDetailsDto, companyDetailsDto)) {
        unfilledKeyList.add(mandatoryFieldsEnum);
      }
    }
    unfilledKeyList.addAll(processDealCompanyStaticFieldsDataIntegrityService
        .getNotFilledMandatoryFields(formTask, taskFormFields, deal));
    return unfilledKeyList;
  }

  public boolean isMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum, DealDetailsDto dealDetailsDto,
      CompanyDetailsDto companyDetailsDto) {
    return isDealProfileMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, dealDetailsDto)
        || isMainTermsMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, dealDetailsDto)
        || isMultiplesAtEntryMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, dealDetailsDto, companyDetailsDto)
        || isFinancialsAtEntryMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, dealDetailsDto, companyDetailsDto)
        || isOtherInformationMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, dealDetailsDto, companyDetailsDto)
        || isICApprovalMandatoryFieldNotFilled(deal, mandatoryFieldsEnum, dealDetailsDto);
  }


  public boolean isDealProfileMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum, DealDetailsDto dealDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_investmentType -> ((dealDetailsDto != null && dealDetailsDto.getInvestmentType() == null) || (
          deal != null && deal.getInvestmentTypeParameter() == null));
      case AboutDeal_investmentEntity -> ((dealDetailsDto != null && (dealDetailsDto.getFirstInvestmentEntity()
          .getInvestmentEntity() == null || (
          dealDetailsDto.getInvestmentType().getInvestmentType().equals(DealTypeEnum.COINV)
              && !dealDetailsDto.getCoInvestmentEntities().stream().map(InvestmentEntityDto::getInvestmentEntity).filter(Objects::isNull)
              .toList()
              .isEmpty())))
          || (deal != null && ((deal.getFirstInvestment().getInvestmentEntity() == null) || (
          deal.getInvestmentTypeParameter() != null && deal.getInvestmentTypeParameter().getInvestmentType()
              .equals(DealTypeEnum.COINV)
              && !deal.getCoInvestments().stream().map(InvestmentEntity::getInvestmentEntity).filter(Objects::isNull).toList()
              .isEmpty()))));
      case AboutDeal_investmentSize -> ((dealDetailsDto != null && ((
          dealDetailsDto.getFirstInvestmentEntity().getInvestmentSize() == null) || (
          dealDetailsDto.getInvestmentType().getInvestmentType().equals(DealTypeEnum.COINV)
              && !dealDetailsDto.getCoInvestmentEntities().stream().map(InvestmentEntityDto::getInvestmentSize).filter(Objects::isNull)
              .toList()
              .isEmpty()))) || (
          deal != null && ((deal.getFirstInvestment().getInvestmentSize() == null) || (
              deal.getInvestmentTypeParameter() != null && deal.getInvestmentTypeParameter().getInvestmentType()
                  .equals(DealTypeEnum.COINV)
                  && !deal.getCoInvestments().stream().map(InvestmentEntity::getInvestmentSize).filter(Objects::isNull).toList()
                  .isEmpty()))));
      case AboutDeal_investmentSizeLcy -> ((dealDetailsDto != null && ((dealDetailsDto.getFirstInvestmentEntity()
          .getInvestmentSizeLcy() == null) || (
          dealDetailsDto.getInvestmentType().getInvestmentType().equals(DealTypeEnum.COINV)
              && !dealDetailsDto.getCoInvestmentEntities().stream().map(InvestmentEntityDto::getInvestmentSizeLcy).filter(Objects::isNull)
              .toList()
              .isEmpty())))
          || (deal != null && ((deal.getFirstInvestment().getInvestmentSizeLcy() == null) || (
          deal.getInvestmentTypeParameter() != null && deal.getInvestmentTypeParameter().getInvestmentType()
              .equals(DealTypeEnum.COINV)
              && !deal.getCoInvestments().stream().map(InvestmentEntity::getInvestmentSizeLcy).filter(Objects::isNull).toList()
              .isEmpty()))));
      case AboutDeal_initialTicket -> ((dealDetailsDto != null && (
          (dealDetailsDto.getFirstInvestmentEntity().getInitialTicket() == null) || (
              dealDetailsDto.getInvestmentType().getInvestmentType().equals(DealTypeEnum.COINV)
                  && !dealDetailsDto.getCoInvestmentEntities().stream().map(InvestmentEntityDto::getInitialTicket).filter(Objects::isNull)
                  .toList().isEmpty())))
          || (deal != null && ((deal.getFirstInvestment().getInitialTicket() == null) || (
          deal.getInvestmentTypeParameter() != null &&
              deal.getInvestmentTypeParameter().getInvestmentType().equals(DealTypeEnum.COINV) &&
              !deal.getCoInvestments().stream().map(InvestmentEntity::getInitialTicket).filter(Objects::isNull).toList().isEmpty()))));
      case AboutDeal_initialTicketLcy -> ((dealDetailsDto != null && (
          (dealDetailsDto.getFirstInvestmentEntity().getInitialTicketLcy() == null) || (
              dealDetailsDto.getInvestmentType().getInvestmentType().equals(DealTypeEnum.COINV)
                  && !dealDetailsDto.getCoInvestmentEntities().stream().map(InvestmentEntityDto::getInitialTicketLcy)
                  .filter(Objects::isNull).toList()
                  .isEmpty())))
          || (deal != null && ((deal.getFirstInvestment().getInitialTicketLcy() == null) || (
          deal.getInvestmentTypeParameter() != null && deal.getInvestmentTypeParameter().getInvestmentType()
              .equals(DealTypeEnum.COINV)
              && !deal.getCoInvestments().stream().map(InvestmentEntity::getInitialTicketLcy).filter(Objects::isNull).toList()
              .isEmpty()))));
      case AboutDeal_potentialFollowOnInvestment -> ((dealDetailsDto != null && ((dealDetailsDto.getFirstInvestmentEntity()
          .getPotentialFollowOnInvestment() == null) || (
          dealDetailsDto.getInvestmentType().getInvestmentType().equals(DealTypeEnum.COINV)
              && !dealDetailsDto.getCoInvestmentEntities().stream().map(InvestmentEntityDto::getPotentialFollowOnInvestment)
              .filter(Objects::isNull)
              .toList().isEmpty()))) || (deal != null && (
          (deal.getFirstInvestment().getPotentialFollowOnInvestment() == null) || (
              deal.getInvestmentTypeParameter() != null && deal.getInvestmentTypeParameter().getInvestmentType()
                  .equals(DealTypeEnum.COINV)
                  && !deal.getCoInvestments().stream().map(InvestmentEntity::getPotentialFollowOnInvestment).filter(Objects::isNull)
                  .toList().isEmpty()))));
      case AboutDeal_currency -> ((dealDetailsDto != null && (dealDetailsDto.getCurrency() == null) || (deal != null
          && deal.getCurrency() == null)));
      case AboutDeal_impactThesis -> ((dealDetailsDto != null && (dealDetailsDto.getImpactThesis() == null
          || dealDetailsDto.getImpactThesis().isEmpty())) || (deal != null && (
          deal.getImpactThesis() == null || deal.getImpactThesis().isEmpty())));
      case AboutDeal_operationType -> ((dealDetailsDto != null && dealDetailsDto.getOperationType() == null) || (deal != null
          && (deal.getOperationType() == null)));
      case AboutDeal_cashInAmount -> ((dealDetailsDto != null && dealDetailsDto.getCashInAmount() == null) || (deal != null
          && (deal.getCashInAmount() == null)));
      case AboutDeal_cashOutAmount -> ((dealDetailsDto != null && dealDetailsDto.getCashOutAmount() == null) || (deal != null
          && (deal.getCashOutAmount() == null)));
      case AboutDeal_hotDeal -> ((dealDetailsDto != null && (dealDetailsDto.getHotDeal() == null)) || (deal != null
          && deal.getHotDeal() == null));
      case AboutDeal_subStatus -> ((dealDetailsDto != null && (dealDetailsDto.getSubStatus() == null)) || (deal != null
          && deal.getSubStatus() == null));
      case AboutDeal_quality -> ((dealDetailsDto != null && dealDetailsDto.getQuality() == null) || (deal != null
          && deal.getQuality() == null));
      case AboutDeal_exchangeRate -> ((dealDetailsDto != null && dealDetailsDto.getExchangeRate() == null) || (deal != null
          && deal.getExchangeRate() == null));
      default -> false;
    };
  }

  public boolean isMainTermsMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum, DealDetailsDto dealDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_investmentThesis -> ((dealDetailsDto != null && (dealDetailsDto.getInvestmentThesis() == null
          || dealDetailsDto.getInvestmentThesis().isEmpty())) || (deal != null && (
          deal.getInvestmentThesis() == null || deal.getInvestmentThesis().isEmpty())));
      case AboutDeal_sourcingContext -> ((dealDetailsDto != null && (dealDetailsDto.getSourcingContext() == null
          || dealDetailsDto.getSourcingContext().isEmpty())) || (deal != null && (
          deal.getSourcingContext() == null || deal.getSourcingContext().isEmpty())));
      case AboutDeal_useOfFunds -> ((dealDetailsDto != null && (dealDetailsDto.getUseOfFunds() == null
          || dealDetailsDto.getUseOfFunds().isEmpty())) || (deal != null && (
          deal.getUseOfFunds() == null || deal.getUseOfFunds().isEmpty())));
      case AboutDeal_identifiedRisk -> ((dealDetailsDto != null && (dealDetailsDto.getIdentifiedRisk() == null
          || dealDetailsDto.getIdentifiedRisk().isEmpty())) || (deal != null && (
          deal.getIdentifiedRisk() == null || deal.getIdentifiedRisk().isEmpty())));
      case AboutDeal_soughtTransaction -> ((dealDetailsDto != null && (dealDetailsDto.getSoughtTransaction() == null
          || dealDetailsDto.getSoughtTransaction().isEmpty())) || (deal != null && (
          deal.getSoughtTransaction() == null || deal.getSoughtTransaction().isEmpty())));
      case AboutDeal_descriptionApprovedTransaction ->
          ((dealDetailsDto != null && (dealDetailsDto.getDescriptionApprovedTransaction() == null
              || dealDetailsDto.getDescriptionApprovedTransaction().isEmpty())) || (deal != null
              && (deal.getDescriptionApprovedTransaction() == null
              || deal.getDescriptionApprovedTransaction().isEmpty())));
      default -> false;
    };
  }

  public boolean isICApprovalMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum, DealDetailsDto dealDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_icApproval -> ((dealDetailsDto != null && dealDetailsDto.getIcApproval() == null) || (deal != null
          && (deal.getIcApproval() == null)));
      case AboutDeal_icApprovalDate -> (dealDetailsDto.getIcApprovalDate() == null);
      case AboutDeal_eqLcy -> ((dealDetailsDto != null && dealDetailsDto.getEqLcy() == null) || (deal != null
          && deal.getEqLcy() == null));
      case AboutDeal_quasiEqLcy -> ((dealDetailsDto != null && dealDetailsDto.getQuasiEqLcy() == null) || (deal != null
          && deal.getQuasiEqLcy() == null));
      case AboutDeal_eqFcy -> ((dealDetailsDto != null && dealDetailsDto.getEqFcy() == null) || (deal != null
          && deal.getEqFcy() == null));
      case AboutDeal_quasiEqFcy -> ((dealDetailsDto != null && dealDetailsDto.getQuasiEqFcy() == null) || (deal != null
          && deal.getQuasiEqFcy() == null));
      default -> false;
    };
  }

  public boolean isFinancialsAtEntryMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum,
      DealDetailsDto dealDetailsDto,
      CompanyDetailsDto companyDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_asOfDate -> ((dealDetailsDto != null && companyDetailsDto != null
          && dealDetailsDto.getAsOfDate() == null) || (deal != null
          && deal.getAsOfDate() == null));
      case AboutDeal_financialsCurrency -> ((companyDetailsDto != null && companyDetailsDto.getFinancialsCurrency() == null) || (
          deal != null && deal.getCompany().getFinancialsCurrency() == null));
      case AboutDeal_premoneyEval -> ((dealDetailsDto != null && dealDetailsDto.getPremoneyEval() == null) || (deal != null
          && deal.getPremoneyEval() == null));
      case AboutDeal_postmoneyEval -> ((dealDetailsDto != null && dealDetailsDto.getPostmoneyEval() == null) || (deal != null
          && deal.getPostmoneyEval() == null));
      case AboutDeal_sales -> ((dealDetailsDto != null && dealDetailsDto.getSales() == null) || (deal != null
          && deal.getSales() == null));
      case AboutDeal_revenue -> (companyDetailsDto != null && companyDetailsDto.getRevenue() == null || (deal != null
          && deal.getCompany().getRevenue() == null));
      case AboutDeal_ebitda -> ((companyDetailsDto != null && companyDetailsDto.getEbitda() == null) || (deal != null
          && deal.getCompany().getEbitda() == null));
      case AboutDeal_netIncome -> ((companyDetailsDto != null && (companyDetailsDto.getNetIncome() == null
      )) || (deal != null && (
          deal.getCompany().getNetIncome() == null
      )));
      case AboutDeal_netEquity -> ((companyDetailsDto != null && (companyDetailsDto.getNetEquity() == null)) || (
          deal != null && (
              deal.getCompany().getNetEquity() == null)));
      case AboutDeal_netDebt -> ((companyDetailsDto != null && (companyDetailsDto.getNetDebt() == null)) || (
          deal != null && (
              deal.getCompany().getNetDebt() == null)));
      case AboutDeal_totalAssets -> ((companyDetailsDto != null && (companyDetailsDto.getTotalAssets() == null)) || (
          deal != null && (
              deal.getCompany().getTotalAssets() == null)));
      case AboutDeal_salaries -> ((companyDetailsDto != null && companyDetailsDto.getSalaries() == null) || (
          deal != null
              && deal.getCompany().getSalaries() == null));
      case AboutDeal_numberOfEmployees -> ((companyDetailsDto != null && companyDetailsDto.getNumberOfEmployees() == null) || (
          deal != null && deal.getCompany().getNumberOfEmployees() == null));
      case AboutDeal_kpis -> ((dealDetailsDto != null && (dealDetailsDto.getKpis() == null
          || dealDetailsDto.getKpis().isEmpty())) || (
          deal != null && (deal.getKpis() == null || deal.getKpis().isEmpty())));
      default -> false;
    };
  }

  public boolean isMultiplesAtEntryMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum,
      DealDetailsDto dealDetailsDto,
      CompanyDetailsDto companyDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_turnover -> ((companyDetailsDto != null && companyDetailsDto.getTurnover() == null) || (
          deal != null
              && deal.getCompany().getTurnover() == null));
      case AboutDeal_priceEarning -> ((dealDetailsDto != null && dealDetailsDto.getPriceEarning() == null) || (deal != null
          && deal.getPriceEarning() == null));
      case AboutDeal_priceToBook -> ((dealDetailsDto != null && dealDetailsDto.getPriceToBook() == null) || (deal != null
          && deal.getPriceToBook() == null));
      case AboutDeal_comments -> ((dealDetailsDto != null && dealDetailsDto.getComments() == null) || (deal != null
          && deal.getComments() == null));
      case AboutDeal_documents -> ((dealDetailsDto != null && (dealDetailsDto.getDocuments() == null
          || dealDetailsDto.getDocuments().isEmpty())) || (deal != null && (
          deal.getDocuments() == null || deal.getDocuments().isEmpty())));
      default -> false;
    };
  }

  public boolean isOtherInformationMandatoryFieldNotFilled(Deal deal, MandatoryFieldsEnum mandatoryFieldsEnum,
      DealDetailsDto dealDetailsDto,
      CompanyDetailsDto companyDetailsDto) {
    return switch (mandatoryFieldsEnum) {
      case AboutDeal_dealLead -> ((dealDetailsDto != null && dealDetailsDto.getDealLead() == null) || (deal != null
          && deal.getDealLead() == null));
      case AboutDeal_dealSources ->
          ((dealDetailsDto != null && (dealDetailsDto.getDealSources() == null || dealDetailsDto.getDealSources().isEmpty())) ||
              (deal != null && (deal.getDealSources() == null || deal.getDealSources().isEmpty())));
      case AboutDeal_sellers ->
          ((dealDetailsDto != null && (dealDetailsDto.getSellers().stream().toList() == null || dealDetailsDto.getSellers().stream()
              .toList().isEmpty())) ||
              (deal != null && (deal.getSellers().stream().toList() == null || deal.getSellers().stream().toList().isEmpty())));
      case AboutDeal_dealOwners ->
          ((dealDetailsDto != null && (dealDetailsDto.getDealOwners() == null || dealDetailsDto.getDealOwners().isEmpty())) || (
              deal != null
                  && (deal.getDealOwners() == null || deal.getDealOwners().isEmpty())));
      case AboutDeal_spv -> ((dealDetailsDto != null && dealDetailsDto.getSpv() == null) || (deal != null
          && deal.getSpv() == null));
      case AboutDeal_dropboxLink -> ((companyDetailsDto != null && companyDetailsDto.getDropboxLink() == null) || (
          deal != null
              && deal.getCompany().getDropboxLink() == null));
      case AboutCompany_femaleLed -> ((companyDetailsDto != null && companyDetailsDto.getFemaleLed() == null) || (
          deal != null
              && deal.getCompany().getFemaleLed() == null));
      case AboutCompany_youthLed -> ((companyDetailsDto != null && companyDetailsDto.getYouthLed() == null) || (
          deal != null
              && deal.getCompany().getYouthLed() == null));
      default -> false;
    };
  }


}
