package com.africinvest.erp.service.impl.positionFieldsConfig;

import com.africinvest.erp.converters.mappers.position.CashflowPositionFieldsLinkMapper;
import com.africinvest.erp.converters.mappers.position.PositionFieldsMapper;
import com.africinvest.erp.converters.mappers.position.PositionFieldsTransactionConfigMapper;
import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.domain.positionFieldsConfig.PositionFieldsTransactionConfig;
import com.africinvest.erp.domain.positionFieldsConfig.PositionLinkTypeEnum;
import com.africinvest.erp.dto.position.PositionFieldsDto;
import com.africinvest.erp.dto.positionFieldsConfig.CashflowPositionFieldsLinkDto;
import com.africinvest.erp.dto.positionFieldsConfig.PositionConfigurationDto;
import com.africinvest.erp.dto.positionFieldsConfig.PositionFieldsTransactionConfigDto;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import com.africinvest.erp.repository.position.PositionFieldsRepository;
import com.africinvest.erp.repository.positionFieldsConfig.PositionFieldsTransactionConfigRepository;
import com.africinvest.erp.service.Deliverables.IAiInsightsService;
import com.africinvest.erp.service.impl.position.PositionCalculationService;
import com.africinvest.erp.service.positionFieldsConfig.IPositionFieldsTransactionConfigService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Slf4j
@Service
@RequiredArgsConstructor
public class PositionFieldsTransactionConfigService implements IPositionFieldsTransactionConfigService {

  private final PositionFieldsTransactionConfigRepository positionFieldsTransactionConfigRepository;
  private final PositionFieldsTransactionConfigMapper positionFieldsTransactionConfigMapper;
  private final CashflowPositionFieldsLinkMapper cashflowPositionFieldsLinkMapper;
  private final PositionCalculationService positionCalculationService;
  private final PositionFieldsRepository positionFieldsRepository;
  private final PositionFieldsMapper positionFieldsMapper;
  private final IAiInsightsService aiInsightsService;

  @Override
  @Transactional
  public PositionConfigurationDto getPositionFieldsTransactionConfigParametersByInstrumentType(
      InstrumentTypeEnum instrumentType) {
    PositionConfigurationDto positionConfigurationDto = new PositionConfigurationDto();
    positionConfigurationDto.setPositionFields(this.getAllPositionFields());
    positionConfigurationDto.setPositionFieldsTransactionConfigDtos(
        this.getPositionFieldsTransactionConfigByInstrumentType(instrumentType));
    return positionConfigurationDto;
  }

  @Override
  @Transactional
  public List<PositionFieldsTransactionConfigDto> savePositionFieldsTransactionConfigs(
      List<PositionFieldsTransactionConfigDto> positionFieldsTransactionConfigDtoList) {
    // Remove cashflowPositionFieldsLink from list where linkTypeEnum is null
   positionFieldsTransactionConfigDtoList.forEach(positionFieldsTransactionConfigDto -> {
      positionFieldsTransactionConfigDto.getCashflowPositionFieldsLinks()
          .removeIf(cashflowPositionFieldsLink -> (cashflowPositionFieldsLink.getPositionField() == null
              || cashflowPositionFieldsLink.getPositionLinkTypeEnum() == null
              || cashflowPositionFieldsLink.getPositionLinkTypeEnum().equals(PositionLinkTypeEnum.NONE)));
    });
    // Delete persisted positionFieldsTransactionConfig if cashflowPositionFieldsLinks list is empty
    positionFieldsTransactionConfigDtoList.forEach(
        positionFieldsTransactionConfigDto -> {
          if (positionFieldsTransactionConfigDto.getId() != null && positionFieldsTransactionConfigDto.getCashflowPositionFieldsLinks()
              .isEmpty()) {
            positionFieldsTransactionConfigRepository.deleteById(positionFieldsTransactionConfigDto.getId());
          }
        });
    // Remove positionFieldsTransactionConfig if cashflowPositionFieldsLinks list is empty
    positionFieldsTransactionConfigDtoList.removeIf(
        positionFieldsTransactionConfigDto -> positionFieldsTransactionConfigDto.getCashflowPositionFieldsLinks().isEmpty());
    List<PositionFieldsTransactionConfig> positionFieldsTransactionConfigList = positionFieldsTransactionConfigMapper.positionFieldsTransactionConfigDtoListToPositionFieldsTransactionConfigList(
        positionFieldsTransactionConfigDtoList);
    List<PositionFieldsTransactionConfig> savedPositionFieldsTransactionConfigList = positionFieldsTransactionConfigRepository.saveAll(
        positionFieldsTransactionConfigList);
    //Recalculate affected Positions by transactionNature
    if (!savedPositionFieldsTransactionConfigList.isEmpty()) {
      positionCalculationService.reCalculatePositionsAfterConfigurationMatrixChange(
          savedPositionFieldsTransactionConfigList.get(0).getTransactionNature().getId());
    }
    List<PositionFieldsTransactionConfigDto> finalPositionFieldsTransactionConfigDtoList = positionFieldsTransactionConfigMapper.positionFieldsTransactionConfigListToPositionFieldsTransactionConfigDtoList(
        savedPositionFieldsTransactionConfigList);
      try {
          aiInsightsService.updateLastEntityUpdateByEntityType(AiInsightEntityTypeEnum.CASHFLOW);
      } catch (Exception e) {
          log.error("Failed to update AiInsight last entity update timestamp", e);
      }
    return finalPositionFieldsTransactionConfigDtoList;
  }

