package com.africinvest.erp.dto.committee;

import lombok.Getter;
import lombok.Setter;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class CommitteeMeetingGridModelDto {
    private String committeeType;
    private Date date;
    private List<String> deals;
    private String fund;
    private String deal;
    private String committeeLocation;
}