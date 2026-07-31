package com.africinvest.erp.domain.formBuilder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Audited
@Table(
    name = "CustomTabView",
    uniqueConstraints = {@UniqueConstraint(columnNames = {"tabViewName", "customSection_id"})})
public class CustomTabView {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String tabViewName;

  @Column
  private int tabViewOrder;
  private String visibilityKey;
  private Boolean isEnabled;
  private Boolean invisible;
  private Boolean isDynamicTabView;
  @OneToOne
  private CustomForm customForm;
  @ManyToOne
  private CustomSection customSection;

  public CustomTabView(String tabViewName, int tabViewOrder, String visibilityKey, Boolean isEnabled, Boolean invisible, Boolean isDynamicTabView, CustomSection customSection, CustomForm customForm) {
    this.tabViewName = tabViewName;
    this.tabViewOrder = tabViewOrder;
    this.visibilityKey = visibilityKey;
    this.isEnabled = isEnabled;
    this.invisible = invisible;
    this.isDynamicTabView = isDynamicTabView;
    this.customSection = customSection;
    this.customForm = customForm;
  }
}
