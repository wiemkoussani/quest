package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.*;
import com.africinvest.erp.dto.userManagement.*;
import com.africinvest.erp.enumerations.PasswordStatusEnum;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.views.AIUserDealView;
import com.africinvest.integration.affinity.AffinityUser;
import com.africinvest.integration.affinity.AffinityUserDto;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class,
    AfricinvestEntityMapper.class,
    DocumentMapper.class, DealMapper.class, InvestorMapper.class,
    CompanyMapper.class, RoleMapper.class, WorkflowDefinitionMapper.class,
    DealCompanyParametersMapper.class})

public abstract class AIUserMapper {


  @Autowired
  protected CompanyRepository companyRepository;

  @Autowired
  protected InvestorPortalUserRepository ipUserRepository;

  @Autowired
  protected DocumentRepository documentRepository;

  @Autowired
  protected RoleRepository roleRepository;

  @Value("${application.fileLocation}")
  protected String fileLocation;


  @Mapping(target = "name", source = "aiUser", qualifiedByName = "createFullName")
  public abstract AIUserDto aiUsertoAIUserDto(AIUser aiUser);

  @Named("aiUserToSimpleAIUserDto")
  @Mapping(target = "backOffice", ignore = true)
  @Mapping(target = "login", ignore = true)
  @Mapping(target = "image", ignore = true)
  public abstract AIUserDto aiUserToSimpleAIUserDto(AIUser aiUser);

  @Mapping(target = "image", ignore = true)
  public abstract AIUser aiUserDtoToAIUser(AIUserDto dto);

  @Named("aiUserDtoToSimpleAIUser")
  @Mapping(target = "backOffice", ignore = true)
  @Mapping(target = "position", ignore = true)
  @Mapping(target = "login", ignore = true)
  @Mapping(target = "image", ignore = true)
  @Mapping(target = "email", ignore = true)
  public abstract AIUser aiUserDtoToSimpleAIUser(AIUserDto dto);

  public abstract List<AIUser> aiUserDtoListToAIUserList(List<AIUserDto> aiUserDtoList);


  @Mapping(target = "hasTemporaryAccess", source = "temporaryAccess")
  @Mapping(target = "temporaryAccessBeginDate", source = "temporaryAccessStartDate")
  @Mapping(target = "investors", ignore = true)
  public abstract InvestorPortalUser investorPortalUserDtoToInvestorPortalUser(
      InvestorPortalUserDto dto);


  @Mapping(target = "temporaryAccess", source = "hasTemporaryAccess")
  @Mapping(target = "temporaryAccessStartDate", source = "temporaryAccessBeginDate")
  public abstract InvestorPortalUserDto investorPortalUserToInvestorPortalUserDto(
      InvestorPortalUser ipUser);


  @Mapping(target = "id", ignore = true)
  @Mapping(target = "temporaryAccessBeginDate", source = "temporaryAccessStartDate")
  @Mapping(target = "hasTemporaryAccess", source = "temporaryAccess")
  @Mapping(target = "image", source = "profile", qualifiedByName = "getImageFromAIUserProfileViewDto")
  @Mapping(target = "roles", source = "profile", qualifiedByName = "getRolesFromAIUserProfileViewDto")
  protected abstract InvestorPortalUser aiUserProfileViewDtoToInvestorPortalUser(
      @MappingTarget InvestorPortalUser user, AIUserProfileViewDto profile);


  public InvestorPortalUser aiUserProfileViewDtoToInvestorPortalUser(AIUserProfileViewDto profile,
      InvestorPortalUser investorPortalUser) throws UserNotFoundException {
    InvestorPortalUser user = ipUserRepository.findById(investorPortalUser.getId()).orElse(null);
    if (user != null) {
      aiUserProfileViewDtoToInvestorPortalUser(user, profile);
    } else {
      throw new UserNotFoundException();
    }
    return user;
  }

  @Named("getImageFromAIUserProfileViewDto")
  protected Document getImageFromAIUserProfileViewDto(AIUserProfileViewDto profile) {
    if (profile.getImageDto() != null) {
      Document image = documentRepository.findById(profile.getImageDto().getId()).orElse(null);
      image.setPath(fileLocation + image.getName());
      documentRepository.save(image);
      return image;
    }
    return null;
  }

