package com.africinvest.erp.dto.audit;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomRevisionEntityDto {

  private int id;

  private AIUserDto user;

  private long timestamp;

  private Date revisionDate;
}
