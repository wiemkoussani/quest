package com.africinvest.erp.dto.mission;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
@Getter
@Setter
public class TransportReservationDto {
    private Long id;
    private Date departureDate ;
    private Location departurePoint;
    private Location arrivalPoint;
    private Double budget;
    private Parameter type;
    private Parameter timePreference;
    private Parameter classPreference;
    private Currency currency;
    private Parameter status;
    public TransportReservationDto() {

    }

    public TransportReservationDto(Long id, Date departureDate, Location departurePoint, Location arrivalPoint, Double budget, Parameter type, Parameter timePreference, Parameter classPreference, Currency currency) {
        this.id = id;
        this.departureDate = departureDate;
        this.departurePoint = departurePoint;
        this.arrivalPoint = arrivalPoint;
        this.budget = budget;
        this.type = type;
        this.timePreference = timePreference;
        this.classPreference = classPreference;
        this.currency = currency;
    }
}
