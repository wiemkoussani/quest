package com.africinvest.erp.domain.relations;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.parameter.BidirectionalRelationParameter;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@NoArgsConstructor
public class BidirectionalRelation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(nullable = false)
  private BidirectionalRelationParameter relationType;

  @ManyToOne
  @JoinColumn(nullable = false)
  private AfricinvestEntitySummary relationOwner;

  @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
  private BidirectionalRelation opposite;

  private boolean originalLink;

  @Column(columnDefinition = "TEXT")
  private String description;

  public String getOwnerLink() {
    if (originalLink) {
      return relationType.getOriginalLink();
    } else {
      return relationType.getReverseLink();
    }
  }

}
