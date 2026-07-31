package com.africinvest.erp.dto.ai.openAi;

import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SimplifiedCategory {

  public String name;
  public List<SimplifiedCategory> subcategories;
  public boolean checked;

  public SimplifiedCategory(String name, List<SimplifiedCategory> folders, boolean checked) {
    this.name = name;
    this.subcategories = folders;
    this.checked = checked;
  }

}

