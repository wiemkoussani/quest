package com.africinvest.integration.affinity;

import com.africinvest.erp.dto.userManagement.AIUserListViewDto;
import java.util.Date;

public class AffinityUserDto {

  private Long id;

  private Date creationDate;

  private AIUserListViewDto user;

  private boolean enabled = true;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Date getCreationDate() {
    return creationDate;
  }

  public void setCreationDate(Date creationDate) {
    this.creationDate = creationDate;
  }

  public AIUserListViewDto getUser() {
    return user;
  }

  public void setUser(AIUserListViewDto user) {
    this.user = user;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  AffinityUser toAffinityUser() {
    AffinityUser affinityUser = new AffinityUser();
    if (this.id != null) {
      affinityUser.setId(this.id);
    }
    if (creationDate != null) {
      affinityUser.setCreationDate(this.creationDate);
    }
    if (this.user != null) {
      affinityUser.setUser(this.user.toAIUser());
    }
    affinityUser.setEnabled(this.isEnabled());
    return affinityUser;
  }
}
