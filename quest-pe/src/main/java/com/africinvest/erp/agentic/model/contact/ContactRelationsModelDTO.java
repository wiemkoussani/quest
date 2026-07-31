package com.africinvest.erp.agentic.model.contact;

import com.africinvest.erp.dto.relations.DynamicRelationDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ContactRelationsModelDTO {
    private String contactName;
    private String jobTitle;
    private String employer;
    private List<DynamicRelationDto> relations;
}
