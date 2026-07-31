package com.africinvest.erp.dto.mission;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
@Getter
@Setter

public class WorkDto {
    private Long id;
    private String label;
    private String description;
    private Date startDate ;
    private Date endDate ;
    private MissionDto missionDto;
}
