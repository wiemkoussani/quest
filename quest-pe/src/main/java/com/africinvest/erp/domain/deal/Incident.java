package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.parameter.Parameter;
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

@Entity
@Audited
@Getter
@Setter
public class Incident {

  @Column(columnDefinition = "TEXT")
  private String actionsTaken;

  @Column(columnDefinition = "TEXT")
  private String cause;

  @Column(columnDefinition = "TEXT")
  private String contextualInfos;

  @Column
  private Date date;

  @Column
  private Date time;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String personEnvolved;

  @ManyToOne(targetEntity = Parameter.class)
  private Parameter severity;

  @ManyToOne(targetEntity = Parameter.class)
  private Parameter type;

  @Column
  private Boolean workRelated;
}
