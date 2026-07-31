package com.africinvest.erp.service.impl.Financial;

import com.africinvest.erp.repository.deliverable.ComparatorParametersRepository;
import com.africinvest.erp.service.Financial.IFinancialComparatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinancialComparatorServiceImpl implements IFinancialComparatorService {

  private final ComparatorParametersRepository comparatorParametersRepository;

}
