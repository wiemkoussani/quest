package com.africinvest.erp.dto.mailing;

import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ContactMassMailDto implements MergeMailingTagReplacement {

  private Long id;

  private String firstName;

  private String lastName;

  private String email;

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    switch (mergeTag.getTagName()) {
      case "First Name":
        return firstName;
      case "Last Name":
        return lastName;
      case "Email":
        return email;
      default:
        return "";
    }
  }
}
