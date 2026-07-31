package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExitOutlookDto {

  private Boolean active;

  private CompanyNameDto company;

  private Date startProcessDate;

  private String done;

  private String expectedExitQuarter;

  private ParameterDto expectedExitOne;

  private ParameterDto expectedExitTwo;

  private String expectedExitThree;

  private List<ParameterDto> expectedExitsOne = new ArrayList<>();

  private List<ParameterDto> expectedExitsTwo = new ArrayList<>();

  private Long id;

  private List<TodoItemDto> nextStep = new ArrayList<TodoItemDto>();

  private String potential;

  private Integer year;

  private List<ExpectedExitOutlookDto> expectedExitOutlookList = new ArrayList<>();

  private SubmittedFormDto submittedCustomFields;

  public ExitOutlookDto() {
    this.nextStep = new ArrayList<TodoItemDto>();
  }
}
