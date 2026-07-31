package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.crm.ContactInfoDto;
import com.africinvest.erp.dto.crm.OtherCompanyDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.repository.crm.ContactInfoRepository;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class, LocationMapper.class, AfricinvestEntityMapper.class, ContactInfoMapper.class})
public abstract class OtherCompanyMapper {

  protected final static String HIDE_EMAIL_OPERATION = "hidePrivateEmail";
  protected final static String HIDE_PHONE_OPERATION = "hidePrivatePhone";
  @Autowired
  protected ContactInfoRepository contactInfoRepository;
  @Autowired
  protected OperationRepository operationRepository;
  @Autowired
  protected RoleRepository roleRepository;
  @Autowired
  protected SessionBean sessionBean;
  @Autowired
  protected ContactInfoMapper contactInfoMapper;

  @Mapping(target = "active", ignore = true)
  @Mapping(target = "telephones", source = "info", qualifiedByName = "setOtherCompanyDtoTelephones")
  public abstract OtherCompanyDto otherCompanyToOtherCompanyDto(OtherCompany otherCompany);

  @Named("setOtherCompanyDtoTelephones")
  public List<ContactInfoDto> setOtherCompanyDtoTelephones(List<ContactInfo> infoList) {
    List<ContactInfoDto> telephones = new ArrayList<>();
    if (infoList != null) {
      for (ContactInfo info : infoList) {
        if (!info.isExclusive() || this.isVisibleForLoggedUser(ContactInfoEnum.PHONE)) {
          telephones.add(contactInfoMapper.contactInfoToContactInfoDto(info));
        }
      }
    }
    return telephones;
  }

  @Mapping(target = "countries", ignore = true)
  @Mapping(target = "active", ignore = true)
  @Mapping(target = "info", source = "telephones", qualifiedByName = "setOtherCompanyInfo")
  public abstract OtherCompany otherCompanyDtoToOtherCompany(OtherCompanyDto otherCompanyDto);

  //TODO: remove save from converter
  @Named("setOtherCompanyInfo")
  public List<ContactInfo> setOtherCompanyInfo(List<ContactInfoDto> telephones) {
    List<ContactInfo> infoList = new ArrayList<>();
    if (telephones != null && !telephones.isEmpty()) {
      for (ContactInfoDto phone : telephones) {
        ContactInfo info = contactInfoMapper.ContactInfoDtoToContactInfo(phone);
        info.setInfoType(ContactInfoEnum.PHONE);
        infoList.add(contactInfoRepository.save(info));
      }
    }
    return infoList;
  }

  public boolean isVisibleForLoggedUser(ContactInfoEnum infoType) {
    boolean visible = true;
    AIUser currentUser = sessionBean.getUser();
    Operation operation = (Objects.equals(infoType, ContactInfoEnum.EMAIL))
        ? operationRepository.findByOperation(HIDE_EMAIL_OPERATION)
        : operationRepository.findByOperation(HIDE_PHONE_OPERATION);
    for (Role role : currentUser.getRoles()) {
      List<GrantedAuthority> operations = new ArrayList<>(role.getOperations());
      Role currentRole = roleRepository.findById(role.getId()).orElse(null);
      if (operations.contains(operation) && visible == true) {
        visible = (infoType.equals(ContactInfoEnum.EMAIL))
            ? currentRole.getEmailBlacklist().contains(currentUser)
            : currentRole.getPhoneBlacklist().contains(currentUser);
      }
    }
    return visible;
  }
}
