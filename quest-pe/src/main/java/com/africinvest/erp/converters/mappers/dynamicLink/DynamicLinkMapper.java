package com.africinvest.erp.converters.mappers.dynamicLink;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.dto.relations.DynamicLinkDto;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.dto.relations.EntityRelatedDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class)
public interface DynamicLinkMapper {

  @Mapping(target = "linkId", source = "id")
  DynamicRelationDto dynamicLinkToDynamicRelationDto(DynamicLink dynamicLink);

  @Mapping(target = "entityName", source = "entity.name")
  @Mapping(target = "entityType", source = "entity.type")
  DynamicRelationDto dynamicLinkDtoToBidirectionalRelationDto(DynamicLinkDto dynamicLinkDto);


  default  EntityRelatedDto  dynamicLinkToEntityRelatedDto(DynamicLink dynamicLink) {
    if (dynamicLink.getCompany() != null && !String.valueOf(dynamicLink.getEntityType()).equals("DEAL")) {
      return new EntityRelatedDto(dynamicLink.getCompany().getId(), "COMPANY");
    }
    if (dynamicLink.getContact() != null) {
      return new EntityRelatedDto(dynamicLink.getContact().getId(), "CONTACT");
    }
    if (dynamicLink.getFund() != null) {
      return new EntityRelatedDto(dynamicLink.getFund().getId(), "FUND");
    }
    return new EntityRelatedDto(-1L, "NOT_PROVIDED");
  }


  @Mapping(target = "linkId", source = "id")
  @Mapping(target = "linkSubType", source = "subType")
  DynamicRelationDto userDynamicLinkToDynamicRelationDto(UserDynamicLink userDynamicLink);
}
