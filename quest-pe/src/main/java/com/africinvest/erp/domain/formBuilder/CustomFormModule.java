package com.africinvest.erp.domain.formBuilder;

import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Audited
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomFormModule {

  @Enumerated(EnumType.STRING)
  @Column(unique = true)
  private CustomFormModulesEnum moduleName;

  private String visibilityKey;
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @OneToMany(mappedBy = "customFormModule", cascade = CascadeType.ALL)
  @OrderBy("sectionOrder ASC")
  private List<CustomSection> customSections;

  private String canonicalName;

  public CustomFormModule(CustomFormModulesEnum moduleName, String visibilityKey, List<CustomSection> customSections, String canonicalName) {
    this.moduleName = moduleName;
    this.customSections = customSections != null ? new ArrayList<>(customSections) : new ArrayList<>();
    this.visibilityKey = visibilityKey;
    this.canonicalName = canonicalName;
  }

}
