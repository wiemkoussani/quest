package com.africinvest.erp.domain.accessRights;


import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Set;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
public class SharingRule {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  private String description;

  @ManyToMany
  private Set<AIUser> userSet;

  @ManyToMany
  private Set<AfricinvestEntitySummary> entitySet;

  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "privilege_id")
  private Privilege privilege;

  @ManyToOne()
  @JoinColumn(name = "user_rule_id")
  private ComplianceRule userRule;

  @ManyToOne()
  @JoinColumn(name = "entity_rule_id")
  private ComplianceRule entityRule;

  @ManyToOne()
  @JoinColumn(name = "module_id")
  private Module module;

  @ManyToMany()
  private Set<Deal> dealSet;

  @Column
  private Boolean auditField = false;

}
