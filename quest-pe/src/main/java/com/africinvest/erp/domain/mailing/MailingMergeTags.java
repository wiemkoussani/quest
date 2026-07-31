package com.africinvest.erp.domain.mailing;

import com.africinvest.erp.enumerations.MailingTagsTypeEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MailingMergeTags {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column
  private String tagName;
  @Column
  private String tagValue;
  @Column
  private String tagReplacement;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private MailingTagsTypeEnum type;

  public MailingMergeTags(String tagName, String tagValue, MailingTagsTypeEnum type) {
    this.tagName = tagName;
    this.tagValue = tagValue;
    this.type = type;
  }
}
