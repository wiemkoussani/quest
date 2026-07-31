package com.africinvest.erp.domain.investor;

import com.africinvest.erp.converters.mappers.InvestorVehicleMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.utils.annotations.EntityConverter;
import com.africinvest.utils.annotations.FollowsRule;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import java.util.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@RuleEntity(getInheritingFields = true, converter = @EntityConverter(converterClass = InvestorVehicleMapper.class, converterFunctionName = "investorVehicleToInvestorVehicleGridDto"))
public class InvestorVehicle extends Investor implements OwnedEntity {

  @Column
  private Date creationDate;

  @RuleField
  @ManyToOne(fetch = FetchType.LAZY)
  private Investor parentInvestor;

  @Column
  private String name;

  @ManyToOne
  private Parameter type;


  @RuleField
  @FollowsRule
  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "INVESTOR_VEHICLE_OWNERS", joinColumns = @JoinColumn(name = "INVESTOR_VEHICLE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "OWNER_ID", referencedColumnName = "id"))
  private List<AIUser> owners;

  public InvestorVehicle() {
    super();
    owners = new ArrayList<>();
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    Set<AfricinvestEntity> owners = new HashSet<>();
    if (this.owners != null) {
      owners.addAll(this.owners);
    }
    return owners;
  }
}
