package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor

public class UserExtraDetails extends ExtraDetails implements Serializable {
  private Long image;
  private String position;
  private String email;


  public UserExtraDetails(AIUser user) {
    if (user != null) {
      this.image = user.getImage() != null ? user.getImage().getId() : null;
      this.position = user.getPosition() != null ? user.getPosition().getValue() : null;
      this.email = user.getEmail();
    }
  }
}
