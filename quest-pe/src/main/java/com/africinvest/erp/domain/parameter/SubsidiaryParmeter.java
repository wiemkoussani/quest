package com.africinvest.erp.domain.parameter;


import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.Entity;
import static com.africinvest.erp.enumerations.ParameterTypeEnum.USER_SUBSIDIARY;

@Getter
@Setter
@Entity
@Audited
public class SubsidiaryParmeter extends Parameter{

    private String subsidiaryLink;

    public SubsidiaryParmeter() {
        this.setType(USER_SUBSIDIARY);
    }
}
