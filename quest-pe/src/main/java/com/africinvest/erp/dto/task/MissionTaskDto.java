package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.task.MissionTask;
import com.africinvest.erp.dto.mission.MissionDto;
import com.africinvest.erp.dto.mission.MissionRequestDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.Commons.TaskBuilder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MissionTaskDto extends TaskDto implements TaskBuilder<MissionTask, MissionTaskDto> {

  private MissionRequestDto missionRequestDto;
  private MissionDto missionDto;

  private AIUserDto concernedUser;
}
