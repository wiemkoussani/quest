package com.africinvest.erp.dto.relations;


import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class DynamicLinkParametersDto {

  private List<AfricinvestEntityEnumType> entityTypes;

  private List<String> relationTypes;

  private List<String> entityNames;
}
