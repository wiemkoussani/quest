package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.converters.mappers.CapitalCallAndDistMapper;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fund.CapitalCallAndDistDto;
import com.africinvest.erp.repository.fund.CapitalCallAndDistRepository;
import com.africinvest.erp.service.Fund.ICapitalCallAndDistInvestorPortalService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CapitalCallAndDistInvestorPortalServiceImpl implements ICapitalCallAndDistInvestorPortalService {

  private final CapitalCallAndDistRepository capitalCallRepo;
  private final CapitalCallAndDistMapper capitalCallAndDistMapper;

  @Override
  public ResultListWrapper<CapitalCallAndDistDto> getCapitalCallAndDistByFundId(Long id,
                                                                                int pageNumber,
                                                                                int itemPerPage) {
    int pageSize = itemPerPage;
    List<CapitalCallAndDist> capitalCall = capitalCallRepo
        .findByFundIdOrderByDateDesc(id, PageRequest.of(pageNumber - 1, pageSize)).getContent();
    List<CapitalCallAndDistDto> capitalCallDto = new ArrayList<>();
    for (CapitalCallAndDist capital : capitalCall) {
      capitalCallDto.add(
          capitalCallAndDistMapper.capitalCallAndDistToCapitalCallAndDistDto(capital));
    }
    Long count = capitalCallRepo.countByFundId(id);
    return new ResultListWrapper<>(count, capitalCallDto);
  }

  @Override
  public ResultListWrapper<CapitalCallAndDistDto> getAllCapitalCallAndDistByFundId(Long id) {
    List<CapitalCallAndDist> capitalCall = capitalCallRepo.findByFundIdOrderByDateAsc(id);
    List<CapitalCallAndDistDto> capitalCallDto = new ArrayList<>();
    for (CapitalCallAndDist capital : capitalCall) {
      capitalCallDto.add(capitalCallAndDistMapper.capitalCallAndDistToCapitalCallAndDistDto(capital));
    }
    Long count = capitalCallRepo.countByFundId(id);
    return new ResultListWrapper<>(count, capitalCallDto);
  }

}
