package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.FundRaisingMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingColumnFilter;
import com.africinvest.erp.dto.fundRaising.FundRaisingDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.service.Fund.IFundRaisingSearchService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundRaisingSearchServiceImpl implements IFundRaisingSearchService {


  public static final int PAGE_SIZE = 20;
  private final IParameterTypesService parameterTypesService;

  private final FundRaisingRepository fundRaisingRepo;

  private final FundRaisingMapper fundRaisingMapper;

  private final ParameterMapper parameterMapper;

  @Override
  public List<String> getFundRaisingName() {
    return fundRaisingRepo.findFundName();
  }

  @Override
  public List<String> getInvestor() {
    return fundRaisingRepo.findInvestors();
  }

  @Override
  public List<String> getProbabilityOfClosing() {
    List<String> types = new ArrayList<>();
    for (ParameterDto param : parameterTypesService.getCollectionByType(
        ParameterTypeEnum.PROBABILITY_OF_CLOSING)) {
      types.add(param.getValue());
    }
    return types;
  }

  @Override
  public List<String> getFundRaisingStatus() {
    List<String> types = new ArrayList<>();
    for (ParameterDto param : parameterTypesService.getCollectionByType(
        ParameterTypeEnum.FUND_RAISING_STATUS)) {
      types.add(param.getValue());
    }
    return types;
  }

  @Override
  @Transactional
  public ResultListWrapper<FundRaisingDto> getFilteredFundRaising(FundRaisingColumnFilter filter,
      int page,
      int itemPerPage) {

    StringTokenizer st = new StringTokenizer(filter.getSources(), ";");
    List<String> source = new ArrayList<>();
    while (st.hasMoreTokens()) {
      source.add(st.nextToken());
    }
    List<FundRaisingDto> fundRaisingsDto = new ArrayList<>();
    ResultListWrapper<FundRaising> fundRaisings = fundRaisingRepo.findFundRaisingCustomFilter(
        filter.getNames(),
        filter.getNextActions(), filter.getInvestors(), filter.getProbabilityOfClosing(),
        filter.getStatus(),
        source, PageRequest.of(page - 1, PAGE_SIZE));
    for (FundRaising fundRaising : fundRaisings.getResults()) {
      fundRaisingsDto.add(fundRaisingMapper.fundRaisingToFundRaisingDto(fundRaising));
    }
    return new ResultListWrapper<>(fundRaisings.getCount(), fundRaisingsDto);
  }

}
