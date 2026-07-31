package com.africinvest.erp.domain.shared;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DynamicTableDetails {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long Id;

  private String label;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ComponentIdentifierForVisibilityEnum dynamicTableEnum;

  @OneToMany
  private List<TableColumn> tableColumns = new ArrayList<>();

  @ManyToOne
  private AIUser user;

  @Column(columnDefinition = "boolean default true")
  private boolean mainConfig = true;

  public DynamicTableDetails(
      ComponentIdentifierForVisibilityEnum dynamicTableEnum, List<TableColumn> tableColumns) {
    this.dynamicTableEnum = dynamicTableEnum;
    this.tableColumns = tableColumns;
  }

  public DynamicTableDetails() {
  }
}