  @Named("getRolesFromAIUserProfileViewDto")
  protected Set<Role> getRolesFromAIUserProfileViewDto(AIUserProfileViewDto profile) {
    if (profile.getRoles() == null) {
      return new HashSet<>();
    }
    return profile.getRoles().stream().map(RoleDto::getId)
        .map(id -> roleRepository.findById(id).orElse(null)).collect(Collectors.toSet());
  }


  public abstract AIUser companyPortalUserDtoToAIUser(CompanyPortalUserDto dto);


  public abstract CompanyPortalUserDto companyPortalUserToCompanyPortalUserDto(
      CompanyPortalUser companyUser);


  public abstract List<CompanyPortalUserDto> companyPortalUserListToCompanyPortalUserDtoList(
      List<CompanyPortalUser> companyUserList);


  @Mapping(target = "company", source = "company.id", qualifiedByName = "findCompanyById")
  public abstract CompanyPortalUser companyPortalUserDtoToCompanyPortalUser(
      CompanyPortalUserDto companyPortalUserDto);


  public abstract List<AIUserDto> aiUserListToAIUserDtoList(List<AIUser> users);


  public abstract Set<AIUserDto> aiUserSetToAIUserDtoSet(Set<AIUser> users);


  @Mapping(target = "imageDto", source = "image")
  @Mapping(target = "createdOn", source = "creationDate")
  public abstract AIUserProfileViewDto aiUserToAIUserProfileViewDto(AIUser user);


  @Mapping(target = "imageDto", source = "image")
  @Mapping(target = "createdOn", source = "creationDate")
  @Mapping(target = "passwordStatus", source = "user", qualifiedByName = "getPasswordStatus")
  public abstract AIUserListViewDto aiUserToAIUserListViewDto(AIUser user);

  @Named("getPasswordStatus")
  protected PasswordStatusEnum getPasswordStatus(AIUser user) {
    return user.getActivePasswordHistory() != null ? user.getActivePasswordHistory().getPasswordStatus() : null;
  }


  public abstract AIUserLogInfoDto aiUserLogInfoToAIUserLogInfoDto(AIUserLogInfo logInfo);


  public abstract AIUserRoleViewDto aiUserToAIUserRoleViewDto(AIUser user);


  @Mapping(target = "temporaryAccessStartDate", source = "temporaryAccessBeginDate")
  @Mapping(target = "imageDto", source = "image")
  @Mapping(target = "temporaryAccess", source = "hasTemporaryAccess")
  public abstract AIUserProfileViewDto investorPortalUserToAIUserProfileViewDto(
      InvestorPortalUser investorPortalUser);

  @Mapping(target = "companyId", source = "company.id")
  @Mapping(target = "companyTypeValue", source = "company.type.value")
  public abstract AIUserProfileViewDto companyPortalUserToAIUserProfileViewDto(
      CompanyPortalUser companyPortalUser);


  public abstract AffinityUserDto affinityUserToAffinityUserDto(AffinityUser affinity);


  public abstract AIUser aiUserSummaryDtoToAIUser(AIUserSummaryDto aiUserSummaryDto);

  @Named("aiUserMemberSummaryDtoToAIUser")
  public abstract AIUser aiUserMemberSummaryDtoToAIUser(AIUserMemberSummaryDto aiUserMemberSummaryDto);


  public abstract AIUserSummaryDto aiUserToAIUserSummaryDto(AIUser aiUser);

  @Named("aiUserToAIUserMemberSummaryDto")
  public abstract AIUserMemberSummaryDto aiUserToAIUserMemberSummaryDto(AIUser aiUser);

  public abstract List<AIUserSummaryDto> aiUserListToAIUserSummaryDtoList(List<AIUser> aiUserList);

  @Mapping(target = "image", source = "imageDto")
  @Mapping(target = "creationDate", source = "createdOn")
  @Mapping(target = "office", ignore = true)
  public abstract AIUser aiUserProfileViewDtoToAIUser(
      AIUserProfileViewDto aiUserProfileViewDto);


  @Named("createFullName")
  protected String createFullName(AIUser user) {
    return user.getFirstName() + " " + user.getLastName();
  }

  @Named("getParameterValue")
  protected String getParameterValue(Parameter parameter) {
    return parameter.getValue();
  }

  @Named("findCompanyById")
  protected Company findCompanyById(Long id) {
    return companyRepository.findById(id).orElse(null);
  }

  public abstract AIUser AIUserDealViewToAIUser(AIUserDealView aiUserDealView);

  public abstract AIUserModelDTO aiUserToAIUserModelDTO(AIUser user);



}
