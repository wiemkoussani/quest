package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.service.Parameter.IMissionParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MissionParameterServiceImpl implements IMissionParameterService {

  private final IParameterTypesService parameterTypesService;

  @Override
  public List<ParameterDto> getTransportReservationTypes() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.TRANSPORT_RESERVATION_TYPE);
  }

  @Override
  public List<ParameterDto> getOtherReservationTypes() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.OTHER_RESERVATION_TYPE);
  }

  @Override
  public List<ParameterDto> getTimePreference() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.TIME_PREFERENCE);
  }

  @Override
  public List<ParameterDto> getClassPreference() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.CLASS_PREFERENCE);
  }

  @Override
  public List<ParameterDto> getBudgetCategories() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.BUDGET_CATEGORIES);
  }

  @Override
  public List<ParameterDto> getPaymentMethods() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.PAYMENT_METHOD);
  }

  @Override
  public List<ParameterDto> getReservationStatusList() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.MISSION_RESERVATION_STATUS);
  }
}
