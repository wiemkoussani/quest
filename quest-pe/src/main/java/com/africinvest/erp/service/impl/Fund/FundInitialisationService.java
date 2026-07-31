package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.service.Fund.IFundService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundInitialisationService {

  private final IFundService fundService;

  @PostConstruct
  public void initilizeFundListDates() {
    fundService.initilizeFundListDates();
  }

}
