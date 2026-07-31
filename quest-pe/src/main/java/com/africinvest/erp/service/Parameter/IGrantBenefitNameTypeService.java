package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.grantmanagement.BenefitNameTypeDto;

import java.util.ArrayList;
import java.util.List;

public interface IGrantBenefitNameTypeService {

  List<BenefitNameTypeDto> getAllBenefitNames();

  void saveBenefitName(BenefitNameTypeDto region);

  void delete(ArrayList<Long> deletedBenefitNameParameters);
}
