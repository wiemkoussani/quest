package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.crm.ParameterDto;

import java.util.List;

public interface IMissionParameterService {
  List<ParameterDto> getTransportReservationTypes();

  List<ParameterDto> getOtherReservationTypes();

  List<ParameterDto> getTimePreference();

  List<ParameterDto> getClassPreference();

  List<ParameterDto> getBudgetCategories();

  List<ParameterDto> getPaymentMethods();

  List<ParameterDto> getReservationStatusList();
}
