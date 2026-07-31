package com.africinvest.erp.dto.mission;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
@Getter
@Setter
public class OtherReservationDto {
    private Long id;
    private Date startDate ;
    private Date endDate ;
    private Location place;
    private Double budget;
    private Parameter type;
    private Currency currency;
    private Parameter status;
    public OtherReservationDto(){}
    public OtherReservationDto(Long id, Date startDate, Date endDate, Location place, Double budget, Parameter type, Currency currency) {
        this.id = id;
        this.startDate = startDate;
        this.endDate = endDate;
        this.place = place;
        this.budget = budget;
        this.type = type;
        this.currency = currency;
    }
}
