package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PeriodDto {

  private OrderedParameterDto scenario;

  private String periodOrDate;

  private String periodType;

  private Date exactDate;

  private String value;

  private Integer year;

  private String identifier;

  private String yearType;
}
