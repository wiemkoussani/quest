package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
public class AIUserDto {

  private boolean backOffice;

  private String email;

  private String firstName;

  private Long id;

  private String lastName;

  private ParameterDto position;

  private String name;

  private String login;

  private DocumentDto image;

  public AIUserDto() {
    super();
  }

  public AIUserDto(AIUser aiUser) {
    super();
    this.id = aiUser.getId();
    this.firstName = aiUser.getFirstName();
    this.lastName = aiUser.getLastName();
    this.email = aiUser.getEmail();
    this.login = aiUser.getLogin();
  }

  public String getFullName() {
    return getFirstName() + " " + getLastName();
  }

  @Deprecated
  public AIUser convertToAIUser() {
    AIUser aiUser = new AIUser();
    // aiUser.setId(id);
    aiUser.setFirstName(firstName);
    // aiUser.setEmail(email);
    return aiUser;
  }

  @Deprecated
  public AIUser toAIUser() {
    AIUser user = new AIUser();
    user.setId(id);
    user.setFirstName(firstName);
    user.setLastName(lastName);
    return user;
  }

  @Override
  public boolean equals(Object obj) {
    if (obj instanceof AIUserDto dto) {
      return (this.id.equals(dto.getId()));
    }
    return false;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getUsername() {
    return this.login;
  }
}
