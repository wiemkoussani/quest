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
public class OtherReservation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date startDate;
  @Column
  private Date endDate;


  @ManyToOne(targetEntity = Location.class)
  private Location place;

  @Column
  private Double budget;

  @ManyToOne
  @RuleField(parameterTypes = {ParameterTypeEnum.OTHER_RESERVATION_TYPE})
  private Parameter type;


  @ManyToOne
  private Currency currency;

    /*@OneToOne(mappedBy = "oReservation")
    private Budget reservationBudget ;*/

  //private Boolean addBudget;
  @ManyToOne
  @RuleField(parameterTypes = {ParameterTypeEnum.MISSION_RESERVATION_STATUS})
  private Parameter status;
}
