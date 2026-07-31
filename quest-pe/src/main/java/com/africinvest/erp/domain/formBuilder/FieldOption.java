package com.africinvest.erp.domain.formBuilder;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;


@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "field_option")
@Audited
public class FieldOption {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "TEXT")
  private String optionName;

  @Column
  private int optionOrder;

  @ManyToOne
  @JoinColumn(name = "parent_field_id", nullable = false)
  private CustomField parentField;

  @Column(columnDefinition = "TEXT")
  private String frenchOptionName;
}
