package com.africinvest.erp.service.impl.Fund;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.notice.DrawdownSubTypeRecord;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Forex;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import com.africinvest.erp.dto.fund.CapitalCallAndDistParametersDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.investor.InvestorDto;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import com.africinvest.erp.repository.fund.CapitalCallAndDistRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.SubFundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.loan.LoanPortionRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.notice.DrawdownSubTypeRecordRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.erp.repository.specification.CapitalCallSpecification;
import com.africinvest.erp.service.Fund.ICapitalCallAndDistService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Fund.ISubFundService;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.Parameter.IInvestorCashflowTypeService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@AllArgsConstructor
public class CapitalCallAndDistServiceImpl implements ICapitalCallAndDistService {


  public static final int PAGE_SIZE = 20;
  private final CapitalCallAndDistRepository capitalCallRepo;
  private final InvestorRepository investorRepo;
  private final InvestorCashflowTypeMapper investorCashflowTypeMapper;
  private final InvestorMapper investorMapper;
  private final DrawdownSubTypeRecordRepository drawdownSubTypeRecordRepository;
  private final IInvestorCashflowTypeService investorCashflowTypeService;
  private final FundRepository fundRepository;
  private final CapitalCallAndDistMapper capitalCallAndDistMapper;
  private final LoanPortionRepository loanPortionRepository;
  private final LoanRepository loanRepository;
  private final IParameterService parameterService;
  private final CurrencyMapper currencyMapper;
  private final CommonMapperService commonMapperService;
  private final ReceivableRepository receivableRepository;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final IForexService forexService;
  private final ForexMapper forexMapper;
  private final SubFundMapper subFundMapper;
  private final IFundService fundService;
  private final ISubFundService subFundService;
  private final SubFundRepository subFundRepository;

  private List<String> searchFields = new ArrayList<>(
      Arrays.asList("fund.name", "fund.shortName", "investor.shortName", "typeCashflow.code",
          "description"));

  private IAccessRightsDefaultService accessRightsDefaultService;

  private IAccessRightsSharingRuleService accessRightsSharingRuleService;

  private SessionBean sessionBean;

  @Override
  public CapitalCallAndDistParametersDto getCapitalCallAndDistParameters() {
    CapitalCallAndDistParametersDto parameter = new CapitalCallAndDistParametersDto();
    parameter.setCurrencies(parameterService.getCurrencies());
    parameter.setTypeCashflow(investorCashflowTypeService.getAllInvestorCashflowTypes());
    for (Investor investor : investorRepo.findAll()) {
      parameter.getInvestors().add(investorMapper.investorToInvestorNameDto(investor));
    }
    return parameter;
  }

  @Override
  public CapitalCallAndDistDto saveCapitalCallAndDist(CapitalCallAndDistDto capital) {
    CapitalCallAndDist capitalCall = capitalCallAndDistMapper.capitalCallAndDistDtoToCapitalCallAndDist(
        capital);
    if (capital.getFund() != null) {
      //audit related: so the fund can detect a capitalCall&Dist edit
      Fund fund = fundRepository.findById(capital.getFund().getId()).orElse(null);
      fund.setAuditField(!fund.isAuditField());
      capitalCall.setFund(fund);
    }
    if (capital.getId() != null) {
      capitalCall = capitalCallRepo.findById(capital.getId()).orElse(null);
      if (capitalCall != null) {
        if (capital.getDate() != null) {
          capitalCall.setDate(new Date(capital.getDate()));
        }
        if (capital.getDescription() != null) {
          capitalCall.setDescription(capital.getDescription());
        }
        if (capital.getInvestor() != null) {
          capitalCall.setInvestor(investorRepo.findById(capital.getInvestor().getId()).orElse(null));
        }
        if (capital.getTypeCashflow() != null) {
          capitalCall.setTypeCashflow(
              investorCashflowTypeMapper.investorCashflowTypeDtoToInvestorCashflowType(
                  capital.getTypeCashflow()));
        }
        if (capital.getCurrency() != null) {
          capitalCall.setCurrency(
              currencyMapper.currencyDtoToCurrency(capital.getCurrency()));
        }
          if (capital.getSubFund() != null) {
              capitalCall.setSubFund(subFundMapper.subFundDtoToSubFund(capital.getSubFund()));
          }

        capitalCall.setAmountSecondary(capital.getAmountSecondary());
        capitalCall.setAmount(capital.getAmount());
      }
    } else {
      capitalCall.setCreationDate(new Date());
    }
    if (capital.getSelectedLoanPortion() != null) {
      capitalCall.setLoanPortion(
          loanPortionRepository.findById(capital.getSelectedLoanPortion().getId()).orElse(null));
    }
    if (capital.getLoan() != null) {
      capitalCall.setLoan(loanRepository.findById(capital.getLoan().getId()).orElse(null));
    }
    capitalCall = capitalCallRepo.save(capitalCall);
    if(InvestorCashflowTypeEnum.CAPITAL_CALL.equals(capitalCall.getTypeCashflow().getType()) && capitalCall.getFund()!=null)
    {
      recalculateFundConstitutionDate(capitalCall.getFund());
    }
    return capitalCallAndDistMapper.capitalCallAndDistToCapitalCallAndDistDto(capitalCall);
  }

