package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.converters.mappers.CountryMapper;
import com.africinvest.erp.domain.company.CommitteeDecisionParameter;
import com.africinvest.erp.dto.committee.CommitteeMeetingParameters;
import com.africinvest.erp.dto.crm.CommitteeDecisionParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CountryDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.company.CommitteeDecisionParameterRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Parameter.ICommitteeParameterService;
import com.africinvest.erp.service.Parameter.ICountryService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.committee.ICommitteeMembershipService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommitteeParameterServiceImpl implements ICommitteeParameterService {

  private final AIUserRepository userRepository;
  private final AIUserMapper aiUserMapper;
  private final ICommitteeMembershipService committeeMembershipService;
  private final CommitteeDecisionParameterRepository committeeDecisionParameterRepository;
  private final CommitteeMapper committeeMapper;
  private final ICountryService countryService;
    private final IParameterTypesService parameterTypesService;


  @Override
  public CommitteeMeetingParameters getParameters() {
    CommitteeMeetingParameters parameters = new CommitteeMeetingParameters();
    parameters.getUsers().addAll(userRepository.findAllActive().stream().map(aiUserMapper::aiUserToSimpleAIUserDto)
        .collect(Collectors.toList()));
    parameters.setCommiteeTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.COMMITTEE_MEMBER_TYPE));
    parameters.setCountries( countryService.getActiveCountries());
    parameters.setCommitteeLocations(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.COMMITTEE_LOCATION));
    parameters.setCommitteeDecisions(getCommitteeDecisionParameter());
    parameters.setMainReasons(parameterTypesService.getCollectionByType(ParameterTypeEnum.MAIN_REASON));
    return parameters;
  }

  @Override
  public List<ParameterDto> getCommitteeStatusParameter() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.COMMITTEE_STATUS);
  }


  @Override
  public CommitteeMeetingParameters getCommitteeMeetingParametersByMemberTypeId(Long memberTypeId) {
    CommitteeMeetingParameters parameters = new CommitteeMeetingParameters();
    committeeMembershipService.getLastMembershipConfig(memberTypeId, parameters);
    parameters.getUsers().addAll(userRepository.findAllActive().stream().map(aiUserMapper::aiUserToSimpleAIUserDto)
        .collect(Collectors.toList()));
    parameters.setCommiteeTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.COMMITTEE_MEMBER_TYPE));
    parameters.setCountries(countryService.getActiveCountries());
    parameters.setCommitteeLocations(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.COMMITTEE_LOCATION));
    return parameters;
  }

  @Override
  public List<CommitteeDecisionParameterDto> getCommitteeDecisionParameter() {
    List<CommitteeDecisionParameterDto> result = new ArrayList<>();
    List<CommitteeDecisionParameter> committeeDecisionParameters = committeeDecisionParameterRepository.findByActiveTrueOrderBySortRankAsc();
    committeeDecisionParameters.forEach(
        committeeDecisionParameter -> result.add(
            committeeMapper.committeeDecisionParameterToCommitteeDecisionParameterDto(
                committeeDecisionParameter)));
    return result;
  }


}
