package com.africinvest.erp.dto.document;

import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.dto.userManagement.RoleDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EdmCategoryDto {

  private Long id;

  private String name;

  private List<EdmCategoryDto> folders;

  private Boolean active;

  private Integer sortRank;

  private List<RoleDto> authorizedRoles;

  private List<AIUserDto> blackListUsers;

  private List<AIUserDto> whiteListUsers;

  private List<AIUserDto> authorizedUsers;

  public EdmCategoryDto() {
    folders = new ArrayList<EdmCategoryDto>();
  }

  @Deprecated
  public EdmCategory toFundDocumentFolder() {
    EdmCategory res = new EdmCategory();
    if (this.id != null) {
      res.setId(this.id);
    }
    if (this.name != null) {
      res.setName(this.name);
    }

    res.setFolders(new ArrayList<EdmCategory>());
    res.setSortRank(this.sortRank);
    return res;
  }

}
