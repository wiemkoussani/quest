package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
    uniqueConstraints = {
        @UniqueConstraint(
            name = "unique_entity_summary",
            columnNames = {"entitySummary"})
    })
public class SearchHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String entityName;

  @OneToOne
  @JoinColumn(name = "entitySummary")
  private AfricinvestEntitySummary entitySummary;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "deal_id")
  private Deal deal;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  private AIUser user;


  public SearchHistory(
      String entityName, AfricinvestEntitySummary entitySummary, Deal deal, AIUser user) {
    this.entityName = entityName;
    this.entitySummary = entitySummary;
    this.deal = deal;
    this.user = user;
  }
}
