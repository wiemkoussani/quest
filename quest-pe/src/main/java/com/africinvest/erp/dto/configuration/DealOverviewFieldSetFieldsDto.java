package com.africinvest.erp.dto.configuration;

import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.OverviewFieldRelatedFieldSetEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class DealOverviewFieldSetFieldsDto {

    OverviewFieldRelatedFieldSetEnum fieldSet;

    Set<MandatoryFieldsEnum> fields;
    DealOverviewFieldSetFieldsDto primaryFieldSet;

    DealOverviewFieldSetFieldsDto secondaryFieldSet;
}
