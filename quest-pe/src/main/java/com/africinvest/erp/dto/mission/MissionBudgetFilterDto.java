package com.africinvest.erp.dto.mission;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class MissionBudgetFilterDto {
  List<Long> missionIds = new ArrayList<>();
  List<Long> missionRequestIds = new ArrayList<>();
}
