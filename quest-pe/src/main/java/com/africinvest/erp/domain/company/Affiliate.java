package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Affiliate {

  @Column
  private String activity;

  @ManyToMany
  @JoinTable(name = "AFFILIATES_BOARD_REPRESENTATIVES", joinColumns = @JoinColumn(name = "AFFILIATE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "REPRESENTATIVE_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> boardRepresentatives;

  @ManyToOne
  private Company company;

  @Column
  private Double hold;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private AfricinvestEntity name;

  public Affiliate() {
    this.boardRepresentatives = new ArrayList<AfricinvestEntity>();
  }

}
