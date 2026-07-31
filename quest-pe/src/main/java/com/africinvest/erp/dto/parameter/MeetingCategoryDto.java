package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MeetingCategoryDto {

  private Long id;

  private String label;

  private boolean active;

  private List<ParameterDto> meetingTypes;

  private boolean identified;

  private boolean inPortfolio;

  private boolean exited;

  private boolean dead;

  private Integer sortRank;

  public MeetingCategoryDto() {
    this.meetingTypes = new ArrayList<ParameterDto>();
  }
}
