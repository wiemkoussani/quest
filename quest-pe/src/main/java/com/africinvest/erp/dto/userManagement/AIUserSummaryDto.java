package com.africinvest.erp.dto.userManagement;


import com.africinvest.erp.dto.document.DocumentDto;
import lombok.Data;

@Data
public class AIUserSummaryDto {

  private String firstName;

  private Long id;

  private String lastName;

  private DocumentDto image;

}
