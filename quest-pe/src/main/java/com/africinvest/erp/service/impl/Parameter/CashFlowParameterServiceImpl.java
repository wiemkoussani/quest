package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.CashflowConfigurationParametersMapper;
import com.africinvest.erp.converters.mappers.InvestementCashflowTypeMapper;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.domain.parameter.CashflowParametersConfiguration;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.dto.cashflow.CashflowConfigurationDto;
import com.africinvest.erp.dto.cashflow.CashflowFieldsDto;
import com.africinvest.erp.dto.cashflow.CashflowParametersConfigurationDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.erp.repository.parameter.CashflowParametersConfigurationRepository;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.erp.service.Deliverables.IAiInsightsService;
import com.africinvest.erp.service.Parameter.ICashFlowParameterService;
import com.africinvest.utils.CollectionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
@Slf4j
@Service
@RequiredArgsConstructor
public class CashFlowParameterServiceImpl implements ICashFlowParameterService {

  private final CashflowConfigurationParametersMapper cashflowConfigurationParametersMapper;

  private final CashflowParametersConfigurationRepository cashflowParametersConfigurationRepository;

  private final CashflowFieldsRepository cashflowFieldsRepository;

  private final InvestementCashflowTypeRepository investementCashflowTypeRepo;

  private final InvestementCashflowTypeMapper investementCashflowTypeMapper;
  private final IAiInsightsService aiInsightsService;

  @Override
  public CashflowConfigurationDto getCashflowParametersConfigurationByInstrumentType(Integer revisionId, String instrumentType) {
    CashflowConfigurationDto dto = new CashflowConfigurationDto();
    List<CashflowFieldsDto> dtos = new ArrayList<>();
    for (CashflowFields cashflowFields : findCashflowFieldsFromRepository(revisionId)) {
        if(cashflowFields.isActive() && !cashflowFields.isPrincipalField()) {
            dtos.add(
                    cashflowConfigurationParametersMapper.cashflowFieldsToCashflowFieldsDto(cashflowFields));
        }

    }
    dto.setCashflowFieldsConfiguration(dtos);
    dto.setInvestementCashflowTypeDtos(getInvestementCashflowTypeByInstrument(instrumentType));
    return dto;
  }

  @Override
  public CashflowConfigurationDto getCashflowFieldsByInstrumentType(Integer revisionId, String instrumentType) {
    CashflowConfigurationDto dto = new CashflowConfigurationDto();
    List<CashflowFieldsDto> dtos = new ArrayList<>();
    for (CashflowFields cashflowFields : findCashflowFieldsFromRepository(revisionId)) {
      dtos.add(
          cashflowConfigurationParametersMapper.cashflowFieldsToCashflowFieldsDtoWithoutParameters(cashflowFields));
    }
    dto.setCashflowFieldsConfiguration(dtos);
    dto.setInvestementCashflowTypeDtos(getInvestementCashflowTypeByInstrument(instrumentType));
    return dto;
  }

  List<CashflowFields> findCashflowFieldsFromRepository(Integer revisionId) {
    if (revisionId == null) {
      return cashflowFieldsRepository.findByActiveTrueAndIsPrincipalFieldFalseOrderBySortRankAsc();
    } else {
      return cashflowFieldsRepository.findAllAtSpecificRevision(revisionId);
    }
  }

  @Override
  public CashflowConfigurationDto saveCashflowParametersConfiguration(
      List<CashflowFieldsDto> configurationDto) {
    List<CashflowFields> cashflowFields = new ArrayList<>();
    for (CashflowFieldsDto cashflowFieldsDto : configurationDto) {
      CashflowFields savedCashflowFields = cashflowFieldsRepository
          .save(cashflowConfigurationParametersMapper.cashflowFieldsDtoToCashflowFields(
              cashflowFieldsDto));
      List<CashflowParametersConfiguration> children = new ArrayList<>();
      for (CashflowParametersConfigurationDto cashflowParametersConfigurationDto : cashflowFieldsDto
          .getTransactionNatureParameters()) {
        CashflowParametersConfiguration child = cashflowConfigurationParametersMapper.cashflowParametersConfigurationDtoToCashflowParametersConfiguration(
            cashflowParametersConfigurationDto);
        child.setAssociatedField(savedCashflowFields);
        children.add(child);
      }
      savedCashflowFields.setLastModification(new Date());
      savedCashflowFields.setTransactionNatureParameters(
          CollectionUtils.toList(cashflowParametersConfigurationRepository.saveAll(children)));
      cashflowFields.add(savedCashflowFields);
    }
    cashflowFieldsRepository.saveAll(cashflowFields);
    try {
      aiInsightsService.updateLastEntityUpdateByEntityType(AiInsightEntityTypeEnum.CASHFLOW);
    } catch (Exception e) {
      log.error("Failed to update AiInsight last entity update timestamp", e);
    }
    return null;
  }

  public List<InvestementCashflowTypeDto> getInvestementCashflowTypeByInstrument(String instrumentType) {
    List<InvestementCashflowTypeDto> investementCashflowTypeDto = new ArrayList<>();
    List<InvestementCashflowType> investementCashflowType = new ArrayList<>();
    if (instrumentType.equals("ALL")) {
      investementCashflowType = investementCashflowTypeRepo
          .findByActiveTrueOrderBySortRankAsc();
    } else {
      investementCashflowType = investementCashflowTypeRepo
          .findByInstrumentTypeAndActiveTrueOrderBySortRankAsc(InstrumentTypeEnum.valueOf(instrumentType.toUpperCase()));
    }
    for (InvestementCashflowType investement : investementCashflowType) {
      investementCashflowTypeDto.add(
          investementCashflowTypeMapper.investementCashflowTypeToInvestementCashflowTypeDto(
              investement));
    }
    return investementCashflowTypeDto;
  }

  @Override
  public List<InvestementCashflowTypeDto> getInvestementCashflowType() {
    List<InvestementCashflowTypeDto> investementCashflowTypeDto = new ArrayList<>();
    List<InvestementCashflowType> investementCashflowType = investementCashflowTypeRepo
        .findByActiveTrueOrderBySortRankAsc();
    for (InvestementCashflowType investement : investementCashflowType) {
      investementCashflowTypeDto.add(
          investementCashflowTypeMapper.investementCashflowTypeToInvestementCashflowTypeDto(
              investement));
    }
    return investementCashflowTypeDto;
  }

}
