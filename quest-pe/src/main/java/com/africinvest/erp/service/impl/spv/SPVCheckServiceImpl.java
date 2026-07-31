package com.africinvest.erp.service.impl.spv;

import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.service.spv.ISPVCheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SPVCheckServiceImpl implements ISPVCheckService {

  private final SPVRepository spvRepository;

  @Override
  public Boolean checkShortNameExistence(String shortName) {
    return spvRepository.countByShortName(shortName) > 0;
  }

  @Override
  public Boolean checkLegalNameExistence(String legalName) {
    return spvRepository.countByLegalName(legalName) > 0;
  }
}
