package com.africinvest.erp.dto.mission;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TransportReservationFilterDto {
  List<Long> missionRequestId;
}
