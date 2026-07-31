package com.africinvest.erp.service.impl.spv;

import com.africinvest.erp.repository.shareholding.ShareholdingSPVRepository;
import com.africinvest.erp.service.spv.ISPVShareholdingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SPVShareholdingServiceImpl implements ISPVShareholdingService {
  private final ShareholdingSPVRepository shareholdingSpvRepository;

  @Override
  public void deleteShareholding(Long id) {
    shareholdingSpvRepository.deleteById(id);
  }
}
