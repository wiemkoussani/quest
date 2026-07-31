package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.task.ChatEntity;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ChatEntityDto;
import com.africinvest.erp.dto.commons.ChatEntityGridDto;
import com.africinvest.erp.dto.commons.MessageReceiverDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.MessageReceiverTypeEnum;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.parameter.OfficeRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import java.util.ArrayList;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class,
    AfricinvestEntityMapper.class, DocumentMapper.class})

public abstract class ChatMapper {

  @Autowired
  protected AIUserRepository userRepository;

  @Autowired
  protected FundRepository fundRepository;

  @Autowired
  protected OfficeRepository officeRepository;


  public List<MessageReceiverDto> africinvestEntitySummaryToMessageReceiverDtoList(
      AfricinvestEntitySummary africinvestEntitySummary) {
    List<MessageReceiverDto> dtos = new ArrayList<MessageReceiverDto>();
    MessageReceiverDto dto = africinvestEntitySummaryToPartialMessageReceiverDto(
        africinvestEntitySummary);
    if (africinvestEntitySummary.getType() != null) {
      if (africinvestEntitySummary.getType().equals(AfricinvestEntityEnumType.FUND)) {
        MessageReceiverDto fundDto = africinvestEntitySummaryToPartialMessageReceiverDto(
            africinvestEntitySummary);
        fundDto.setType(MessageReceiverTypeEnum.FUND_OWNER);
        fundDto.setName(africinvestEntitySummary.getName() + "(Fund Owner)");
        dtos.add(fundDto);
        dto.setType(MessageReceiverTypeEnum.FUND_TEAM);
        dto.setName(africinvestEntitySummary.getName() + "(Fund Team)");

      } else {
        dto.setType(MessageReceiverTypeEnum.USER);
      }
      dtos.add(dto);
    }
    return dtos;
  }


  @Mapping(target = "type", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "entityId", source = "id")
  public abstract MessageReceiverDto africinvestEntitySummaryToPartialMessageReceiverDto(
      AfricinvestEntitySummary africinvestEntitySummary);


  @Mapping(target = "name", source = "officeName")
  @Mapping(target = "type", constant = "OFFICE")
  @Mapping(target = "entityId", source = "id")
  @Mapping(target = "id", ignore = true)
  public abstract MessageReceiverDto officeToMessageReceiverDto(Office office);


  public ChatEntity chatEntityDtoToChatEntity(ChatEntityDto dto) {
    ChatEntity chatEntity = new ChatEntity();
    if (dto.getId() != null) {
      chatEntity.setId(dto.getId());
    }
    if (dto.getBody() != null) {
      chatEntity.setBody(dto.getBody());
    }
    if (dto.getSubject() != null) {
      chatEntity.setSubject(dto.getSubject());
    }
    if (dto.getReceivers() != null && dto.getReceivers().size() > 0) {
      dto.getReceivers().stream().forEach(receiver -> {
        MessageReceiverTypeEnum type = receiver.getType();
        switch (type) {
          case USER:
            AIUser user = userRepository.findById(receiver.getEntityId()).orElse(null);
            if (user == null) {
              try {
                throw new UserNotFoundException();
              } catch (UserNotFoundException e) {
              }
            }
            chatEntity.getReceivers().add(user);
            chatEntity.getMails().add(user.getEmail());
            break;
          case FUND_OWNER:
            Fund fund = fundRepository.findById(receiver.getEntityId()).orElse(null);
            if (fund == null) {
              try {
                throw new FundNotFoundException();
              } catch (FundNotFoundException e) {
              }
            }
            chatEntity.getReceivers().addAll(fund.getFundOwners());
            chatEntity.getMails().addAll(fund.getFundOwners().stream().map(AIUser::getEmail).toList());
            break;
          case FUND_TEAM:
            Fund fundTeam = fundRepository.findById(receiver.getEntityId()).orElse(null);
            if (fundTeam == null) {
              try {
                throw new FundNotFoundException();
              } catch (FundNotFoundException e) {
              }
            }
            fundTeam.getDynamicTeam().getTeamMembers().stream().forEach(teamMemberInstance -> {
              chatEntity.getReceivers().add(teamMemberInstance.getConcreteUser());
              chatEntity.getMails().add(teamMemberInstance.getConcreteUser().getEmail());
            });
            break;
          case OFFICE:
            userRepository.findByOffice_Id(receiver.getEntityId()).stream().forEach(usr -> {
              chatEntity.getReceivers().add(usr);
              chatEntity.getMails().add(usr.getEmail());
            });
            break;
          default:
            break;
        }
      });
    }
    return chatEntity;
  }


  public abstract ChatEntityGridDto chatEntityToChatEntityGridDto(ChatEntity chatEntity);


}
