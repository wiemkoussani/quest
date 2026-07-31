package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
@Entity
@Getter
@Setter
public class MissionTask extends Task{
    @OneToOne
    private MissionRequest missionRequest;
    @OneToOne
    private Mission mission;
    @ManyToOne
    private AIUser concernedUser;
    @Column(name = "seen", columnDefinition = "boolean default false")
    private boolean seen = false;

    public MissionTask(MissionRequest missionRequest, AIUser concernedUser,Mission mission) {
        this.missionRequest = missionRequest;
        this.concernedUser = concernedUser;
        this.mission=mission;
    }

    public MissionTask() {
    }
}
