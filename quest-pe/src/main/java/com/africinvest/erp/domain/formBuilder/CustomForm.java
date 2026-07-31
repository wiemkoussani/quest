package com.africinvest.erp.domain.formBuilder;

import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Audited
@Getter
@Setter
public class CustomForm {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  private SubModuleScopeEnum entityScope; //TODO: to be removed

  @OneToMany(mappedBy = "customForm")
  @OrderBy("fieldsetOrder ASC")
  private List<CustomFieldset> fieldSets;

  @CreatedDate
  @Column(name = "created_at", nullable = false, updatable = false)
  private Date createdAt;

  @LastModifiedDate
  @Column(name = "updated_at")
  private Date updatedAt;

  @OneToOne(mappedBy = "customForm")
  private CustomTabView customTabView;

  @Enumerated(EnumType.STRING)
  private CustomFormModulesEnum parentModule;

  public CustomForm() {
    fieldSets = new ArrayList<>();
  }
  public CustomForm(CustomFormModulesEnum parentModule) {
    createdAt=new Date();
    fieldSets = new ArrayList<>();
    this.parentModule=parentModule;
  }

}
