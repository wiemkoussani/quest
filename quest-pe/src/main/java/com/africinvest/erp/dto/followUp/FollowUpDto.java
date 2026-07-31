package com.africinvest.erp.dto.followUp;

import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.parameter.SynonymParameterDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FollowUpDto {

  private Long id;

  private ActivityDto activity;

  private Set<AfricinvestEntityDto> relatedTo;

  private String name;

  private String description;

  private Date dueDate;

  private SynonymParameterDto status;

  private Set<AIUserDto> responsibles;
  private List<DocumentDto> documents;


  private boolean generateTask = false;

}
