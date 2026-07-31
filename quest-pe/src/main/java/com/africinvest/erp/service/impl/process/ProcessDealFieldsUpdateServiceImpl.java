package com.africinvest.erp.service.impl.process;

import static com.africinvest.erp.enumerations.MandatoryFieldsEnum.AboutDeal_dealSources;
import static java.util.stream.Collectors.toSet;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.domain.deal.IcApproval;
import com.africinvest.erp.domain.deal.MainTerm;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.workflow.FillFieldsFormTask;
import com.africinvest.erp.domain.workflow.ProcessMandatoryFieldsDefinition;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.company.CompanyKeyDateRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.IcApprovalRepository;
import com.africinvest.erp.repository.deal.MainTermsRepository;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.process.IProcessDealFieldsUpdateService;
import com.africinvest.utils.CollectionUtils;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ProcessDealFieldsUpdateServiceImpl implements IProcessDealFieldsUpdateService {

  private final DealRepository dealRepository;
  private final SPVMapper spvMapper;
  private final IcApprovalRepository icApprovalRepository;
  private final ICApprovalMapper icApprovalMapper;
  private final MainTermsRepository mainTermsRepository;
  private final ParameterMapper parameterMapper;
  private final CompanyKeyDateRepository companyKeyDateRepository;
  private final ISubmittedFormService submittedFormService;
  private final FundMapper fundMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final AIUserMapper aiUserMapper;
  private final CurrencyMapper currencyMapper;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;
  private final DocumentMapper documentMapper;
  private final DealSourceMapper dealSourceMapper;

  @Override
  public void updateDealMainTerms(FillFieldsFormTask fillFieldsFormTask,
      DealDetailsDto dealDetails) {
    List<Parameter> dynamicDealMainTermMandatoryFields = fillFieldsFormTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition().getDynamicDealMainTermMandatoryFields();
    if (dealDetails.getOverviewMainTerms() != null) {
      List<MainTermDto> mainTermsToRemove = new ArrayList<>();
      dealDetails.getOverviewMainTerms().getMainTerms().forEach(mainTermDto -> {
        MainTerm mainTermDom = fillFieldsFormTask.getProcessInstanceFieldsForm()
            .getProcessInstanceReachedStep().getProcessInstance().getDeal().getMainTerms()
            .stream().filter(mainTerm ->
                mainTerm.getMainTermParameter().getId() == mainTermDto.getMainTermParameter()
                    .getId())
            .findFirst().orElse(null);
        if (mainTermDom != null && !mainTermDto.getValue().isEmpty()
            && dynamicDealMainTermMandatoryFields.contains(mainTermDom.getMainTermParameter())) {
          mainTermDom.setValue(mainTermDto.getValue());
          mainTermsToRemove.add(mainTermDto);
          mainTermsRepository.save(mainTermDom);
        }

      });
      dealDetails.getOverviewMainTerms().getMainTerms().removeAll(mainTermsToRemove);
    }
  }

  @Override
  public void updateDealCompanyKeyDates(FillFieldsFormTask fillFieldsFormTask,
      CompanyDetailsDto companyDetails) {
    List<CompanyKeyDateDto> keyDatesToRemove = new ArrayList<>();
    List<CompanyKeyDateParameter> dynamicCompanyKeyDatesMandatoryFields = fillFieldsFormTask.getProcessInstanceFieldsForm()
        .getProcessMandatoryFieldsDefinition().getDynamicCompanyKeyDatesMandatoryFields();
    companyDetails.getCompanyKeys().forEach(keyDateDto -> {
      CompanyKeyDate keydateDom = fillFieldsFormTask.getProcessInstanceFieldsForm()
          .getProcessInstanceReachedStep().getProcessInstance().getDeal().getCompany()
          .getCompanyKeyDates()
          .stream().filter(keyDate ->
              Objects.equals(keyDate.getCompanyKeyParameter().getId(), keyDateDto.getCompanyKeyParameter()
                  .getId())
          )
          .findFirst().orElse(null);
      if (keydateDom != null && dynamicCompanyKeyDatesMandatoryFields.contains(
          keydateDom.getCompanyKeyParameter())) {
        keydateDom.setDate(keyDateDto.getDate());
        keyDatesToRemove.add(keyDateDto);
        companyKeyDateRepository.save(keydateDom);
      }

    });
    companyDetails.getCompanyKeys().removeAll(keyDatesToRemove);
  }

  @Override
  public void updateDealIcApprovals(FillFieldsFormTask fillFieldsFormTask,
      DealDetailsDto dealDetails) {
    if (dealDetails.getIcApprovals() != null) {
      List<ICApprovalInstrumentType> dynamicICApprovalMandatoryFields = fillFieldsFormTask.getProcessInstanceFieldsForm()
          .getProcessMandatoryFieldsDefinition()
          .getDynamicICApprovalMandatoryFields();
      List<Parameter> dynamicSubICApprovalMandatoryFields = fillFieldsFormTask.getProcessInstanceFieldsForm()
          .getProcessMandatoryFieldsDefinition()
          .getDynamicSubICApprovalMandatoryFields();
      List<IcApprovalDto> icApprovalToRemove = new ArrayList<>();
      dealDetails.getIcApprovals().forEach(icApprovalDto -> {
        IcApproval icApprovalDom = fillFieldsFormTask.getProcessInstanceFieldsForm()
            .getProcessInstanceReachedStep().getProcessInstance().getDeal().getIcApprovals()
            .stream().filter(icApproval ->
                Objects.equals(icApproval.getIcApprovalInstrumentType().getId(), icApprovalDto.getIcApprovalInstrumentType()
                    .getId()))
            .findFirst().orElse(null);
        if (icApprovalDom != null && dynamicICApprovalMandatoryFields.contains(
            icApprovalDom.getIcApprovalInstrumentType())) {
          icApprovalDom.setFcyValue(icApprovalDto.getFcyValue());
          icApprovalDom.setLcyValue(icApprovalDto.getLcyValue());
          if (!icApprovalDom.getSubIcApprovals().isEmpty()) {
            icApprovalDom.getSubIcApprovals().forEach(subIcApproval -> {
              SubIcApprovalDto subIcAppvDto = icApprovalDto.getSubIcApprovals().stream().filter(
                  subIcApprovalDto -> subIcApprovalDto.getSubInstrumentType().getId()
                      .equals(subIcApproval.getSubInstrumentType().getId())).findFirst().get();
              if (dynamicSubICApprovalMandatoryFields.contains(
                  subIcApproval.getSubInstrumentType())) {
                subIcApproval.setFcyValue(subIcAppvDto.getFcyValue());
                subIcApproval.setLcyValue(subIcAppvDto.getLcyValue());
              }

            });
          }
          icApprovalToRemove.add(icApprovalDto);
          icApprovalRepository.save(icApprovalDom);
        }

      });
      dealDetails.getIcApprovals().removeAll(icApprovalToRemove);
    }
  }

  @Override
  public void updateDealFields(ProcessMandatoryFieldsDefinition processMandatoryFieldsDef,
      DealDetailsDto dealDetails, Deal deal) {

    List<Long> dynamicDealMainTermMandatoryFields = processMandatoryFieldsDef.getDynamicDealMainTermMandatoryFields()
        .stream().map(Parameter::getId).toList();

    List<Long> dynamicICApprovalMandatoryFields = processMandatoryFieldsDef
        .getDynamicICApprovalMandatoryFields().stream()
        .map(ICApprovalInstrumentType::getId).toList();

    Set<MandatoryFieldsEnum> mandatoryFields = processMandatoryFieldsDef.getMandatoryFields();

    updateFirstInvestment(dealDetails, deal, mandatoryFields);

    updateCoInvestment(dealDetails, deal, mandatoryFields);

    setDealSources(dealDetails, deal, mandatoryFields);

    setDocuments(dealDetails, deal, mandatoryFields);
    setSellers(dealDetails, deal, mandatoryFields);

    setIcApprovals(dealDetails, deal, dynamicICApprovalMandatoryFields);

    setMainTerms(dealDetails, deal, dynamicDealMainTermMandatoryFields);

    setDealOwners(dealDetails, deal, mandatoryFields);

    setCustomFields(processMandatoryFieldsDef, dealDetails, deal);

    updateIfPresent(dealDetails.getKpis(), deal::setKpis, mandatoryFields, MandatoryFieldsEnum.AboutDeal_kpis);
    updateIfPresent(dealDetails.getExchangeRate(), deal::setExchangeRate, mandatoryFields, MandatoryFieldsEnum.AboutDeal_exchangeRate);
    updateIfPresent(dealDetails.getCurrency(), c -> deal.setCurrency(currencyMapper.currencyDtoToCurrency(c)), mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_currency);
    updateIfPresent(dealDetails.getAllocationCriteria(), deal::setAllctCrit, mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_allocationCriteria);
    updateIfPresent(dealDetails.getPremoneyEval(), deal::setPremoneyEval, mandatoryFields, MandatoryFieldsEnum.AboutDeal_premoneyEval);
    updateIfPresent(dealDetails.getPostmoneyEval(), deal::setPostmoneyEval, mandatoryFields, MandatoryFieldsEnum.AboutDeal_postmoneyEval);
    updateIfPresent(dealDetails.getSpv(), s -> deal.setSpv(spvMapper.spvNameDtoToSPV(s)), mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_spv);
    updateIfPresent(dealDetails.getSingleCountryInvest(), deal::setSingleCountryInvest, mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_singleInvestment);
    updateIfPresent(dealDetails.getSoughtTransaction(), deal::setSoughtTransaction, mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_soughtTransaction);
    updateIfPresent(dealDetails.getDescriptionApprovedTransaction(), deal::setDescriptionApprovedTransaction, mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_descriptionApprovedTransaction);
    updateIfPresent(dealDetails.getUseOfFunds(), deal::setUseOfFunds, mandatoryFields, MandatoryFieldsEnum.AboutDeal_useOfFunds);
    updateIfPresent(dealDetails.getInvestmentThesis(), deal::setInvestmentThesis, mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_investmentThesis);
    updateIfPresent(dealDetails.getImpactThesis(), deal::setImpactThesis, mandatoryFields, MandatoryFieldsEnum.AboutDeal_impactThesis);
    updateIfPresent(dealDetails.getOperationType(), o -> deal.setOperationType(parameterMapper.parameterDtoToParameter(o)), mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_operationType);
    updateIfPresent(dealDetails.getSourcingContext(), deal::setSourcingContext, mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_sourcingContext);
    updateIfPresent(dealDetails.getIdentifiedRisk(), deal::setIdentifiedRisk, mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_identifiedRisk);
    updateIfPresent(dealDetails.getSales(), deal::setSales, mandatoryFields, MandatoryFieldsEnum.AboutDeal_sales);
    updateIfPresent(dealDetails.getAsOfDate(), d -> deal.setAsOfDate(new Date(d)), mandatoryFields, MandatoryFieldsEnum.AboutDeal_asOfDate);
    updateIfPresent(dealDetails.getCashInAmount(), deal::setCashInAmount, mandatoryFields, MandatoryFieldsEnum.AboutDeal_cashInAmount);
    updateIfPresent(dealDetails.getCashOutAmount(), deal::setCashOutAmount, mandatoryFields, MandatoryFieldsEnum.AboutDeal_cashOutAmount);
    updateIfPresent(dealDetails.getInvestmentType(),
        i -> deal.setInvestmentTypeParameter(parameterMapper.investmentTypeDtoToInvestmentTypeParameter(i)), mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_investmentType);
    updateIfPresent(dealDetails.getHotDeal(), h -> deal.setHotDeal(parameterMapper.orderedParameterDtoToOrderedParameter(h)),
        mandatoryFields, MandatoryFieldsEnum.AboutDeal_hotDeal);
    updateIfPresent(dealDetails.getQuality(), q -> deal.setQuality(parameterMapper.parameterDtoToParameter(q)), mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_quality);
    updateIfPresent(dealDetails.getSubStatus(), s -> deal.setSubStatus(parameterMapper.parameterDtoToParameter(s)), mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_subStatus);
    updateIfPresent(dealDetails.getEqLcy(), deal::setEqLcy, mandatoryFields, MandatoryFieldsEnum.AboutDeal_eqLcy);
    updateIfPresent(dealDetails.getEqFcy(), deal::setEqFcy, mandatoryFields, MandatoryFieldsEnum.AboutDeal_eqFcy);
    updateIfPresent(dealDetails.getQuasiEqLcy(), deal::setQuasiEqLcy, mandatoryFields, MandatoryFieldsEnum.AboutDeal_quasiEqLcy);
    updateIfPresent(dealDetails.getQuasiEqFcy(), deal::setQuasiEqFcy, mandatoryFields, MandatoryFieldsEnum.AboutDeal_quasiEqFcy);
    updateIfPresent(dealDetails.getComments(), deal::setComments, mandatoryFields, MandatoryFieldsEnum.AboutDeal_comments);
    updateIfPresent(dealDetails.getPriceEarning(), deal::setPriceEarning, mandatoryFields, MandatoryFieldsEnum.AboutDeal_priceEarning);
    updateIfPresent(dealDetails.getPriceToBook(), deal::setPriceToBook, mandatoryFields, MandatoryFieldsEnum.AboutDeal_priceToBook);
    updateIfPresent(dealDetails.getIcApproval(), deal::setIcApproval, mandatoryFields, MandatoryFieldsEnum.AboutDeal_icApproval);
    updateIfPresent(dealDetails.getIcApprovalDate(), d -> deal.setIcApprovalDate(new Date(d)), mandatoryFields,
        MandatoryFieldsEnum.AboutDeal_icApprovalDate);
    updateIfPresent(dealDetails.getInvestmentRange(), r -> deal.setInvestmentRange(parameterMapper.parameterDtoToParameter(r)),
        mandatoryFields, MandatoryFieldsEnum.AboutDeal_investmentRange);

    dealRepository.save(deal);

  }

  private void setDealOwners(DealDetailsDto dealDetails, Deal deal, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (dealDetails.getDealOwners() != null && !dealDetails.getDealOwners().isEmpty() && mandatoryFields.contains(
        MandatoryFieldsEnum.AboutDeal_dealOwners)) {
      deal.setDealOwners(dealDetails.getDealOwners().stream().map(aiUserMapper::aiUserDtoToAIUser).collect(toSet()));
    }
  }

  private <T> void updateIfPresent(T value, Consumer<T> setter, Set<MandatoryFieldsEnum> mandatoryFields, MandatoryFieldsEnum field) {
    if (value != null && mandatoryFields.contains(field)) {
      setter.accept(value);
    }
  }


  public void updateFirstInvestment(DealDetailsDto dealDetails, Deal deal, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (dealDetails.getFirstInvestmentEntity() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_investmentSizeLcy)) {
      deal.getFirstInvestment().setInvestmentSizeLcy(dealDetails.getFirstInvestmentEntity().getInvestmentSizeLcy());
    }
    if (dealDetails.getFirstInvestmentEntity() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_investmentEntity)) {
      deal.getFirstInvestment()
          .setInvestmentEntity(fundMapper.fundNameDtoToFund(dealDetails.getFirstInvestmentEntity().getInvestmentEntity()));
    }
    if (dealDetails.getFirstInvestmentEntity() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_investmentSize)) {
      deal.getFirstInvestment().setInvestmentSize(dealDetails.getFirstInvestmentEntity().getInvestmentSize());
    }

    if (dealDetails.getFirstInvestmentEntity() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_initialTicket)) {
      deal.getFirstInvestment().setInitialTicket(dealDetails.getFirstInvestmentEntity().getInitialTicket());
    }
    if (dealDetails.getFirstInvestmentEntity() != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_initialTicketLcy)) {
      deal.getFirstInvestment().setInitialTicketLcy(dealDetails.getFirstInvestmentEntity().getInitialTicketLcy());
    }
    if (dealDetails.getFirstInvestmentEntity() != null && mandatoryFields.contains(
        MandatoryFieldsEnum.AboutDeal_potentialFollowOnInvestment)) {
      deal.getFirstInvestment().setPotentialFollowOnInvestment(dealDetails.getFirstInvestmentEntity().getPotentialFollowOnInvestment());
    }
  }

  public void setDealSources(DealDetailsDto dealDetails, Deal deal, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (dealDetails.getDealSources() != null && !dealDetails.getDealSources().isEmpty()
        && mandatoryFields.contains(AboutDeal_dealSources)) {
      deal.setDealSources(
          dealDetails.getDealSources().stream().map(dealSourceMapper::dealSourceDtoToDealSource)
              .collect(Collectors.toSet()));
    }
  }

  public void setDocuments(DealDetailsDto dealDetails, Deal deal, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (deal.getDocuments() != null && mandatoryFields.contains(
        MandatoryFieldsEnum.AboutDeal_documents)) {
      List<Document> documents = new ArrayList<>();
      Document document;
      for (DocumentDto documentDto : dealDetails.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documents.add(document);
      }
      deal.getDocuments().addAll(documents);

    }
  }

  public void setSellers(DealDetailsDto dealDetails, Deal deal, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (dealDetails.getSellers() != null && !dealDetails.getSellers().isEmpty()
        && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_sellers)) {
      deal.setSellers(
          dealDetails.getSellers().stream()
              .map(africinvestEntityMapper::africinvestEntityDtoToAfricinvestEntity)
              .collect(Collectors.toSet()));
    }
  }

  public void setCustomFields(ProcessMandatoryFieldsDefinition processMandatoryFieldsDef, DealDetailsDto dealDetails, Deal deal) {
    if (dealDetails.getCustomKeyFigures() != null) {
      deal.setCustomKeyFigures(submittedFormService.updateDealFromSubmittedMandatoryFields(
              deal.getCustomKeyFigures(),
              dealDetails.getCustomKeyFigures(),
              processMandatoryFieldsDef.getCustomKeyFigureFields()
          )
      );
    }
    if (dealDetails.getCustomValuationAtEntry() != null) {
      deal.setCustomValuationAtEntry(submittedFormService.updateDealFromSubmittedMandatoryFields(
              deal.getCustomValuationAtEntry(),
              dealDetails.getCustomValuationAtEntry(),
              processMandatoryFieldsDef.getCustomValuationAtEntryFields()
          )
      );
    }
    if (dealDetails.getCustomDealInfo() != null) {
      deal.setCustomDealInfo(submittedFormService.updateDealFromSubmittedMandatoryFields(
              deal.getCustomDealInfo(),
              dealDetails.getCustomDealInfo(),
              processMandatoryFieldsDef.getCustomOtherDealInfoFields()
          )
      );
    }
    if (dealDetails.getCustomDealOverview() != null) {
      deal.setSubmittedForm(submittedFormService.updateDealFromSubmittedMandatoryFields(
              deal.getSubmittedForm(),
              dealDetails.getCustomDealOverview(),
              processMandatoryFieldsDef.getCustomDealOverviewFields()
          )
      );
    }
  }

  public void setMainTerms(DealDetailsDto dealDetails, Deal deal, List<Long> dynamicDealMainTermMandatoryFields) {
    if (dealDetails.getOverviewMainTerms() != null
        && dealDetails.getOverviewMainTerms().getMainTerms() != null
        && !dealDetails.getOverviewMainTerms().getMainTerms().isEmpty()) {
      List<MainTerm> mainTerms = new ArrayList<>();
      for (MainTermDto mainTerm1 : dealDetails.getOverviewMainTerms().getMainTerms()) {
        MainTerm mainTerm = dealCompanyParametersMapper.mainTermDtoToMainTerm(mainTerm1);
        if (dynamicDealMainTermMandatoryFields.contains(mainTerm.getMainTermParameter().getId())) {
          mainTerm.setDeal(deal);
          mainTerms.add(mainTerm);
        }
      }
      deal.getMainTerms()
          .addAll(CollectionUtils.toList(mainTermsRepository.saveAll(mainTerms)));

    }
  }

  public void setIcApprovals(DealDetailsDto dealDetails, Deal deal, List<Long> dynamicICApprovalMandatoryFields) {
    List<IcApproval> icApprovals = new ArrayList<>();
    if (dealDetails.getIcApprovals() != null) {
      for (IcApprovalDto icApproval : dealDetails.getIcApprovals()) {
        IcApproval icApproval1 = icApprovalMapper.icApprovalDtoToIcApproval(icApproval);
        if (dynamicICApprovalMandatoryFields.contains(
            icApproval1.getIcApprovalInstrumentType().getId())) {
          icApproval1.setDeal(deal);
          icApprovals.add(icApproval1);
        }
      }
      deal.getIcApprovals().addAll((List<IcApproval>) icApprovalRepository.saveAll(icApprovals));
    }
  }

  public void updateCoInvestment(DealDetailsDto dealDetails, Deal deal, Set<MandatoryFieldsEnum> mandatoryFields) {
    if (!dealDetails.getInvestmentType().getInvestmentType().equals(DealTypeEnum.COINV)) {
      return;
    }
    deal.getCoInvestments().forEach(coInvestment -> {
      InvestmentEntityDto investmentEntitydto = dealDetails.getCoInvestmentEntities().stream()
          .filter(
              investmentEntityDto -> investmentEntityDto.getInvestmentEntity().getId().equals(coInvestment.getInvestmentEntity().getId()))
          .findFirst().orElse(null);

      if (investmentEntitydto != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_investmentSizeLcy)) {
        coInvestment.setInvestmentSizeLcy(investmentEntitydto.getInvestmentSizeLcy());
      }
      if (investmentEntitydto != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_investmentSize)) {
        coInvestment.setInvestmentSize(investmentEntitydto.getInvestmentSize());
      }
      if (investmentEntitydto != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_initialTicket)) {
        coInvestment.setInitialTicket(investmentEntitydto.getInitialTicket());
      }
      if (investmentEntitydto != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_initialTicketLcy)) {
        coInvestment.setInitialTicketLcy(investmentEntitydto.getInitialTicketLcy());
      }
      if (investmentEntitydto != null && mandatoryFields.contains(MandatoryFieldsEnum.AboutDeal_potentialFollowOnInvestment)) {
        coInvestment.setPotentialFollowOnInvestment(investmentEntitydto.getPotentialFollowOnInvestment());
      }
    });
  }
}
