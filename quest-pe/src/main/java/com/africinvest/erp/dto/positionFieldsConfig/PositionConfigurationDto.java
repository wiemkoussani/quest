package com.africinvest.erp.dto.positionFieldsConfig;

import com.africinvest.erp.dto.position.PositionFieldsDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO containing all position fields and their transaction-specific configurations.
 */
@Getter
@Setter
@NoArgsConstructor
public class PositionConfigurationDto {

  /** All available position fields. */
  private List<PositionFieldsDto> positionFields = new ArrayList<>();

  /** Transaction-specific configuration for position fields. */
  private List<PositionFieldsTransactionConfigDto> positionFieldsTransactionConfigDtos = new ArrayList<>();

}
