package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.deal.RevisionModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.history.Revision;

@Mapper(config = GlobalMapperConfig.class)
public interface RevisionMapper {
    @Mapping(target = "operationType",   expression = "java(revision.getMetadata().getRevisionType())")
    @Mapping(target = "revisionDate",    expression = "java(((com.africinvest.erp.domain.audit.CustomRevisionEntity) revision.getMetadata().getDelegate()).getRevisionDate())")
    @Mapping(target = "responsibleName", expression = "java(((com.africinvest.erp.domain.audit.CustomRevisionEntity) revision.getMetadata().getDelegate()).getUser().getFullName())")
    RevisionModelDTO revisionToRevisionModelDto(Revision revision);

  //USE NORMAL CONVERTER
}
