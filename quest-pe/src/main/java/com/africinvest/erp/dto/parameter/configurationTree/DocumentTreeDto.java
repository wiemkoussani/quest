package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.document.EdmCategoryDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DocumentTreeDto {

  private ArrayList<EdmCategoryDto> documentsCategorie;
}
