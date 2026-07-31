package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.Tag;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.ActivityParametersDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Crm.IActivityParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@AllArgsConstructor
public class ActivityParameterServiceImpl implements IActivityParameterService {

  private final IParameterTypesService parameterTypesService;


  private final ContactRepository contactRepository;

  private final AIUserRepository userRepository;

  private final AfricinvestEntityRepository africinvestEntityRepository;

  private final AIUserMapper aiUserMapper;

  private final ContactMapper contactMapper;


  private final AfricinvestEntityMapper africinvestEntityMapper;

  @Transactional
  @Override
  public ActivityParametersDto getActivityParameters() {
    ActivityParametersDto activityParameterDto = new ActivityParametersDto();
    activityParameterDto.setActivityTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.ACTIVITY_TYPE));
    activityParameterDto.setExternalParticipantsList(getExternalParticipantsList());
    activityParameterDto.setInternalParticipantsList(getInternalParticipantsList());
    activityParameterDto.setActivityOwnersList(getActivityOwnersList());
    return activityParameterDto;
  }

  @Transactional
  @Override
  public List<ContactNameDto> getExternalParticipantsList() {
    List<Contact> contacts;
    contacts = contactRepository.findAllByDisabledFalseAndMainMailNotNullAndEmployeeNotNull();
    return contactMapper.contactListToContactNameDtoList(contacts);
  }

  @Transactional
  @Override
  public List<AIUserDto> getInternalParticipantsList() {
    List<AIUser> users;
    users = userRepository.findAllActive();
    return aiUserMapper.aiUserListToAIUserDtoList(users);
  }

  @Transactional
  @Override
  public List<AfricinvestEntityDto> getRelatedToList() {
    List<AfricinvestEntity> relatedToList;
    relatedToList = africinvestEntityRepository.findAll();
    List<AfricinvestEntityDto> relatedToListDto = new ArrayList<>();
    for (AfricinvestEntity entity : relatedToList) {
      if (entity instanceof Contact || entity instanceof Company || entity instanceof Investor || entity instanceof OtherCompany
          || entity instanceof Tag || entity instanceof Fund) {
        relatedToListDto.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(entity));
      }
    }
    return relatedToListDto;

  }

  @Transactional
  @Override
  public List<AfricinvestEntityDto> getActivityOwnersList() {
    List<AIUser> users;
    users = userRepository.findAllActive();
    List<AfricinvestEntityDto> usersDto = new ArrayList<>();
    for (AIUser user : users) {
      usersDto.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(user));
    }
    return usersDto;
  }

  @Override
  public List<ParameterDto> getActivityType() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.ACTIVITY_TYPE);
  }


}
