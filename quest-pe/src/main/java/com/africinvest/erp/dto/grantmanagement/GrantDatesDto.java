package com.africinvest.erp.dto.grantmanagement;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class GrantDatesDto {
  private List<Long> firstRequestInitiationDays = new ArrayList<>();
  private List<Long> secondRequestInitiationDays = new ArrayList<>();
  private List<Long> finishDays = new ArrayList<>();
}
