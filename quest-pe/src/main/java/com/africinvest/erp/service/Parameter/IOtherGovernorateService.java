package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.OtherGovernorateDto;
import org.springframework.stereotype.Service;

import java.util.List;

public interface IOtherGovernorateService {

  List<OtherGovernorateDto> getAllGovernorates();

  void saveGovernorate(OtherGovernorateDto region);
}