  @Override
  @Transactional
  public void recalculateFundConstitutionDate(Fund fund) {
    List<CapitalCallAndDist> capitalCallList=capitalCallRepo.findByFundIdAndTypeCashflow_TypeOrderByDateAsc(fund.getId(),InvestorCashflowTypeEnum.CAPITAL_CALL);
    Date fundConstitutionDate=fundService.getFundConstitutionDate(fund.getId(),capitalCallList);

     fundService.updateFundDates(fund);
      subFundService.addMissingSubFunds(fund.getSubFunds(),fundConstitutionDate,fund.getPreLiquidationOpeningDate(),fund.isAutoUpdateSubFunds());
      subFundService.removeSubFundsBeforeConstitutionDate(fund.getSubFunds(),fundConstitutionDate,fund.isAutoUpdateSubFunds());
      subFundService.removeSubFundsAfterPreLiquidationOpeningDate(fund.getSubFunds(),fund.getPreLiquidationOpeningDate(),fund.isAutoUpdateSubFunds());
       fund.getSubFunds().forEach(subFund-> subFund.setFund(fund));
      subFundRepository.saveAll(fund.getSubFunds());


  }

  @Override
  public CapitalCallAndDistDto getCapitalCallAndDistById(Long capitalId) {
    return capitalCallAndDistMapper.capitalCallAndDistToCapitalCallAndDistDto(
        capitalCallRepo.findById(capitalId).orElse(null));
  }

  private List<CapitalCallAndDist> findAllCapitalCallAndDist(PageRequest page) {
    return capitalCallRepo.findByOrderByDateDesc(page).getContent();
  }

  @Override
  public ResultListWrapper<CapitalCallAndDistDto> getCapitalCallAndDistPage(int pageNumber) {
    List<CapitalCallAndDist> capitalCallAndDist = findAllCapitalCallAndDist(
        PageRequest.of(pageNumber - 1, PAGE_SIZE));
    List<CapitalCallAndDistDto> capitalCallAndDistDto = new ArrayList<CapitalCallAndDistDto>();
    for (CapitalCallAndDist capital : capitalCallAndDist) {
      capitalCallAndDistDto.add(
          capitalCallAndDistMapper.capitalCallAndDistToCapitalCallAndDistDto(capital));
    }
    Long count = capitalCallRepo.count();
    return new ResultListWrapper<>(count, capitalCallAndDistDto);
  }

