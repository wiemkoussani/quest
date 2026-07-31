package com.africinvest.erp.service.impl.positionFieldsConfig;

import com.africinvest.erp.converters.mappers.FundCashflowMapper;
import com.africinvest.erp.converters.mappers.position.PositionMapper;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.position.Position;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.dto.fund.FundCashflowDto;
import com.africinvest.erp.dto.position.PositionDto;
import com.africinvest.erp.dto.position.PositionModelDTO;
import com.africinvest.erp.exception.custom.ResourceNotFoundException;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.position.PositionRepository;
import com.africinvest.erp.service.position.IPositionCalculationService;
import com.africinvest.erp.service.position.IPositionService;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import java.util.Optional;
import java.util.Set;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PositionService implements IPositionService {

  private final FundCashflowRepository fundCashflowRepository;
  private final PositionRepository positionRepository;
  private final PositionMapper positionMapper;
  private final IPositionCalculationService positionCalculationService;
  private final FundCashflowMapper fundCashflowMapper;
  private final IQuestConfigService questConfigService;
  @PersistenceContext
  private EntityManager entityManager;
  @Value("${application.client}")
  private String client;

  @Override
  public boolean isPositionActive() {
    return questConfigService.isApplicableValue(CalculationKey.POSTION_ACTIVE, CalculationMode.YES);
  }

  @Override
  @Transactional
  public PositionDto getGlobalPosition(Long dealId) {
    PositionDto positionDto= new PositionDto();
    boolean instrumentsWithTheSameCurrency =true;
    Optional<FundCashflow> lastCashflowByDeal = fundCashflowRepository.findFundCashflowByDeal_IdOrderByDateDesc(dealId);
    if (lastCashflowByDeal.isPresent()) {
      Position position = getPositionByDealId(lastCashflowByDeal.get().getId());
       positionDto=positionMapper.positionToPositionDTO(position);
      Set<String> currencies = fundCashflowRepository.findDistinctCurrenciesByDealId(dealId);
      instrumentsWithTheSameCurrency=currencies.size()<=1;
    }
    positionDto.setInstrumentsWithTheSameCurrency(instrumentsWithTheSameCurrency);
    return positionDto;
  }

  @Override
  public PositionModelDTO getGlobalPositionDTO(Long dealId) {
    /// it s supposed to get it from the fundCashflow service not repository
    Optional<FundCashflow> lastCashflowByDeal = fundCashflowRepository.findFundCashflowByDeal_IdOrderByDateDesc(dealId);
    if (lastCashflowByDeal.isPresent()) {
      //active fields only
      Position position = getPositionByDealId(lastCashflowByDeal.get().getId());
      return positionMapper.positionToDynamicPositionDTO(position);
    }
    return new PositionModelDTO();
  }

  private Position getPositionByDealId(Long dealId){
    return positionRepository.findById(dealId).orElseThrow(() -> new ResourceNotFoundException("Position not found"));
  }

  @Override
  public PositionDto getCashflowInitialPosition(FundCashflowDto fundCashflowDto) {
    FundCashflowDto dbfundCashflow = positionCalculationService.getOldSavedCashflow(fundCashflowDto);
    if (positionCalculationService.isCashflowDateUpdated(fundCashflowDto, dbfundCashflow)) {
      return positionCalculationService.findRecalculatedPositionByLastFundCashflowBeforeDate(fundCashflowDto);
    } else {
      return positionCalculationService.findPositionByLastFundCashflowBeforeDate(fundCashflowDto);
    }
  }
  @Override
  public PositionDto getCashflowInstrumentPosition(FundCashflowDto fundCashflowDto) {
    if(fundCashflowDto!=null && fundCashflowDto.getInstrument()!=null)
    {
      return positionCalculationService.findRecalculatedPositionByLastFundCashflowBeforeDateAndInstrument(fundCashflowDto);
    }
    return getCashflowInitialPosition(fundCashflowDto);

  }

  @Override
  public PositionDto getCashflowPositionById(Long cashflowId) {
    FundCashflowDto fundCashflowDto = null;
    if (cashflowId != null && cashflowId != 0) {
      FundCashflow fundCashflow = fundCashflowRepository.findByCashflowId(cashflowId);
      fundCashflowDto = fundCashflowMapper.fundCashflowToFundCashflowDto(fundCashflow);
    }
    return this.getCashflowPosition(fundCashflowDto);
  }

  @Override
  @Transactional
  public PositionDto getCashflowPosition(FundCashflowDto fundCashflowDto) {
    //Get Cashflow Position
    if (fundCashflowDto != null && fundCashflowDto.getId() != null && fundCashflowDto.getId() != 0) {
      Position position = positionRepository.findById(fundCashflowDto.getId()).orElse(null);
      if (position != null) {
        return positionMapper.positionToPositionDTO(position);
      }
    }
    //Else get last position before cashflow
    return positionCalculationService.findPositionByLastFundCashflowBeforeDate(fundCashflowDto);
  }


  @Override
  @Transactional
  public void saveCashflowPosition(PositionDto positionDto, FundCashflow cashflow) {
    Position position = positionMapper.positionDtoToPosition(positionDto);
    position.setId(cashflow.getId());
    position.setFundCashflow(cashflow);
    if (positionRepository.existsById(position.getId())) {
      positionRepository.save(position);
    } else {
      entityManager.persist(position);
    }
  }

  @Override
  @Transactional
  public boolean positionExists(Long positionId) {
    return positionId != null && positionRepository.existsById(positionId);
  }

  @Override
  @Transactional
  public void deletePosition(Long positionId) {
    if (this.positionExists(positionId)) {
      positionRepository.deleteById(positionId);
    }
  }

}
