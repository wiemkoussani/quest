package com.africinvest.erp.domain.accessRights;

import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
public class Privilege {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Long level;

  @ElementCollection
  @Enumerated(EnumType.STRING)
  @Column
  @Deprecated
  private Set<AccessRightsStaticSectionEnum> viewSet = new HashSet<>();

  @ElementCollection
  @Enumerated(EnumType.STRING)
  @Column
  @Deprecated
  private Set<AccessRightsStaticSectionEnum> editSet = new HashSet<>();


  @ManyToMany()
  @JoinTable(
      name = "privilege_submodule_view",
      joinColumns = @JoinColumn(name = "privilege_id"),
      inverseJoinColumns = @JoinColumn(name = "submodule_id")
  )
  private Set<AccessRightsSection> viewSections = new HashSet<>();

  @ManyToMany()
  @JoinTable(
      name = "privilege_submodule_edit",
      joinColumns = @JoinColumn(name = "privilege_id"),
      inverseJoinColumns = @JoinColumn(name = "submodule_id")
  )
  private Set<AccessRightsSection> editSections = new HashSet<>();

}
