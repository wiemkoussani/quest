package com.africinvest.erp.agentic.model.commun;

import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import lombok.Getter;
import lombok.Setter;
import org.javers.core.metamodel.annotation.DiffIgnore;

@Getter
@Setter
public class AfricinvestEntityModelDTO {
    private String name;

    @DiffIgnore
    private String subType;

    @DiffIgnore
    private AfricinvestEntityEnumType type;

    @DiffIgnore
    private AfricinvestEntityCategoryEnum category;
}
