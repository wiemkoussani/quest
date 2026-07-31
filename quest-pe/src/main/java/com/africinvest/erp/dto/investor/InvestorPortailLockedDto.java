package com.africinvest.erp.dto.investor;

import com.africinvest.erp.enumerations.PasswordStatusEnum;
import com.africinvest.erp.enumerations.UserAccountStatusEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorPortailLockedDto {

  private long id;
  private String firstName;
  private String lastName;
  private String userName;
  private String investor;
  private String email;
  private String login;
  private String name;
  private Date creationDate;
  private Date temporaryAccessStartDate;
  private Date temporaryAccessEndDate;
  private UserAccountStatusEnum accountStatus;
  private PasswordStatusEnum passwordStatus;
  private boolean temporaryAccess;
  private boolean enabled;
}
