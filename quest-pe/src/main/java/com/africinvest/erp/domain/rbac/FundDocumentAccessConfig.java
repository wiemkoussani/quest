package com.africinvest.erp.domain.rbac;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import java.util.List;
import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class FundDocumentAccessConfig {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToMany
  private List<FundDocumentCategoryAccess> categories;

  @OneToOne
  private Fund fund;

  @OneToOne
  private Deal deal;

  @ManyToMany
  @JoinTable(name = "FUNDDOCUMENTACCESSCONFIG_RELATEDROLES", joinColumns = @JoinColumn(name = "FundDocumentAccessConfig_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "relatedRoles_id", referencedColumnName = "id"))
  private List<Role> relatedRoles;

  @ManyToMany
  @JoinTable(name = "FUNDDOCUMENTACCESSCONFIG_AUTHROLES", joinColumns = @JoinColumn(name = "FundDocumentAccessConfig_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "authRoles_id", referencedColumnName = "id"))
  private List<Role> authRoles;

  @ManyToMany
  @JoinTable(name = "FUNDDOCUMENTACCESSCONFIG_WHITELISTUSER", joinColumns = @JoinColumn(name = "FundDocumentAccessConfig_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "whiteList_id", referencedColumnName = "id"))
  private List<AIUser> whiteList;

  @ManyToMany
  @JoinTable(name = "FUNDDOCUMENTACCESSCONFIG_BLACKLISTUSER", joinColumns = @JoinColumn(name = "FundDocumentAccessConfig_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "blackList_id", referencedColumnName = "id"))
  private List<AIUser> blackList;

  private EdmCategoryDto convertToEdmCategoryDto(EdmCategory folder) {
    EdmCategoryDto folderDto = new EdmCategoryDto();
    folderDto.setId(folder.getId());
    folderDto.setName(folder.getName());
    folderDto.setActive(folder.getActive());
    folderDto.setSortRank(folder.getSortRank());
    return folderDto;
  }

  public void addRelatedRole(Role role) {
    this.relatedRoles.add(role);
  }

  public void addAuthorizedRole(Role role) {
    this.authRoles.add(role);
  }
}
