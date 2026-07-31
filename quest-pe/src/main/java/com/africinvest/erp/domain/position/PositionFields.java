package com.africinvest.erp.domain.position;

import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import com.africinvest.erp.enumerations.Cashflow.PositionTypeEnum;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class PositionFields {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @Column
  // Label key should not be modified as it directly references the Position attribute
  private String labelKey;

  @Column
  private String visibilityKey;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @OneToMany(mappedBy = "positionField", cascade = CascadeType.REMOVE, orphanRemoval = true)
  private List<CashflowPositionFieldsLink> positionLinks = new ArrayList<>();

  private Integer sortRank;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private PositionTypeEnum positionType;
}
