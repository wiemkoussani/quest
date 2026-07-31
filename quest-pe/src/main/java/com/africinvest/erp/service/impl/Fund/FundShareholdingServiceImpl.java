package com.africinvest.erp.service.impl.Fund;

import static com.africinvest.erp.enumerations.AfricinvestEntityEnumType.VEHICLE;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.converters.mappers.InvestorVehicleMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingInvestorVehicleDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingParametersDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStats;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.FundShareholdingTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.fund.SubFundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Fund.IFundShareholdingService;
import com.africinvest.erp.service.Fund.ISubFundService;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.utils.formatters.NumericFormatter;

import java.util.*;
import java.util.stream.Collectors;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundShareholdingServiceImpl implements IFundShareholdingService {

  public static final int PERCENTAGE_SCALE = 100;
  public static final int PERCENTAGE_MULTIPLIER = 100;
  private final FundMapper fundMapper;

  private final FundShareholdingRepository fundShareholdingRepo;

  private final FundRepository fundRepo;

  private final InvestorRepository investorRepo;
  private final InvestorVehicleMapper investorVehicleMapper;

  private final IInvestorService investorService;

  private final FundShareholdingRepository shareholdersRepository;

  private final InvestorVehicleRepository investorVehicleRepository;

  private final EntityManager entityManager;

  private final IFundService fundService;

  private final FundUtilsService fundUtilsService;

  private final IParameterTypesService parameterTypesService;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;

  private final SessionBean sessionBean;

  private final IAfricinvestEntityService africinvestEntityService;
  private final ISubFundService subFundService;
  private final SubFundRepository subFundRepository;


  @Override
  @Transactional
  public FundShareholdingDto saveFundShareholdingAndUpdateTotalCommitment(FundShareholdingInvestorVehicleDto dto) {
    if (dto.getFund() != null) {
      detectFundShareholdingChangesByFund(dto.getFund().getId());

    }
    if (dto.getFundShareholdingType() == null) {
      dto.setFundShareholdingType(FundShareholdingTypeEnum.EQUITY);
    }
    FundShareholding fundShareholding = saveFundShareholding(dto);
    recalculateFundLastSubscriptionDate(fundShareholding.getFund());
    FundShareholdingDto fundShareholdingDto = fundMapper.fundShareholdingToFundShareholdingDto(
        fundShareholding);
    entityManager.flush();
    RecalculateTotalCommitment(fundShareholding.getFund().getId());
    return fundShareholdingDto;
  }
  @Transactional
  @Override
  public void recalculateFundLastSubscriptionDate(Fund fund) {
    fundService.updateFundDates(fund);
    subFundService.addMissingSubFunds(fund.getSubFunds(),fund.getConstitutionDate(),fund.getPreLiquidationOpeningDate(),fund.isAutoUpdateSubFunds());
    subFundService.removeSubFundsAfterPreLiquidationOpeningDate(fund.getSubFunds(),fund.getPreLiquidationOpeningDate(),fund.isAutoUpdateSubFunds());
    fund.getSubFunds().forEach(subFund-> subFund.setFund(fund));
    subFundRepository.saveAll(fund.getSubFunds());


  }



  private void detectFundShareholdingChangesByFund(Long fundId) {
    Fund fund = fundRepo.findById(fundId).orElse(null);
    if (fund != null) {
      fund.setAuditField(!fund.isAuditField());
      fundRepo.save(fund);
    }
  }

  @Transactional
  public FundShareholding saveFundShareholding(FundShareholdingInvestorVehicleDto dto) {
    FundShareholding fundShareholding;

    fundShareholding = fundMapper.fundShareholdingInvestorDtoToFundShareholding(dto);
    if (dto.getInvestorEntity().getSubType().equals(VEHICLE.toString())) {
      InvestorVehicle relatedInvestorVehicle = investorVehicleRepository.findById(dto.getInvestorEntity().getId()).orElse(null);
      fundShareholding.setInvestor(relatedInvestorVehicle);
      fundShareholding = fundShareholdingRepo.save(fundShareholding);
      investorService.updateVehicleParentInvestorStatus(relatedInvestorVehicle.getId(), relatedInvestorVehicle.getParentInvestor().getId());

    } else {
      Investor relatedInvestor = investorRepo.findById(dto.getInvestorEntity().getId()).orElse(null);
      fundShareholding.setInvestor(relatedInvestor);
      fundShareholding = fundShareholdingRepo.save(fundShareholding);
      investorService.updateInvestorStatus(fundShareholding.getInvestor().getId());


    }
    if (dto.getId() != null) {
      fundShareholding.setCreationDate(
          fundShareholdingRepo.findById(dto.getId()).orElse(null).getCreationDate());
    } else {
      fundShareholding.setCreationDate(new Date());
    }

    fundShareholding = fundShareholdingRepo.save(fundShareholding);
    investorService.updateInvestorStatus(fundShareholding.getInvestor().getId());
    return fundShareholding;
  }

  public double RecalculateTotalCommitment(Long id) {
    double totalCommitment = 0;
    Fund fund = fundRepo.findById(id).orElse(null);
    if (fund != null) {
      HashSet<FundShareholding> shareholders = new HashSet<>(fund.getShareholders());
      for (FundShareholding shareholding : shareholders) {
        totalCommitment += shareholding.getCommitment();
      }
      fund.setTotalCommitment(totalCommitment);
      fundRepo.save(fund);
    }
    return totalCommitment;
  }

  @Override
  public FundShareholdingDto getFundShareholdingById(Long fundId) {
    return fundMapper.fundShareholdingToFundShareholdingDto(
        fundShareholdingRepo.findById(fundId).orElse(null));
  }

  public List<FundShareholding> getAllFundShareholding(PageRequest page) {
    return fundShareholdingRepo.findByOrderByCreationDateDesc(page).getContent();
  }

  @Override
  @Transactional
  public ResultListWrapper<FundShareholdingInvestorVehicleDto> getFundShareholdingPage(int pageNumber,
      int itemPerPage) {
    List<FundShareholding> fundShareholdings = getAllFundShareholding(
        PageRequest.of(pageNumber - 1, itemPerPage));
    List<FundShareholdingInvestorVehicleDto> fundShareholdingDto = new ArrayList<>();
    for (FundShareholding fundShareholding : fundShareholdings) {
      fundShareholdingDto.add(fundMapper.fundShareholdingToFundShareholdingInvestorVehicleDto(fundShareholding));
    }
    Long count = fundShareholdingRepo.count();
    return new ResultListWrapper<>(count, fundShareholdingDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<FundShareholdingInvestorVehicleDto> getFundShareholdingByFundIdAndInvestorName(Long id, String investorName,
      Integer revisionId, Date calculationDate
  ) {
    HashMap<Investor, ShareholdingStats> shareholdingStats = new HashMap<>();
    List<FundShareholding> fundShareholdings = fundUtilsService.findFundShareholdingsAtSpecificRevision(id,
        revisionId);
    Long count = fundShareholdingRepo.countShareholdingsByFundIdAndInvestorNameAndClosingDateLessThanEqual(
        id, africinvestEntitySummaryRepository.findByNameLikeAndTypeInAndActiveTrue(investorName,
            Arrays.asList(AfricinvestEntityEnumType.INVESTOR)).stream().map(AfricinvestEntitySummary::getId).toList(), calculationDate);
    List<FundShareholdingInvestorVehicleDto> result = getFundShareholdingInvestorVehicleDtoResultList(id, revisionId, calculationDate,
        shareholdingStats, fundShareholdings);
    if (investorName != null) {
      result = result.stream().filter(res -> res.getInvestorEntity().getName().toUpperCase().contains(investorName.toUpperCase())).toList();
    }
    return new ResultListWrapper<>(count, result);


  }
    @Override
    @Transactional
    public List<FundShareholdingInvestorVehicleDto> getFundShareholdingByFundIdAndInvestorId(Long fundId, Long investorId) {
        List<FundShareholding> fundShareholdings = fundShareholdingRepo.findByFundIdAndInvestorIdOrderByClosingDateDesc(fundId,investorId);
        List<FundShareholdingInvestorVehicleDto> result=fundShareholdings.stream().
                map(fundMapper::fundShareholdingToFundShareholdingInvestorVehicleDto).toList();

        return result;


    }


  public List<FundShareholdingInvestorVehicleDto> getFundShareholdingInvestorVehicleDtoResultList(Long id, Integer revisionId,
      Date calculationDate, HashMap<Investor, ShareholdingStats> shareholdingStats, List<FundShareholding> fundShareholdings) {
    ShareholdingStats stats;
    Fund fund = fundService.findFundFromRepository(id, revisionId);
    for (CapitalCallAndDist capCallDist : fund.getCapitalCallsAndDistributions()) {
      if (capCallDist.getDate().getTime() <= calculationDate.getTime()) {
        stats = shareholdingStats.get(capCallDist.getInvestor());
        stats = getShareholdingStats(capCallDist, stats);
        shareholdingStats.put(capCallDist.getInvestor(), stats);
      }
    }

    List<FundShareholdingInvestorVehicleDto> fundShareholdingDtoList = new ArrayList<>();
    double totalCommitments = 0;
    for (FundShareholding shareholding : fundShareholdings) {
      totalCommitments += shareholding.getCommitment();
      if (shareholding.getClosingDate().compareTo(calculationDate) <= 0) {
        FundShareholdingInvestorVehicleDto shareholdingDto = fundMapper.fundShareholdingToFundShareholdingInvestorVehicleDto(
            shareholding);
        ShareholdingStats investorShareholdingStats = shareholdingStats.get(
            shareholding.getInvestor());
        if (investorShareholdingStats == null) {
          investorShareholdingStats = new ShareholdingStats();
          investorShareholdingStats.setTotalCommitment(shareholding.getCommitment());
          shareholdingStats.put(shareholding.getInvestor(), investorShareholdingStats);
        } else {
          double investorTotalCommitments = investorShareholdingStats.getTotalCommitment() + shareholding.getCommitment();
          investorShareholdingStats.setTotalCommitment(investorTotalCommitments);

        }

        shareholdingDto.setStats(investorShareholdingStats);
        fundShareholdingDtoList.add(shareholdingDto);

      }
    }
    // calculate commitment portions
    float dpi, rvpi, tvpi;
    double paidInCapital;
    if (Math.abs(totalCommitments) != 0) {
      for (FundShareholdingInvestorVehicleDto fundShareholdingDto : fundShareholdingDtoList) {
        ShareholdingStats fundShareholdingStats = fundShareholdingDto.getStats();
        fundShareholdingDto.setCommitmentPortion(NumericFormatter
            .formatRateFloat((fundShareholdingDto.getCommitment() / totalCommitments) * PERCENTAGE_MULTIPLIER));
        if (fundShareholdingStats != null) {
          fundShareholdingStats.setTotalCommitmentPortion(NumericFormatter
              .formatRateFloat((fundShareholdingStats.getTotalCommitment() / totalCommitments) * PERCENTAGE_MULTIPLIER));
          // calculate dpi, rvpi, tvpi
          if ((paidInCapital = Math.abs(fundShareholdingStats.getPaidIn())) != 0) {
            dpi = (float) Math.abs(fundShareholdingStats.getDistributed() / paidInCapital);
            rvpi = (float) Math.abs(fundShareholdingStats.getResidualValue() / paidInCapital);
            tvpi = dpi + rvpi;
            fundShareholdingStats.setDpi(dpi);
            fundShareholdingStats.setRvpi(rvpi);
            fundShareholdingStats.setTvpi(tvpi);
          }
        }
        fundShareholdingDto.setStats(fundShareholdingStats);
      }
    }
    return fundShareholdingDtoList.stream()
        .sorted(Comparator.comparingLong(dto -> dto.getInvestorEntity().getId()))
        .toList();

  }

  @Override
  public ShareholdingStats getShareholdingStats(CapitalCallAndDist capCallDist, ShareholdingStats stats) {
    if (capCallDist.isCapitalCall()) {
      if (stats == null) {
        stats = new ShareholdingStats();
        stats.setPaidIn(capCallDist.getSignedAmount());
      } else {
        stats.setPaidIn(stats.getPaidIn() + capCallDist.getSignedAmount());
      }
    } else if (capCallDist.isDistribution()) {
      if (stats == null) {
        stats = new ShareholdingStats();
        stats.setDistributed(capCallDist.getSignedAmount());
      } else {
        stats.setDistributed(stats.getDistributed() + capCallDist.getSignedAmount());
      }
    } else if (
        capCallDist.isResidualValue() && (stats == null || stats.getResidualValueDate() == null)
            || (stats.getResidualValueDate().getTime() < capCallDist.getDate().getTime())) {
      if (stats == null) {
        stats = new ShareholdingStats();
        stats.setResidualValue(capCallDist.getSignedAmount());
        stats.setResidualValueDate(capCallDist.getDate());
      } else {
        stats.setResidualValue(capCallDist.getSignedAmount());
        stats.setResidualValueDate(capCallDist.getDate());
      }
    }
    return stats;
  }


  @Override
  @Transactional
  public FundShareholdingParametersDto getFundShareholdingParameters() {
    FundShareholdingParametersDto param = new FundShareholdingParametersDto();
    param.setClosingType(parameterTypesService.getCollectionByType(ParameterTypeEnum.CLOSING_TYPE));
    param.setInvestors(getInvestors());
    return param;
  }

  List<AfricinvestEntityDto> getInvestors() {
    List<AfricinvestEntityDto> entities = africinvestEntityService.getEntitySummariesByTypes("%",
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
    return entities;
  }

  @Override
  @Transactional
  public void deleteFundShareholding(Long id) {
    FundShareholding share = fundShareholdingRepo.findById(id).orElse(null);
    Long fundId = share.getFund().getId();
    fundShareholdingRepo.deleteById(id);
    entityManager.flush();
    AfricinvestEntitySummary shareholdingInvestorSummary = africinvestEntitySummaryRepository.findById(share.getInvestor().getId()).get();
    if (shareholdingInvestorSummary.getSubType().equals(VEHICLE.toString())) {
      InvestorVehicle vehicle = investorVehicleRepository.findById(shareholdingInvestorSummary.getId()).get();
      investorService.updateVehicleParentInvestorStatus(vehicle.getId(), vehicle.getParentInvestor().getId());
    } else {
      investorService.updateInvestorStatus(shareholdingInvestorSummary.getId());

    }
    RecalculateTotalCommitment(fundId);
    recalculateFundLastSubscriptionDate(share.getFund());
  }


  @Override
  @Transactional
  public ResultListWrapper<FundShareholdingDto> getFundShareholdingsByInvestorIdPage(Long investorId,
      int page,
      int itemPerPage, Date calculationDate) {
    HashMap<Fund, ShareholdingStats> shareholdingStats = new HashMap<>();
    List<InvestorVehicle> investorVehicles = investorVehicleRepository.findVehiclesByInvestor(investorId);
    List<Long> ids = investorVehicles.stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
    ids.add(investorId);
    List<FundShareholding> shareholders = shareholdersRepository
        .findShareholdersByInvestorIdInPage(ids, PageRequest.of(page - 1, itemPerPage)).getContent();
    List<FundShareholdingDto> fundShareholdingDtoList = getFundShareholdingDtos(investorId, calculationDate, shareholders,
        shareholdingStats, investorVehicles);
    Long count = shareholdersRepository.countShareholdersByInvestor(investorId);
    return new ResultListWrapper<>(count, fundShareholdingDtoList);
  }



  @Override
  @Transactional
  public ResultListWrapper<FundShareholdingDto> getFundShareholdingsByInvestorId(Long investorId,
      Date calculationDate) {
    HashMap<Fund, ShareholdingStats> shareholdingStats = new HashMap<>();
    List<InvestorVehicle> investorVehicles = investorVehicleRepository.findVehiclesByInvestor(investorId);
    List<Long> ids = investorVehicles.stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
    ids.add(investorId);
    // List<FundShareholding> shareholders = shareholdersRepository
    //        .findAll(getFundShareholdingSpecification(ids), PageRequest.of(page - 1, itemPerPage)).getContent();
    List<FundShareholding> shareholders = shareholdersRepository
        .findShareholdersByInvestorIdIn(ids);
    List<FundShareholdingDto> fundShareholdingDtoList = getFundShareholdingDtos(investorId, calculationDate, shareholders,
        shareholdingStats, investorVehicles);
    List<FundShareholdingDto> sortedList = fundShareholdingDtoList.stream()
        .sorted(Comparator.comparingLong(dto -> dto.getFund().getId()))
        .toList();
    Long count = shareholdersRepository.countShareholdersByInvestor(investorId);
    return new ResultListWrapper<>(count, sortedList);
  }

  private List<FundShareholdingDto> getFundShareholdingDtos(Long investorId, Date calculationDate, List<FundShareholding> shareholders,
      HashMap<Fund, ShareholdingStats> shareholdingStats, List<InvestorVehicle> investorVehicles) {
    ShareholdingStats stats;
    for (FundShareholding shareholder : shareholders) {
      if (shareholdingStats.get(shareholder.getFund())
          == null) { //avoid captal calls  state values duplicated values du to having more than one shareholder zith the same fund
        for (CapitalCallAndDist capCallDist : shareholder.getFund().getCapitalCallsAndDistributions()) {
          if (capCallDist.getDate().getTime() <= calculationDate.getTime() && capCallDist.getInvestor().getId().equals(investorId)) {
            stats = shareholdingStats.get(capCallDist.getFund());
            stats = getShareholdingStats(capCallDist, stats);
            shareholdingStats.put(capCallDist.getFund(), stats);
          }
        }
      }

    }
    List<FundShareholdingDto> fundShareholdingDtoList = new ArrayList<>();

    double totalCommitments = 0;
    for (FundShareholding shareholding : shareholders) {
      totalCommitments += shareholding.getCommitment();
      if (shareholding.getClosingDate().getTime() <= calculationDate.getTime()) {
        FundShareholdingDto shareholdingDto = fundMapper.fundShareholdingToFundShareholdingDto(
            shareholding);
        if (!Objects.equals(shareholding.getInvestor().getId(), investorId)) {
          InvestorVehicle vehicle = investorVehicles.stream().filter(investorVehicle ->
              Objects.equals(investorVehicle.getId(), shareholding.getInvestor().getId())).findFirst().get();
          shareholdingDto.setInvestorVehicle(investorVehicleMapper.investorVehicleToInvestorVehicleDto(vehicle));
        }
        ShareholdingStats investorShareholdingStats = shareholdingStats.get(
            shareholding.getFund());
        if (investorShareholdingStats == null) {
          investorShareholdingStats = new ShareholdingStats();
          investorShareholdingStats.setTotalCommitment(shareholding.getCommitment());
          shareholdingStats.put(shareholding.getFund(), investorShareholdingStats);
        } else {
          double investorTotalCommitments = investorShareholdingStats.getTotalCommitment() + shareholding.getCommitment();
          investorShareholdingStats.setTotalCommitment(investorTotalCommitments);

        }

        shareholdingDto.setStats(investorShareholdingStats);
        fundShareholdingDtoList.add(shareholdingDto);

      }
    }
    // calculate commitment portions
    float dpi, rvpi, tvpi;
    double paidInCapital;
    if (Math.abs(totalCommitments) != 0) {
      for (FundShareholdingDto fundShareholdingDto : fundShareholdingDtoList) {
        ShareholdingStats fundShareholdingStats = fundShareholdingDto.getStats();
        fundShareholdingDto.setCommitmentPortion(NumericFormatter
            .formatRateFloat((fundShareholdingDto.getCommitment() / totalCommitments) * PERCENTAGE_SCALE));
        if (fundShareholdingStats != null) {
          fundShareholdingStats.setTotalCommitmentPortion(NumericFormatter
              .formatRateFloat((fundShareholdingStats.getTotalCommitment() / totalCommitments) * PERCENTAGE_SCALE));

          fundShareholdingStats.setTotalCommitmentPortionWithinFund(NumericFormatter
              .formatRateFloat((fundShareholdingStats.getTotalCommitment() /
                  this.getFundShareholdingTotalCommitmentValue(fundShareholdingDto.getFund().getId(), null)) * PERCENTAGE_SCALE));
          // calculate dpi, rvpi, tvpi
          if ((paidInCapital = Math.abs(fundShareholdingStats.getPaidIn())) != 0) {
            dpi = (float) Math.abs(fundShareholdingStats.getDistributed() / paidInCapital);
            rvpi = (float) Math.abs(fundShareholdingStats.getResidualValue() / paidInCapital);
            tvpi = dpi + rvpi;
            fundShareholdingStats.setDpi(dpi);
            fundShareholdingStats.setRvpi(rvpi);
            fundShareholdingStats.setTvpi(tvpi);
          }
        }
        fundShareholdingDto.setStats(fundShareholdingStats);
      }
    }
    return fundShareholdingDtoList;
  }

  @Override
  public FundShareholdingDto getFundShareholdingById(Long entityId, Integer revisionId) {
    FundShareholding fundShareholding = null;
    if (revisionId == null) {
      fundShareholding = fundShareholdingRepo.findById(entityId).orElse(null);
    } else {
      fundShareholding = fundShareholdingRepo.findRevision(entityId,
          revisionId).get().getEntity();
    }
    return fundMapper.fundShareholdingToFundShareholdingDto(fundShareholding);
  }

  public double getFundShareholdingTotalCommitmentValue(Long id,
      Integer revisionId) {
    double result = 0;
    List<FundShareholding> fundShareholdings = fundUtilsService.findFundShareholdingsAtSpecificRevision(id,
        revisionId);
    for (FundShareholding shareholding : fundShareholdings) {
      result += shareholding.getCommitment();
    }
    return result;
  }

}
