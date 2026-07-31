package com.africinvest.erp.domain.questConfig;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ConfigJsonData {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String url;
  @Lob
  @Column(columnDefinition = "MEDIUMTEXT")
  private String json;
  private String rev;

  public ConfigJsonData(String url, String json, String rev) {
    this.url = url;
    this.json = json;
    this.rev = rev;
  }
}
