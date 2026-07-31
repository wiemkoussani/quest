package com.africinvest.erp.service.impl.roleBasedAccessManagemet;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.FundDocumentMapper;
import com.africinvest.erp.converters.mappers.RoleMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.rbac.FundDocumentCategoryAccess;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.dto.fund.FundDocumentAccessConfigDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.userManagement.RoleDto;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.rbac.FundDocumentAccessConfigRepository;
import com.africinvest.erp.repository.rbac.FundDocumentCategoryAccessRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedDocumentAccessManagementConfigurationService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleBasedDocumentAccessManagementConfigurationServiceImpl implements IRoleBasedDocumentAccessManagementConfigurationService {


  private final AIUserRepository userRepository;
  private final FundRepository fundRepository;
  private final DealRepository dealRepository;
  private final FundDocumentAccessConfigRepository fundDocumentAccessConfigRepository;
  private final FundDocumentMapper fundDocumentMapper;
  private final FundDocumentCategoryAccessRepository fundDocumentCategoryAccessRepository;
  private final DocumentRepository documentRepository;
  private final RoleMapper roleMapper;
  private final AIUserMapper aiUserMapper;
  private final RoleBasedAccessManagementUtilsService roleBasedAccessManagementUtilsService;

  @Override
  public FundDocumentAccessConfigDto saveFundDocumentAccessConfig(Long fundId,
      FundDocumentAccessConfigDto fundDocumentAccessConfigDto) {
    FundDocumentAccessConfig fundDocumentAccessConfig;
    Fund fund = fundRepository.findById(fundId).orElse(null);
    List<Document> documents = documentRepository.findDocumentsByAfricinvestEntity_Id(fundId);
    if (fundDocumentAccessConfigDto.getId() != null) {
      fundDocumentAccessConfig = fundDocumentAccessConfigRepository.findById(
          fundDocumentAccessConfigDto.getId()).orElse(null);
    } else {
      fundDocumentAccessConfig = new FundDocumentAccessConfig();
    }
    fundDocumentAccessConfig.setFund(fund);
    FundDocumentAccessConfig res = saveAndUpdateDocumentsAccessConfig(fundDocumentAccessConfigDto,
        fundDocumentAccessConfig, documents);
    FundDocumentAccessConfigDto fundDocumentAccessConfigDto1 = new FundDocumentAccessConfigDto();
    fundDocumentAccessConfigDto1.setId(res.getId());
    List<EdmCategoryDto> edmCategoryDtoList = new ArrayList<>();
    res.getCategories().forEach(e -> {
      edmCategoryDtoList.add(fundDocumentMapper.edmCategoryToEdmCategoryDto(e.getCategory()));
    });
    fundDocumentAccessConfigDto1.setCategories(edmCategoryDtoList);
    return fundDocumentAccessConfigDto1;
  }

  private FundDocumentAccessConfig saveAndUpdateDocumentsAccessConfig(
      FundDocumentAccessConfigDto fundDocumentAccessConfigDto,
      FundDocumentAccessConfig fundDocumentAccessConfig, List<Document> documents) {
    List<FundDocumentCategoryAccess> categories = new ArrayList<>();
    List<Long> categoryIds = new ArrayList<>();
    fundDocumentAccessConfigDto.getCategories().forEach(e -> {
      categoryIds.add(e.getId());
      List<AIUser> users = new ArrayList<>();
      List<Role> authRoles = new ArrayList<>();
      List<AIUser> bl = new ArrayList<>();

      FundDocumentCategoryAccess fundDocumentCategoryAccess = saveFundDocumentCategoryAccess(e, authRoles, users,
          bl);
      categories.add(fundDocumentCategoryAccess);
      documents.forEach(d -> {
        if (d.getCategories() != null && !d.getCategories().isEmpty() && d.getCategories().stream()
            .anyMatch(edmCategory -> edmCategory.getId().equals(e.getId()))) {
          d.setAuthorizedUsers(users);
          d.setAuthorizedRoles(authRoles);
          d.setBlackListedUsers(bl);
        }
      });
    });
    documentRepository.saveAll(documents);
    fundDocumentAccessConfig.setCategories(categories);
    List<Role> roleList = new ArrayList<>();
    fundDocumentAccessConfigDto.getRelatedRoles().forEach(role ->
        roleList.add(roleMapper.roleDtoToRole(role)));
    List<Role> authRole = new ArrayList<>();
    fundDocumentAccessConfigDto.getAuthRoles().forEach(role ->
        authRole.add(roleMapper.roleDtoToRole(role)));
    List<AIUser> whiteList = new ArrayList<>();
    fundDocumentAccessConfigDto.getWhiteList().forEach(aiUser ->
        whiteList.add(aiUserMapper.aiUserDtoToSimpleAIUser(aiUser)));
    List<AIUser> blackList = new ArrayList<>();
    fundDocumentAccessConfigDto.getBlackList().forEach(aiUser ->
        blackList.add(aiUserMapper.aiUserDtoToSimpleAIUser(aiUser)));
    fundDocumentAccessConfig.setBlackList(blackList);
    fundDocumentAccessConfig.setWhiteList(whiteList);
    fundDocumentAccessConfig.setAuthRoles(authRole);
    fundDocumentAccessConfig.setRelatedRoles(roleList);
    FundDocumentAccessConfig res = fundDocumentAccessConfigRepository.save(
        fundDocumentAccessConfig);
    documents.forEach(document -> {
      List<AIUser> users = new ArrayList<>();
      boolean containsCategory = documents.stream()
          .flatMap(doc -> doc.getCategories().stream())
          .map(EdmCategory::getId)
          .anyMatch(categoryIds::contains);
      if (document.getCategories() != null && !document.getCategories().isEmpty() && !containsCategory) {
        document.setAuthorizedRoles(authRole);
        authRole.forEach(role -> {
          List<AIUser> usersByRole = new ArrayList<>();
          usersByRole.addAll(roleBasedAccessManagementUtilsService.getUsersByDynamicRole(role));
          usersByRole.forEach(user -> {
            if (!blackList.contains(user)) {
              users.add(user);
            }
          });
        });
        users.addAll(whiteList);

        document.setAuthorizedUsers(users);
        document.setBlackListedUsers(blackList);
      }
      if (document.getCategories() == null || document.getCategories().isEmpty()) {
        document.getAuthorizedUsers().addAll(new ArrayList<>(whiteList));
        document.setAuthorizedRoles(new ArrayList<>(authRole));
        document.setBlackListedUsers(new ArrayList<>(blackList));
      }
    });
    documentRepository.saveAll(documents);
    return res;
  }

  public FundDocumentCategoryAccess saveFundDocumentCategoryAccess(EdmCategoryDto e, List<Role> authRoles, List<AIUser> users,
      List<AIUser> bl) {
    FundDocumentCategoryAccess fundDocumentCategoryAccess = new FundDocumentCategoryAccess();
    fundDocumentCategoryAccess.setCategory(fundDocumentMapper.edmCategoryDtoToEdmCategory(e));
    if (e.getAuthorizedRoles() != null) {
      List<Role> roles = new ArrayList<>();
      e.getAuthorizedRoles().forEach(r -> {
        roles.add(roleMapper.roleDtoToRole(r));
        authRoles.add(roleMapper.roleDtoToRole(r));
        roleBasedAccessManagementUtilsService.getUsersByDynamicRole(roleMapper.roleDtoToRole(r)).forEach(user -> {
          if (e.getBlackListUsers() != null && !e.getBlackListUsers().contains(user)) {
            users.add(user);
          }
        });
      });
      fundDocumentCategoryAccess.setRoles(roles);
    }
    List<AIUser> wl = new ArrayList<>();
    if (e.getWhiteListUsers() != null) {
      e.getWhiteListUsers().forEach(u -> {

        AIUser user = userRepository.findById(u.getId()).orElse(null);
        wl.add(user);
        users.add(user);
      });
    }
    fundDocumentCategoryAccess.setWhiteListUsers(wl);
    if (e.getBlackListUsers() != null) {
      e.getBlackListUsers().forEach(r -> bl.add(userRepository.findById(r.getId()).orElse(null)));
    }
    fundDocumentCategoryAccess.setBlackListUsers(bl);
    fundDocumentCategoryAccess = fundDocumentCategoryAccessRepository.save(fundDocumentCategoryAccess);
    return fundDocumentCategoryAccess;
  }

  @Override
  public FundDocumentAccessConfigDto getFundDocumentAccessConfig(Long fundId, Integer revisionId) {
    FundDocumentAccessConfig fundDocumentAccessConfig = findFundDocumentAccessConfigFromRepository(
        fundId, revisionId);
    FundDocumentAccessConfigDto fundDocumentAccessConfigDto = new FundDocumentAccessConfigDto();
    List<EdmCategoryDto> edmCategoryDtos = new ArrayList<>();
    if (fundDocumentAccessConfig != null) {
      fundDocumentAccessConfigDto.setId(fundDocumentAccessConfig.getId());
      fundDocumentAccessConfig.getCategories().forEach(e -> {
        EdmCategoryDto edmCategoryDto = fundDocumentMapper.edmCategoryToEdmCategoryDto(
            e.getCategory());
        if (e.getRoles() != null) {
          List<RoleDto> roles = new ArrayList<>();
          e.getRoles().forEach(r -> roles.add(roleMapper.roleToRoleDto(r)));
          edmCategoryDto.setAuthorizedRoles(roles);
        }
        if (e.getWhiteListUsers() != null) {
          List<AIUserDto> roles = new ArrayList<>();
          e.getWhiteListUsers().forEach(r -> roles.add(aiUserMapper.aiUserToSimpleAIUserDto(r)));
          edmCategoryDto.setWhiteListUsers(roles);
        }
        if (e.getBlackListUsers() != null) {
          List<AIUserDto> roles = new ArrayList<>();
          e.getBlackListUsers().forEach(r -> roles.add(aiUserMapper.aiUserToSimpleAIUserDto(r)));
          edmCategoryDto.setBlackListUsers(roles);
        }
        edmCategoryDtos.add(edmCategoryDto);
      });
    }
    fundDocumentAccessConfigDto.setCategories(edmCategoryDtos);
    if (fundDocumentAccessConfig != null) {
      List<RoleDto> roleList = new ArrayList<>();
      fundDocumentAccessConfig.getRelatedRoles().forEach(role ->
          roleList.add(roleMapper.roleToRoleDto(role)));
      List<RoleDto> authRoles = new ArrayList<>();
      fundDocumentAccessConfig.getAuthRoles().forEach(role ->
          authRoles.add(roleMapper.roleToRoleDto(role)));
      List<AIUserDto> whiteList = new ArrayList<>();
      fundDocumentAccessConfig.getWhiteList().forEach(aiUser ->
          whiteList.add(aiUserMapper.aiUserToSimpleAIUserDto(aiUser)));
      List<AIUserDto> blackList = new ArrayList<>();
      fundDocumentAccessConfig.getBlackList().forEach(aiUser ->
          blackList.add(aiUserMapper.aiUserToSimpleAIUserDto(aiUser)));
      fundDocumentAccessConfigDto.setBlackList(blackList);
      fundDocumentAccessConfigDto.setWhiteList(whiteList);
      fundDocumentAccessConfigDto.setAuthRoles(authRoles);
      fundDocumentAccessConfigDto.setRelatedRoles(roleList);
    }
    return fundDocumentAccessConfigDto;
  }

  @Override
  public FundDocumentAccessConfigDto saveDealDocumentAccessConfig(Long dealId,
      FundDocumentAccessConfigDto fundDocumentAccessConfigDto) {
    FundDocumentAccessConfig fundDocumentAccessConfig;
    Deal deal = dealRepository.findById(dealId).orElse(null);
    List<Document> documents = documentRepository.findByCompany(deal.getCompany());
    if (fundDocumentAccessConfigDto.getId() != null) {
      fundDocumentAccessConfig = fundDocumentAccessConfigRepository.findById(
          fundDocumentAccessConfigDto.getId()).orElse(null);
    } else {
      fundDocumentAccessConfig = new FundDocumentAccessConfig();
    }
    fundDocumentAccessConfig.setDeal(deal);
    FundDocumentAccessConfig res = saveAndUpdateDocumentsAccessConfig(fundDocumentAccessConfigDto,
        fundDocumentAccessConfig, documents);
    FundDocumentAccessConfigDto fundDocumentAccessConfigDto1 = new FundDocumentAccessConfigDto();
    fundDocumentAccessConfigDto1.setId(res.getId());
    List<EdmCategoryDto> edmCategoryDtos = new ArrayList<>();
    res.getCategories().forEach(e ->
        edmCategoryDtos.add(fundDocumentMapper.edmCategoryToEdmCategoryDto(e.getCategory())));
    fundDocumentAccessConfigDto1.setCategories(edmCategoryDtos);
    return fundDocumentAccessConfigDto1;
  }

  @Override
  public FundDocumentAccessConfigDto getDealDocumentAccessConfig(Long dealId, Integer revisionId) {
    FundDocumentAccessConfig fundDocumentAccessConfig = findDealDocumentAccessConfigFromRepository(
        dealId, revisionId);
    FundDocumentAccessConfigDto fundDocumentAccessConfigDto = new FundDocumentAccessConfigDto();
    List<EdmCategoryDto> edmCategoryDtos = new ArrayList<>();
    if (fundDocumentAccessConfig != null) {
      fundDocumentAccessConfigDto.setId(fundDocumentAccessConfig.getId());
      fundDocumentAccessConfig.getCategories().forEach(e -> {
        EdmCategoryDto edmCategoryDto = fundDocumentMapper.edmCategoryToEdmCategoryDto(
            e.getCategory());
        if (e.getRoles() != null) {
          List<RoleDto> roles = new ArrayList<>();
          e.getRoles().forEach(r -> roles.add(roleMapper.roleToRoleDto(r)));
          edmCategoryDto.setAuthorizedRoles(roles);
        }
        if (e.getWhiteListUsers() != null) {
          List<AIUserDto> wl = new ArrayList<>();
          e.getWhiteListUsers().forEach(r -> wl.add(aiUserMapper.aiUserToSimpleAIUserDto(r)));
          edmCategoryDto.setWhiteListUsers(wl);
        }
        if (e.getBlackListUsers() != null) {
          List<AIUserDto> bl = new ArrayList<>();
          e.getBlackListUsers().forEach(r -> bl.add(aiUserMapper.aiUserToSimpleAIUserDto(r)));
          edmCategoryDto.setBlackListUsers(bl);
        }
        edmCategoryDtos.add(edmCategoryDto);
      });
    }
    if (fundDocumentAccessConfig != null) {
      List<RoleDto> roleList = new ArrayList<>();
      fundDocumentAccessConfig.getRelatedRoles().forEach(role ->
          roleList.add(roleMapper.roleToRoleDto(role)));
      List<RoleDto> authRoles = new ArrayList<>();
      fundDocumentAccessConfig.getAuthRoles().forEach(role ->
          authRoles.add(roleMapper.roleToRoleDto(role)));
      List<AIUserDto> whiteList = new ArrayList<>();
      fundDocumentAccessConfig.getWhiteList().forEach(aiUser ->
          whiteList.add(aiUserMapper.aiUserToSimpleAIUserDto(aiUser)));
      List<AIUserDto> blackList = new ArrayList<>();
      fundDocumentAccessConfig.getBlackList().forEach(aiUser ->
          blackList.add(aiUserMapper.aiUserToSimpleAIUserDto(aiUser)));
      fundDocumentAccessConfigDto.setBlackList(blackList);
      fundDocumentAccessConfigDto.setWhiteList(whiteList);
      fundDocumentAccessConfigDto.setAuthRoles(authRoles);
      fundDocumentAccessConfigDto.setRelatedRoles(roleList);
    }
    fundDocumentAccessConfigDto.setCategories(edmCategoryDtos);
    return fundDocumentAccessConfigDto;
  }

  FundDocumentAccessConfig findDealDocumentAccessConfigFromRepository(Long dealId,
      Integer revisionId) {
    if (revisionId != 0) {
      return null;
    } else {
      List<FundDocumentAccessConfig> fundDocumentAccessConfigList = fundDocumentAccessConfigRepository
          .findByDealId(dealId);
      return !fundDocumentAccessConfigList.isEmpty()
          ? fundDocumentAccessConfigList.get(0)
          : null;
    }
  }

  FundDocumentAccessConfig findFundDocumentAccessConfigFromRepository(Long fundId,
      Integer revisionId) {
    if (revisionId != 0) {
      return null;
    } else {
      List<FundDocumentAccessConfig> fundDocumentAccessConfigList = fundDocumentAccessConfigRepository.findByFundId(
          fundId);
      return !fundDocumentAccessConfigList.isEmpty()
          ? fundDocumentAccessConfigList.get(0)
          : null;
    }
  }

}
