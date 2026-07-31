package com.africinvest.erp.domain.complianceRule;

import com.africinvest.erp.domain.userManagement.AIUser;
import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Getter
@Setter
@Audited
public class ComplianceRule implements Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true)
  private String label;

  @Column
  private String description;
  @ManyToOne
  @NotAudited
  private ComplianceEntity scope;
  @ManyToOne
  private AIUser user;


  @OrderBy("sortRank")
  @OneToMany(mappedBy = "rule", cascade = CascadeType.REMOVE)
  @NotAudited
  private Set<ComplianceRuleOperand> operandsSet;

  @Column
  private boolean isSubRule;

}
