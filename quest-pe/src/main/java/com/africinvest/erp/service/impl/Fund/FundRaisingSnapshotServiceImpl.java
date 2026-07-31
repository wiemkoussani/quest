package com.africinvest.erp.service.impl.Fund;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.FundRaisingMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingFilterDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingSnapshotDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsFundRaisingSpecification;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.specification.FundRaisingSpecification;
import com.africinvest.erp.service.Fund.IFundRaisingSnapshotService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundRaisingSnapshotServiceImpl implements IFundRaisingSnapshotService {


  private final FundRaisingRepository fundRaisingRepo;

  private final FundRaisingMapper fundRaisingMapper;

  private final ParameterRepository parameterRepository;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  @Override
  public LinkedHashMap<String, List<FundRaisingSnapshotDto>> getFundRaisingSnapshots(int pageNumber,
      int itemPerPage) {
    LinkedHashMap<String, List<FundRaisingSnapshotDto>> fundRaisingSnapshots = new LinkedHashMap<>();
    List<Parameter> fundRaisingParamList = parameterRepository
        .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.FUND_RAISING_STATUS);
    for (Parameter parameter : fundRaisingParamList) {
      List<FundRaisingSnapshotDto> fundRaisingSnapshotDtoList = getFundRaisingSnapshotsByStatus(
          pageNumber,
          itemPerPage, parameter);
      fundRaisingSnapshots.put(parameter.getValue(), fundRaisingSnapshotDtoList);
    }
    return fundRaisingSnapshots;
  }

  public List<FundRaisingSnapshotDto> getFundRaisingSnapshotsByStatus(int pageNumber,
      int itemPerPage,
      Parameter fundRaisingStatus) {
    Specification<FundRaising> specification = Specification.where(
        new EntitySpecification<>(new FundRaisingSpecification(Arrays.asList(fundRaisingStatus)), new SpecificationConfig()));
    AccessRightsFundRaisingSpecification accessRightsSpecification = accessRightsSpecificationService.getFundraisingSpecification();
    specification = specification.and(accessRightsSpecification);
    List<FundRaising> fundRaisingsByStatus = fundRaisingRepo
        .findAll(specification, PageRequest.of(pageNumber - 1, itemPerPage))
        .getContent();
    List<FundRaisingSnapshotDto> fundRaisingSnapshotDtoList = new ArrayList<>();
    for (FundRaising fundRaising : fundRaisingsByStatus) {
      FundRaisingSnapshotDto fundRaisingSnapshotDto = fundRaisingMapper.fundRaisingToFundRaisingSnapshotDto(
          fundRaising);
      fundRaisingSnapshotDtoList.add(fundRaisingSnapshotDto);
    }
    return fundRaisingSnapshotDtoList;
  }

  @Override
  public List<FundRaisingSnapshotDto> getFundRaisingStatusSnapshots(int page, int itemPerPage,
      Long parameterId) {
    Parameter param = parameterRepository.findById(parameterId).orElse(null);
    return getFundRaisingSnapshotsByStatus(page, itemPerPage,
        param);
  }

  @Override
  public LinkedHashMap<String, List<FundRaisingSnapshotDto>> getFilteredFundRaisingSnapshots(
      FundRaisingFilterDto filter, int page, int itemsPerPage) {
    LinkedHashMap<String, List<FundRaisingSnapshotDto>> fundRaisingSnapshots = new LinkedHashMap<>();

    List<Parameter> fundRaisingParamList = parameterRepository
        .findByTypeAndActiveTrueOrderBySortRankAsc(ParameterTypeEnum.FUND_RAISING_STATUS);

    for (Parameter parameter : fundRaisingParamList) {
      List<FundRaisingSnapshotDto> fundRaisingSnapshotDtoList = getFundRaisingFilteredSnapshotsByStatus(
          filter,
          page, itemsPerPage, parameter);
      fundRaisingSnapshots.put(parameter.getValue(), fundRaisingSnapshotDtoList);
    }
    return fundRaisingSnapshots;
  }

  private List<FundRaisingSnapshotDto> getFundRaisingFilteredSnapshotsByStatus(
      FundRaisingFilterDto filter, int page,
      int itemsPerPage, Parameter parameter) {
    List<Long> funds = new ArrayList<>();
    List<Long> investors = new ArrayList<>();
    List<Parameter> status = new ArrayList<>();
    List<Parameter> temperature = new ArrayList<>();
    for (AfricinvestEntityDto dto : filter.getFund()) {
      funds.add(dto.getId());
    }
    for (AfricinvestEntityDto dto : filter.getInvestor()) {
      investors.add(dto.getId());
    }
    status.clear();
    status.add(parameter);
    ResultListWrapper<FundRaising> fundRaisings = fundRaisingRepo.findFundRaisingCustom(funds,
        status, investors,
        temperature, PageRequest.of(page - 1, itemsPerPage), true);
    List<FundRaisingSnapshotDto> fundRaisingSnapshotDtoList = new ArrayList<>();
    for (FundRaising fundRaising : fundRaisings.getResults()) {
      FundRaisingSnapshotDto fundRaisingSnapshotDto = fundRaisingMapper.fundRaisingToFundRaisingSnapshotDto(
          fundRaising);
      fundRaisingSnapshotDtoList.add(fundRaisingSnapshotDto);
    }
    return fundRaisingSnapshotDtoList;
  }

  @Override
  public List<FundRaisingSnapshotDto> getFundRaisingStatusFilteredSnapshots(
      FundRaisingFilterDto filter, int page,
      int itemPerPage, Long parameterId) {
    Parameter param = parameterRepository.findById(parameterId).orElse(null);
    return getFundRaisingFilteredSnapshotsByStatus(filter,
        page, itemPerPage,
        param);
  }


}
