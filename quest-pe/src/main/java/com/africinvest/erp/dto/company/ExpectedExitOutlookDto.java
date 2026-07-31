package com.africinvest.erp.dto.company;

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
public class ExpectedExitOutlookDto {

  private Long id;

  private Date startProcessDate;

  private List<ParameterDto> expectedExits = new ArrayList<>();

  private String exitMultiples;

}
