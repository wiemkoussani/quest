package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.task.MissionTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MissionTaskWrapper {
    private MissionTask missionTask;
    private AIUser concernedUser;

    public MissionTaskWrapper(MissionTask missionTask, AIUser concernedUser) {
        this.missionTask = missionTask;
        this.concernedUser = concernedUser;
    }

    public MissionTaskWrapper() {
    }
}
