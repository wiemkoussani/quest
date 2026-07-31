package com.africinvest.erp.domain.parameter;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class EdmCategory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String name;

  @OneToMany(cascade = CascadeType.ALL, targetEntity = EdmCategory.class, mappedBy = "parentFolder")
  private List<EdmCategory> folders = new ArrayList<>();

  @ManyToOne
  private EdmCategory parentFolder;

  @Column(name = "active", columnDefinition = "boolean default true")
  private Boolean active;

  @Column
  private Integer sortRank;
}
