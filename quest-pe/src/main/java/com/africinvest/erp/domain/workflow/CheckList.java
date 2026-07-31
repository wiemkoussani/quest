package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.enumerations.CheckListTypeEnum;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Audited
@Getter
@Setter
public class CheckList {

  @ManyToOne
  protected Deal deal;

  @Id
  @GeneratedValue(
      generator = "ChecklistSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "ChecklistSequence",
      allocationSize = 10
  )
  protected Long id;

  @OneToOne(mappedBy = "checkList")
  protected StatusModificationRequest request;

  @Enumerated
  protected CheckListTypeEnum type;
  
}
