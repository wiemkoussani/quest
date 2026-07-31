package com.africinvest.erp.domain.formBuilder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Audited
@Table(
    name = "CustomSection",
    uniqueConstraints = {@UniqueConstraint(columnNames = {"sectionName", "customFormModule_id"})})
public class CustomSection {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String sectionName;
  private String visibilityKey;
  private Boolean isEnabled;
  private Boolean isDynamicSection;
  private Boolean hasMultipleTabView;
  @Column
  private int sectionOrder;
  @ManyToOne
  private CustomFormModule customFormModule;
  @OneToMany(mappedBy = "customSection", cascade = CascadeType.ALL)
  @OrderBy("tabViewOrder ASC")
  private List<CustomTabView> customTabViews;
  private String icon;


  public CustomSection(String sectionName, String visibilityKey, Boolean isEnabled, Boolean isDynamicSection, Boolean hasMultipleTabView, int sectionOrder, CustomFormModule customFormModule, List<CustomTabView> customTabViews) {
    this.sectionName = sectionName;
    this.visibilityKey = visibilityKey;
    this.isEnabled = isEnabled;
    this.hasMultipleTabView = hasMultipleTabView;
    this.isDynamicSection = isDynamicSection;
    this.sectionOrder = sectionOrder;
    this.customFormModule = customFormModule;
    this.customTabViews = customTabViews != null ? new ArrayList<>(customTabViews) : new ArrayList<>();
  }
}
