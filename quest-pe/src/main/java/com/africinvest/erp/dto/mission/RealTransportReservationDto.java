package com.africinvest.erp.dto.mission;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.document.DocumentDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
@Getter
@Setter
public class RealTransportReservationDto {
    private Long id;
    private Date departureDate ;
    private Location departurePoint;
    private Location arrivalPoint;
    private Parameter type;
    private Parameter paymentMethod;
    private List<DocumentDto> bills;
}
