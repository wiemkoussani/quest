package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.erp.converters.mappers.ProfileMapper;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.domain.userManagement.UserProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyProfileDto;
import com.africinvest.erp.dto.userManagement.UserProfileDto;
import com.africinvest.erp.dto.workflow.RoleTitleByUsedWorkflowDto;
import com.africinvest.erp.repository.deliverable.CompanyProfileMetricConfigRepository;
import com.africinvest.erp.repository.userManagement.CompanyProfileRepository;
import com.africinvest.erp.repository.userManagement.UserProfileRepository;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.UserManagement.IUserCompanyProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserCompanyProfileServiceImpl implements IUserCompanyProfileService {

  final UserProfileRepository userProfileRepository;

  final CompanyProfileRepository companyProfileRepository;

  final ProfileMapper profileMapper;

  final IParameterService parameterService;

  private final CompanyProfileMetricConfigRepository companyProfileMetricConfigRepository;


  @Override
  @Transactional
  public ResultListWrapper<UserProfileDto> getUserProfileList() {
    List<UserProfile> users;
    users = userProfileRepository.findAll();
    List<UserProfileDto> dtos = new ArrayList<>();

    for (UserProfile userProfile : users) {
      dtos.add(profileMapper.userProfileToUserProfileDto(userProfile));
    }
    Long count = userProfileRepository.count();
    return new ResultListWrapper<>(count, dtos);
  }

  @Override
  @Transactional
  public ResultListWrapper<CompanyProfileDto> getCompanyProfileList() {
    List<CompanyProfile> companyProfiles;
    List<CompanyProfileDto> dtos = new ArrayList<>();

    companyProfiles = companyProfileRepository.findAll();
    for (CompanyProfile companyProfile : companyProfiles) {
      dtos.add(profileMapper.companyProfileToCompanyProfileDto(companyProfile));
    }

    return new ResultListWrapper<>(companyProfileRepository.count(), dtos);
  }

  @Override
  @Transactional
  public UserProfileDto saveUserProfile(UserProfileDto dto) {
    UserProfile userProfile = profileMapper.userProfileDtoToUserProfile(dto);
    userProfile = userProfileRepository.save(userProfile);
    return profileMapper.userProfileToUserProfileDto(userProfile);
  }

  @Override
  @Transactional
  public CompanyProfileDto saveCompanyProfile(CompanyProfileDto dto) {
    CompanyProfile companyProfile;
    companyProfile = companyProfileRepository.save(
        profileMapper.companyProfileDtoToCompanyProfile(dto));
    CompanyProfileDto companyDto = profileMapper.companyProfileToCompanyProfileDto(companyProfile);
    companyDto.getSectors().clear();
    companyDto.setSectors(dto.getSectors());
    companyDto.getCountries().clear();
    companyDto.setCountries(dto.getCountries());
    return companyDto;
  }

  @Override
  @Transactional
  public void deleteUserProfile(Long id) {
    userProfileRepository.deleteById(id);
  }

  @Override
  @Transactional
  public void deleteCompanyProfile(Long id) {
    companyProfileRepository.deleteById(id);
  }

  @Override
  @Transactional
  public List<RoleTitleByUsedWorkflowDto> getAllJobsTitleValidator() {
    List<RoleTitleByUsedWorkflowDto> result;
    result = parameterService.getAllUsedRoleTitles();
    return result;
  }


  @Override
  public Boolean verifyCompanyProfileExist(Long id) {
    Long count = companyProfileMetricConfigRepository.countCompanyProfile(id);
    if (count == 0) {
      return false;
    } else {
      return true;
    }
  }

  @Override
  public Boolean verifyCompanyProfileNotRelatedToEntities(Long id) {

    int exist = companyProfileRepository.companyProfileExist(id);
    if (exist == 1) {
      return false;
    } else {
      return true;
    }

  }
}