  @Transactional
  public List<PositionFieldsTransactionConfigDto> getPositionFieldsTransactionConfigByInstrumentType(InstrumentTypeEnum instrumentType) {
    List<PositionFieldsTransactionConfig> positionFieldsTransactionConfigs = positionFieldsTransactionConfigRepository.findByTransactionNatureInstrumentType(
        instrumentType);
      List<PositionFieldsTransactionConfigDto> positionFieldsTransactionConfigsDto= positionFieldsTransactionConfigMapper.
              positionFieldsTransactionConfigListToPositionFieldsTransactionConfigDtoList(
              positionFieldsTransactionConfigs);
      positionFieldsTransactionConfigsDto.forEach(positionFieldsTransactionConfig -> {

         List<CashflowPositionFieldsLinkDto> filtredCashflowPositionFieldsLinks=  positionFieldsTransactionConfig.getCashflowPositionFieldsLinks().
                  stream().filter(cashflowPositionFieldsLink ->
                  cashflowPositionFieldsLink.getPositionField() != null && cashflowPositionFieldsLink.getPositionField().isActive() &&
                  cashflowPositionFieldsLink.getCashflowField() != null && cashflowPositionFieldsLink.getCashflowField().isActive()).toList();

         positionFieldsTransactionConfig.setCashflowPositionFieldsLinks(filtredCashflowPositionFieldsLinks);

      });
    return positionFieldsTransactionConfigsDto ;
  }

  @Override
  public List<CashflowPositionFieldsLinkDto> getCashflowPositionFieldsLinkByTransactionNature(Long transactionNatureId) {
    List<PositionFieldsTransactionConfig> positionFieldsTransactionConfigs = positionFieldsTransactionConfigRepository
        .findByTransactionNature_Id(transactionNatureId);
      return getCashflowPositionFieldsLinks(positionFieldsTransactionConfigs) ;

  }
    @Override
    public List<CashflowPositionFieldsLinkDto> getCashflowPositionFieldsLinkByTransactionNatureFromMap(Long transactionNatureId, Map<Long,
            List<PositionFieldsTransactionConfig>> positionFieldsTransactionConfigsByTransactionNature) {
        List<PositionFieldsTransactionConfig> positionFieldsTransactionConfigs = new ArrayList<>();
        if(positionFieldsTransactionConfigsByTransactionNature.containsKey(transactionNatureId)) {
           positionFieldsTransactionConfigs= positionFieldsTransactionConfigsByTransactionNature.get(transactionNatureId);
        }
        return getCashflowPositionFieldsLinks(positionFieldsTransactionConfigs) ;

    }

    public List<CashflowPositionFieldsLinkDto> getCashflowPositionFieldsLinks(List<PositionFieldsTransactionConfig> positionFieldsTransactionConfigs)
    {
        if (positionFieldsTransactionConfigs==null ) {
            return new ArrayList<>();
        }
        else
            {
                positionFieldsTransactionConfigs.forEach(positionFieldsTransactionConfig -> {
                    positionFieldsTransactionConfig.getCashflowPositionFieldsLinks()
                            .removeIf(link ->
                                    !link.getCashflowField().isActive()
                                            || !link.getPositionField().isActive());
                });
            }
        if (positionFieldsTransactionConfigs.size() > 1) {

            positionFieldsTransactionConfigs.removeIf(
                    positionFieldsTransactionConfig -> positionFieldsTransactionConfig.getCashflowPositionFieldsLinks().isEmpty());
        }
        if ( positionFieldsTransactionConfigs.isEmpty()) {
            return new ArrayList<>();
        }
        List<CashflowPositionFieldsLinkDto> cashflowPositionFieldsLinkDtos = cashflowPositionFieldsLinkMapper
                .cashflowPositionFieldsLinkListToCashflowPositionFieldsLinkDtosList
                        (positionFieldsTransactionConfigs.get(0).getCashflowPositionFieldsLinks());
        return cashflowPositionFieldsLinkDtos.stream()
                .filter(cashflowPositionFieldsLinkDto ->
                        cashflowPositionFieldsLinkDto.getPositionField() != null && cashflowPositionFieldsLinkDto.getPositionField().isActive() &&
                                cashflowPositionFieldsLinkDto.getCashflowField() != null && cashflowPositionFieldsLinkDto.getCashflowField().isActive()).toList();
    }
  @Override
  public List<PositionFieldsDto> getAllPositionFields() {
    List<PositionFields> positionFields = positionFieldsRepository.findByActiveTrueOrderBySortRankAsc();

    return positionFieldsMapper.positionFieldsListToPositionFieldsDtoList(positionFields);
  }

    @Override
    public List<PositionFieldsDto> getActivePositionFields() {
        List<PositionFieldsDto> list = new ArrayList<>();
        for (PositionFields element : positionFieldsRepository.findByActiveTrueOrderBySortRankAsc()) {
            list.add(positionFieldsMapper.positionFieldsToPositionFieldsDto(element));

        }
        return list;
    }


}
