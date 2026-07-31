package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DeliverableTaskDetailsDto {

  private String status; // preSending, pending, finished

  private List<AIUserDto> responsibles = new ArrayList<>();

  private int companiesCount;

  private int templatesCount;

  private List<String> templates = new ArrayList<>();

  private List<String> identifiers = new ArrayList<>();

  private List<DeliverableTaskCompanyDetailsDto> companiesDetails = new ArrayList<>();

}
