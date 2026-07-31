package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.chat.DeletedMember;
import com.africinvest.erp.dto.chat.DeletedMemberDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface DeletedMemberMapper {
  DeletedMember deletedMemberDtoTodeletedMember(DeletedMemberDto deletedMemberDto);

  DeletedMemberDto deletedMemberToDeletedMemberDto(DeletedMember deletedMember);
}
