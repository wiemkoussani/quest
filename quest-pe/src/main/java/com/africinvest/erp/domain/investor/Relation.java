package com.africinvest.erp.domain.investor;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import java.io.Serializable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@Deprecated
public class Relation implements Serializable {

  @Column(columnDefinition = "TEXT")
  private String description;

  @ManyToOne(targetEntity = Fund.class)
  private Fund fund;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private AfricinvestEntity name;

  @ManyToOne
  private Parameter role;

  @ManyToOne
  private AfricinvestEntity relationOwner;

  @ManyToOne
  private Parameter type;

  public Relation() {
    super();
    // TODO Auto-generated constructor stub
  }

  public Relation(AfricinvestEntity name) {
    super();
    this.name = name;
  }

  /***
   * ON_HOLD Code
   *
   * @Override public boolean equals(Object arg0) {
   *
   *           if (!(arg0 instanceof Relation)) return false; else { Relation
   *           relation = (Relation) arg0; if
   *           (relation.getName().getId().equals(this.name.getId()) &&
   *           relation.getRelationOwner().getId()
   *           .equals(this.relationOwner.getId())) return true; else return
   *           false; } }
   ***/

}
