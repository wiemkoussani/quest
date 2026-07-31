package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.grantmanagement.BenefitNameTypeMapper;
import com.africinvest.erp.domain.parameter.BenefitNameType;
import com.africinvest.erp.dto.grantmanagement.BenefitNameTypeDto;
import com.africinvest.erp.repository.parameter.GrantBenefitNameTypeRepository;
import com.africinvest.erp.service.Parameter.IGrantBenefitNameTypeService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class BenefitNameTypeServiceImpl implements IGrantBenefitNameTypeService {

  private BenefitNameTypeMapper grantBenefitNameTypeMapper;
  private GrantBenefitNameTypeRepository grantBenefitNameTypeRepository;

  @Override
  public List<BenefitNameTypeDto> getAllBenefitNames() {
    List<BenefitNameTypeDto> benefitNames = new ArrayList<BenefitNameTypeDto>();
    for (BenefitNameType benefitNameType : grantBenefitNameTypeRepository.findByActiveTrueOrderBySortRankAsc()) {
      benefitNames.add(grantBenefitNameTypeMapper.benefitNameTypeToBenefitNameTypeDto(benefitNameType));
    }
    return benefitNames;
  }

  @Override
  public void saveBenefitName(BenefitNameTypeDto benefitName) {
    BenefitNameType benefitNameType = grantBenefitNameTypeMapper.benefitNameTypeDtoToBenefitNameType(benefitName);
    grantBenefitNameTypeRepository.save(benefitNameType);
  }

  @Override
  public void delete(ArrayList<Long> deletedBenefitNameParameters) {
    List<BenefitNameType> benefitNameTypes = grantBenefitNameTypeRepository.findAllById(deletedBenefitNameParameters);
    benefitNameTypes.forEach(benefitNameType -> benefitNameType.setActive(false));
  }
}
