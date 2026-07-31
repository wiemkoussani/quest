package com.africinvest.erp.service.positionFieldsConfig;

import com.africinvest.erp.domain.positionFieldsConfig.PositionFieldsTransactionConfig;
import com.africinvest.erp.dto.position.PositionFieldsDto;
import com.africinvest.erp.dto.positionFieldsConfig.CashflowPositionFieldsLinkDto;
import com.africinvest.erp.dto.positionFieldsConfig.PositionConfigurationDto;
import com.africinvest.erp.dto.positionFieldsConfig.PositionFieldsTransactionConfigDto;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import java.util.List;
import java.util.Map;

public interface IPositionFieldsTransactionConfigService {

  /**
   * Returns position fields and transaction configuration for a given instrument type.
   *
   * @param instrumentType the instrument type to fetch configuration for
   * @return a DTO containing all position fields and transaction-specific configuration
   */
  PositionConfigurationDto getPositionFieldsTransactionConfigParametersByInstrumentType(InstrumentTypeEnum instrumentType);

  List<PositionFieldsTransactionConfigDto> savePositionFieldsTransactionConfigs(
      List<PositionFieldsTransactionConfigDto> positionFieldsTransactionConfigList);

  List<PositionFieldsTransactionConfigDto> getPositionFieldsTransactionConfigByInstrumentType(InstrumentTypeEnum instrumentType);

  List<CashflowPositionFieldsLinkDto> getCashflowPositionFieldsLinkByTransactionNature(Long transactionNatureId);

    List<CashflowPositionFieldsLinkDto> getCashflowPositionFieldsLinkByTransactionNatureFromMap(Long transactionNatureId, Map<Long,
            List<PositionFieldsTransactionConfig>> positionFieldsTransactionConfigsByTransactionNature);

    List<PositionFieldsDto> getAllPositionFields();

    List<PositionFieldsDto> getActivePositionFields();
}
