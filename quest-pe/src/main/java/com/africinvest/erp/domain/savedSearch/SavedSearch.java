package com.africinvest.erp.domain.savedSearch;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.SavedSearchTypeEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class SavedSearch {
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Id
  private Long Id;

  @Column(columnDefinition = "TEXT")
  private String savedSearchContent;

  private String savedSearchName;
  private String description;
  
  @Enumerated(EnumType.STRING)
  private SavedSearchTypeEnum savedSearchTypeEnum;

  @OneToOne private AIUser ofUser;

  public SavedSearch(
      String savedSearchContent, String savedSearchName, SavedSearchTypeEnum savedSearchTypeEnum) {
    this.savedSearchContent = savedSearchContent;
    this.savedSearchName = savedSearchName;
    this.savedSearchTypeEnum = savedSearchTypeEnum;
  }

  public SavedSearch(
      String savedSearchContent,
      String savedSearchName,
      String description,
      SavedSearchTypeEnum savedSearchTypeEnum,
      AIUser ofUser) {
    this.savedSearchContent = savedSearchContent;
    this.savedSearchName = savedSearchName;
    this.description=description;
    this.savedSearchTypeEnum = savedSearchTypeEnum;
    this.ofUser = ofUser;
  }
}
