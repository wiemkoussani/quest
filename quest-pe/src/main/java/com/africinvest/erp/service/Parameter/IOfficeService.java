package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.OfficeDto;

import java.util.List;

public interface IOfficeService {

  List<OfficeDto> getAllOffices();

  OfficeDto saveOffice(OfficeDto office);

  List<OfficeDto> getOffices();
}
