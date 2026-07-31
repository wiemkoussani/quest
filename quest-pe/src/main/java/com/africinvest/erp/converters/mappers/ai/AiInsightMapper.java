package com.africinvest.erp.converters.mappers.ai;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.ai.insight.AiInsight;
import com.africinvest.erp.dto.ai.AiInsightDTO;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface AiInsightMapper {

    AiInsight toEntity(AiInsightDTO dto);
    AiInsightDTO toDto(AiInsight entity);
}
