package com.africinvest.erp.domain.mission;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.utils.annotations.RuleField;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Entity
@Getter
@Setter
public class RealOtherReservation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date startDate;
  @Column
  private Date endDate;
  @ManyToOne
  @RuleField(parameterTypes = {ParameterTypeEnum.PAYMENT_METHOD})
  private Parameter paymentMethod;


  @ManyToOne(targetEntity = Location.class)
  private Location place;

  @ManyToOne
  @RuleField(parameterTypes = {ParameterTypeEnum.OTHER_RESERVATION_TYPE})
  private Parameter type;

  @OneToMany(targetEntity = Document.class)
  private List<Document> bills;

}
