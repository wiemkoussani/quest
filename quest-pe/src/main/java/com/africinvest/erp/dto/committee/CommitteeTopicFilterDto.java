package com.africinvest.erp.dto.committee;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CommitteeTopicFilterDto {

  private List<ParameterDto> committeeType = new ArrayList<>();

  private Date endDate;

  private Date startDate;
}
