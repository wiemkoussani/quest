package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.enumerations.QuestAppTypeEnum;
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
public class EnvironmentFields {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "varchar(255)", unique = true)
  @Enumerated(EnumType.STRING)
  private QuestAppTypeEnum environment;

  public EnvironmentFields(QuestAppTypeEnum environment) {
    this.environment = environment;

  }

}
