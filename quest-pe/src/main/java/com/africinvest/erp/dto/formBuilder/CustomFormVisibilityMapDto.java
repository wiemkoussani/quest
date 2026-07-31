package com.africinvest.erp.dto.formBuilder;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CustomFormVisibilityMapDto {

  private Map<Long, Boolean> customFieldVisibilityMap = new HashMap<>();
  private Map<Long, Boolean> customFieldSetVisibilityMap = new HashMap<>();

}
