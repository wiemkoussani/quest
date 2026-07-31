package com.africinvest.erp.domain.mission;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.utils.annotations.RuleField;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Entity
@Getter
@Setter
public class TransportReservation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date departureDate;

  @ManyToOne(targetEntity = Location.class)
  private Location departurePoint;

  @ManyToOne(targetEntity = Location.class)
  private Location arrivalPoint;

  @Column
  private Double budget;

  @ManyToOne

  @RuleField(parameterTypes = {ParameterTypeEnum.TRANSPORT_RESERVATION_TYPE})
  private Parameter type;

  @ManyToOne
  @RuleField(parameterTypes = {ParameterTypeEnum.TIME_PREFERENCE})
  private Parameter timePreference;

  @ManyToOne
  @RuleField(parameterTypes = {ParameterTypeEnum.CLASS_PREFERENCE})
  private Parameter classPreference;

  @ManyToOne
  private Currency currency;
  @ManyToOne
  @RuleField(parameterTypes = {ParameterTypeEnum.MISSION_RESERVATION_STATUS})
  private Parameter status;

}
