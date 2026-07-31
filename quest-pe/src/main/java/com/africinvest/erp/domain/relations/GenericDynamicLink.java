package com.africinvest.erp.domain.relations;

import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.SequenceGenerator;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Getter
@Setter
@Entity
@Audited
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public class GenericDynamicLink {

  @Id
  @GeneratedValue(generator = "GenericDynamicLinkSequence", strategy = GenerationType.TABLE)
  @SequenceGenerator(name = "GenericDynamicLinkSequence", allocationSize = 2)
  private Long id;

  private String entityName;

  private AfricinvestEntityEnumType entityType;

  private String description;

}
