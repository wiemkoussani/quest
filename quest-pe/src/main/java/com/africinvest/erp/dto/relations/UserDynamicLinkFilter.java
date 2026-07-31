package com.africinvest.erp.dto.relations;


import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDynamicLinkFilter {

  private List<String> entityTypes;

  private List<String> relationTypes;

  private List<String> entityNames;


}
