package com.africinvest.erp.dto.mission;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class MissionDto {

    private Long id;
    private String label;

    private Date startDate;

    private Date endDate;

    private Location departure;

    private Location destination;

    private List<Location> placesToVisit;

    private String description;
    private String objective;
    private String feedback;
    private AIUserDto validator;

    private List<TransportReservationDto> transportReservations = new ArrayList<TransportReservationDto>();
    private List<OtherReservationDto> otherReservations = new ArrayList<OtherReservationDto>() ;
    private List<DocumentDto> justifications= new ArrayList<DocumentDto>();
    private List<DocumentDto> documents = new ArrayList<DocumentDto>();
    private List<BudgetDto> budget= new ArrayList<BudgetDto>();
    private List<RealTransportReservationDto> realTransportReservation=new ArrayList<RealTransportReservationDto>();
    private List<RealOtherReservationDto> realOtherReservation=new ArrayList<RealOtherReservationDto>();
    private List<ExpenseDto> expensesDto=new ArrayList<ExpenseDto>();
    private List<MissionAdvanceDto> missionAdvances;
    private List<ActivityDto> activities = new ArrayList<ActivityDto>();
    public MissionDto() {
        this.documents=new ArrayList<DocumentDto>();
    }

}
