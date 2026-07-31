package com.africinvest.erp.converters.mappers.formBuilder;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.dto.formBuilder.CustomFieldValueDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mapper(config = GlobalMapperConfig.class, uses = {CustomFieldValueMapper.class})
public abstract class SubmittedFormMapper {

  @Autowired
  protected CustomFieldValueMapper fieldValueMapper;

  @Mapping(target = "submittedAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  public abstract SubmittedFormDto submittedFormToSubmittedFormDto(SubmittedForm submittedForm);

  @Mapping(target = "submittedAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "customFieldValues", ignore = true)
  public abstract SubmittedForm submittedFormDtoToSubmittedForm(SubmittedFormDto submittedFormDto);

  public SubmittedForm updateSubmittedFormValues(SubmittedForm formToUpdate, SubmittedFormDto dto) {
    //KEY: Field ID, VALUE: CustomFieldValue
    Map<Long, CustomFieldValueDto> valueMap = new HashMap<>();
    dto.getCustomFieldValues()
        .forEach(val -> valueMap.put(val.getId().getCustomFieldId(), val));
    //update existing values;
    if (formToUpdate != null) {
      for (CustomFieldValue val : formToUpdate.getCustomFieldValues()) {
        final CustomFieldValueDto foundVal = valueMap.get(val.getId().getCustomFieldId());
        if (foundVal != null) {
          val.setFieldValues(foundVal.getFieldValues());
          valueMap.remove(val.getId().getCustomFieldId());
        }
      }
    } else {
      formToUpdate = new SubmittedForm();
      Date newDate = new Date();
      formToUpdate.setSubmittedAt(newDate);
      formToUpdate.setUpdatedAt(newDate);
      if (valueMap.size() > 0) {
        List<CustomFieldValue> extraValues = valueMap
            .values()
            .stream()
            .map(val -> fieldValueMapper.customFieldValueDtoToCustomFieldValue(val)).toList();
        formToUpdate.getCustomFieldValues().addAll(extraValues);
      }
    }
    return formToUpdate;
  }
}
