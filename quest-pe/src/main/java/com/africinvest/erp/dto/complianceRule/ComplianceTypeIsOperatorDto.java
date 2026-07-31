package com.africinvest.erp.dto.complianceRule;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Deprecated
public class ComplianceTypeIsOperatorDto {

    private Long id;
    private List<String> values;
}
