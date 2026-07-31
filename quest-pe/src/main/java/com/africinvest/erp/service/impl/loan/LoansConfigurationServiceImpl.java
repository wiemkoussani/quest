package com.africinvest.erp.service.impl.loan;

import com.africinvest.erp.converters.mappers.LoanMapper;
import com.africinvest.erp.domain.loan.LoanConfiguration;
import com.africinvest.erp.dto.loan.LoanConfigurationDto;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import com.africinvest.erp.repository.loan.LoanConfigurationRepository;
import com.africinvest.erp.service.loan.ILoansConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoansConfigurationServiceImpl implements ILoansConfigurationService {

  private final LoanConfigurationRepository loanConfigurationRepository;
  private final LoanMapper loanMapper;

  @Override
  public void saveLoanConfiguration(LoanConfigurationDto configDto) {
    LoanConfiguration config = loanMapper.loanConfigurationDtoToLoanConfiguration(configDto);
    loanConfigurationRepository.save(config);
  }

  @Override
  public List<LoanConfigurationDto> getLoanConfiguration() {
    List<LoanCategoryEnum> categories = new ArrayList<>(Arrays.asList(LoanCategoryEnum.PORTFOLIO, LoanCategoryEnum.INVESTORS));
    List<LoanConfiguration> loanConfigurations = loanConfigurationRepository.findTopByLoanCategoriesOrderByIdDesc(categories);
    return (!loanConfigurations.isEmpty()) ? loanMapper.loanConfigurationListToLoanConfigurationDtoList(loanConfigurations) : new ArrayList<>();
  }

  @Override
  public LoanConfigurationDto getLoanConfigurationByLoanCategory(LoanCategoryEnum loanCategory) {
    return loanMapper.loanConfigurationToLoanConfigurationDto(loanConfigurationRepository.findTopByLoanCategoryOrderByIdDesc(loanCategory));
  }

}
