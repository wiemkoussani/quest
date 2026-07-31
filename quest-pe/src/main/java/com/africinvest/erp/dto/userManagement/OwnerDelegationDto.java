package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.enumerations.EntityTypeEnum;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OwnerDelegationDto {

  private Long originalOwnerId;

  private AIUserDto delegate;

  private EntityTypeEnum entityType;

  private Set<Long> entitiesIds;

}