  @Override
  @Transactional(readOnly = true)
  public ResultListWrapper<CapitalCallAndDistDto> getCapitalCallPage(
      CapitalCallAndDistFilter filter,
      PageRequest page, SpecificationConfig specificationConfig, Integer revisionId) {

    specificationConfig.setSearchFields(searchFields);
    Specification<CapitalCallAndDist> specification = Specification
        .where(new EntitySpecification<>(getCapitalCallSpecification(filter), specificationConfig));

    specification = specification.and(accessRightsSpecificationService.getCapitalCallSpecification());

    Long fundId = filter.getFunds().isEmpty() ? null : filter.getFunds().get(0).getId();
    List<CapitalCallAndDist> capitalCallAndDist = getCapitalCallPageFromRepository(specification,
        page, fundId, revisionId);
    List<CapitalCallAndDistDto> capitalCallAndDistDto = new ArrayList<>();
    Set<OwnedEntityDealOrFundRelated> ownedEntity = new HashSet<>();
    ownedEntity.addAll(capitalCallAndDist);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        null, AccessRightsStaticSectionEnum.FUND_INVESTORS);
    for (CapitalCallAndDist capital : capitalCallAndDist) {
      CapitalCallAndDistDto dto = capitalCallAndDistMapper.capitalCallAndDistToCapitalCallAndDistDto(capital);
      dto.setPermissionLevel(privilegeMap.getOrDefault(capital.getId(), PrivilegeLevelsConstants.NO_ACCESS));
      capitalCallAndDistDto.add(dto);
    }
    Long count = countCapitalCall(specification, fundId, revisionId);
    return new ResultListWrapper<>(count, capitalCallAndDistDto);
  }

  private List<CapitalCallAndDist> getCapitalCallPageFromRepository(
      Specification<CapitalCallAndDist> specification,
      PageRequest page, Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return capitalCallRepo.findAll(specification, page).getContent();
    } else {
      return capitalCallRepo.getCapitalCallPageFromRepository(fundId, page,
          revisionId);
    }
  }

  private Long countCapitalCall(Specification<CapitalCallAndDist> specification,
      Long fundId,
      Integer revisionId) {
    if (revisionId == null) {
      return capitalCallRepo.count(specification);
    } else {
      return capitalCallRepo.countCapitalCallAtSpecificRevision(fundId,
          revisionId);
    }
  }

  private CapitalCallSpecification getCapitalCallSpecification(CapitalCallAndDistFilter filter) {
    List<Long> investors = new ArrayList<Long>();
    List<Long> funds = new ArrayList<Long>();
    List<Long> typesCashflow = new ArrayList<Long>();

    for (InvestorDto dto : filter.getInvestors()) {
      investors.add(dto.getId());
    }

    for (AfricinvestEntityDto dto : filter.getFunds()) {
      funds.add(dto.getId());
    }

    for (InvestorCashflowTypeDto typeCashflow : filter.getTypeCashflow()) {
      typesCashflow.add(typeCashflow.getId());
    }

    return new CapitalCallSpecification(filter, investors, funds, typesCashflow);
  }

  @Override
  @Transactional
  public void deleteCapitalCallAndDist(Long id) {
    DrawdownSubTypeRecord drawdownSubTypeRecord = drawdownSubTypeRecordRepository.findByCapitalCall(
        id);
    if (drawdownSubTypeRecord != null) {
      drawdownSubTypeRecord.setFundCashflow(null);
    }
    updateRelatedReceivableCapitalCallDist(id);
    Optional<CapitalCallAndDist> capitalCallOp=capitalCallRepo.findById(id);
    capitalCallRepo.deleteById(id);
    CapitalCallAndDist capitalCall=null;
    if(capitalCallOp.isPresent())
    {
      capitalCall= capitalCallOp.get();
    }

    if(capitalCall!=null && InvestorCashflowTypeEnum.CAPITAL_CALL.equals(capitalCall.getTypeCashflow().getType()) && capitalCall.getFund()!=null)
    {
      recalculateFundConstitutionDate(capitalCall.getFund());
    }
  }

  private void updateRelatedReceivableCapitalCallDist(Long id) {
    Receivable receivable = receivableRepository.findByCapital_Id(id);
    if (receivable != null) {
      receivable.setCapitalCallAndDist(null);
    }
  }

  @Override
  @Transactional
  public ResultListWrapper<CapitalCallAndDistDto> getFiltredCapitalCallAndDist(
      CapitalCallAndDistFilter capitalCallAndDistFilter, int pageNumber, int itemsPerPage) {
    List<CapitalCallAndDistDto> capitalCallAndDists = new ArrayList<CapitalCallAndDistDto>();
    List<Long> investors = new ArrayList<Long>();
    List<Long> funds = new ArrayList<Long>();
    List<Long> typesCashflow = new ArrayList<Long>();

    for (InvestorDto dto : capitalCallAndDistFilter.getInvestors()) {
      investors.add(dto.getId());
    }

    for (AfricinvestEntityDto dto : capitalCallAndDistFilter.getFunds()) {
      funds.add(dto.getId());
    }

    for (InvestorCashflowTypeDto typeCashflow : capitalCallAndDistFilter.getTypeCashflow()) {
      typesCashflow.add(typeCashflow.getId());
    }
    ResultListWrapper<CapitalCallAndDist> capitalCallAndDistsWrapper = capitalCallRepo.findCapitalCallAndDistCustom(
        capitalCallAndDistFilter, investors, funds, typesCashflow, "",
        PageRequest.of(pageNumber - 1, itemsPerPage), true);
    for (CapitalCallAndDist capitalCallAndDist : capitalCallAndDistsWrapper.getResults()) {
      if (capitalCallAndDist != null) {
        capitalCallAndDists.add(
            capitalCallAndDistMapper.capitalCallAndDistToCapitalCallAndDistDto(capitalCallAndDist));
      }
    }

    return new ResultListWrapper<CapitalCallAndDistDto>(capitalCallAndDistsWrapper.getCount(),
        capitalCallAndDists);
  }


  @Override
  public CapitalCallAndDistDto getCapitalCallAndDistRevisionById(Long capitalId,
      Integer revisionNumber) {
    CapitalCallAndDist capitalCallAndDist = null;
    if (revisionNumber == null) {
      capitalCallAndDist = capitalCallRepo.findById(capitalId).orElse(null);
    } else {
      capitalCallAndDist = capitalCallRepo.findRevision(capitalId, revisionNumber).get()
          .getEntity();
    }
    return capitalCallAndDistMapper.capitalCallAndDistToCapitalCallAndDistDto(capitalCallAndDist);
  }

  @Override
  public CapitalCallAndDistDto convertFundCcyAmountToAmount(CapitalCallAndDistDto callAndDistDto) {
    Currency fundCurrency = null;
    Currency loanCurrency = currencyMapper.currencyDtoToCurrency(callAndDistDto.getCurrency());
    double amount = callAndDistDto.getAmount();
    if (callAndDistDto.getFund() != null) {
      fundCurrency = getFundShareholdingFund(callAndDistDto.getFund().getId()).getCurrency();
    }
    double amountConverted = this.convertPortionsValues(amount, commonMapperService.convertTimestampToDate(callAndDistDto.getDate()),
        fundCurrency, loanCurrency, false);
    callAndDistDto.setAmountSecondary(amountConverted);
    return callAndDistDto;
  }

  @Override
  public CapitalCallAndDistDto convertAmountToFundCcyAmount(CapitalCallAndDistDto callAndDistDto) {
    Currency fundCurrency = null;
    Currency loanCurrency = currencyMapper.currencyDtoToCurrency(callAndDistDto.getCurrency());
    double amount = callAndDistDto.getAmountSecondary();
    if (callAndDistDto.getFund() != null) {
      fundCurrency = getFundShareholdingFund(callAndDistDto.getFund().getId()).getCurrency();
    }
    double amountConverted = this.convertPortionsValues(amount, commonMapperService.convertTimestampToDate(callAndDistDto.getDate()),
        fundCurrency, loanCurrency, true);
    callAndDistDto.setAmount(amountConverted);
    return callAndDistDto;
  }

  @Override
  public Fund getFundShareholdingFund(Long fundId) {
    return fundRepository.findById(fundId).orElse(null);
  }

  private double convertPortionsValues(double commitment, Date substriptionDate, Currency fundCurrency,
      Currency loanCurrency, boolean toFccy) {
    Forex closestForex = forexMapper.forexDtoToForex(forexService.getClosestForex(substriptionDate));
    double conversionRate = determineConversionRate(closestForex, fundCurrency, loanCurrency, toFccy);
    return convertPortionValues(commitment, conversionRate);
  }

  @Override
  public double determineConversionRate(Forex closestForex, Currency fundCurrency, Currency loanCurrency, boolean toFccy) {
    Double loanToFundRate = forexService.findMatchingRate(closestForex.getRates(), fundCurrency, loanCurrency);
    if (toFccy) {
      return (loanToFundRate != null) ? loanToFundRate : 1;
    } else {
      return (loanToFundRate != null) ? 1 / loanToFundRate : 1;
    }
  }


  @Override
  public double convertPortionValues(double commitment, double conversionRate) {
    return commitment * conversionRate;
  }
}
