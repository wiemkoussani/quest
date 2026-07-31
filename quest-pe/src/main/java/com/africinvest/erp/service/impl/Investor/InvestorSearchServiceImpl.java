package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.InvestorColumnFilter;
import com.africinvest.erp.dto.investor.InvestorGridDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.service.Investor.IInvestorSearchService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorSearchServiceImpl implements IInvestorSearchService {

  public static final int PAGE_SIZE = 20;
  private final InvestorRepository investorRepository;
  private final InvestorMapper investorMapper;

  @Override
  @Transactional
  public ResultListWrapper<InvestorGridDto> getFilteredInvestors(InvestorColumnFilter filter,
      int page) {

    List<Long> countries = new ArrayList<>();
    for (LocationDto entity : filter.getCountries()) {
      countries.add(entity.getId());
    }
    ResultListWrapper<Investor> investors = investorRepository.findInvestorCustomFilter(
        filter.getInstitutionNames(), filter.getCategories(), filter.getAdress(), filter.getAbout(),
        countries,
        PageRequest.of(page - 1, PAGE_SIZE));
    List<InvestorGridDto> investorsDto = new ArrayList<>();
    for (Investor investor : investors.getResults()) {
      investorsDto.add(investorMapper.investorToInvestorGridDto(investor));
    }
    return new ResultListWrapper<>(investors.getCount(), investorsDto);
  }

  @Override
  public List<String> getInstitutionNames() {
    return investorRepository.findInstitutionNames();
  }

  @Override
  public List<String> getAdress() {
    return investorRepository.findAdress();
  }

  @Override
  public List<String> getAbout() {
    return investorRepository.findAbout();
  }

}
