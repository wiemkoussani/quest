package com.africinvest.migration.partitions.bloc10_2;

import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.formBuilder.SingularValue;
import com.africinvest.erp.dto.formBuilder.SingularValueDto;
import com.africinvest.erp.enumerations.CustomFieldTypeEnum;
import com.africinvest.erp.repository.formBuilder.CustomFieldValueRepository;
import com.africinvest.migration.SpringUtility;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_110_0__migrateValuesFromDeprecatedPropertyInCustomFieldValue extends
    BaseJavaMigration {

  private final CustomFieldValueRepository fieldValueRepository = SpringUtility.getBean(
      CustomFieldValueRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<CustomFieldValue> fieldValuesEntities = fieldValueRepository.findAll();

    for (CustomFieldValue valueEntity : fieldValuesEntities) {
      List<String> fieldValues = valueEntity.getFieldValues();
      if (valueEntity.getCustomField().getFieldType() == CustomFieldTypeEnum.data_table) {
        for (String fieldValue : fieldValues) {
          /*  OLD JSON DATA FORMAT FOR DATA TABLE WITH 2 COLUMNS:
           [
            {"col_id1": ["value1_1_R1","value1_2_R1"],{"col_id2": ["value2_1_R1"]}, //ROW1
            {"col_id1": ["value1_1_R2","value1_2_R2"],{"col_id2": ["value2_1_R2"]}  //ROW2
           ]
           */
          /*  NEW JSON DATA FORMAT FOR DATA TABLE WITH 2 COLUMNS:
           [
            {"col_id1": [{"value":"value1_1_R1"},{"value":"value1_2_R1"}],{"col_id2": [{"value":"value2_1_R1"}]}, //ROW1
            {"col_id1": [{"value":"value1_1_R1"},{"value":"value1_2_R1"}],{"col_id2": [{"value":"value2_1_R1"}]}  //ROW2
           ]
           */
          try {
            //CONVERT THE OLD JSON REPRESENTATION OF THE DATA TABLE TO A LIST OF MAPS.
            ObjectMapper objectMapper = new ObjectMapper();
            List<Map<String, List<String>>> tableJSON = objectMapper
                .readValue(fieldValue, new TypeReference<>() {
                });

            //CONVERT List<Map<String, List<String>>> TO List<Map<String, List<SingularValueDto>>>
            //TO CREATE A JSON THAT REPRESENTS NEW JSON FORMAT.
            List<Map<String, List<SingularValueDto>>> customTableRows = new ArrayList<>();
            for (Map<String, List<String>> dataTableRow : tableJSON) {
              Map<String, List<SingularValueDto>> customRow = new HashMap<>();
              for (String key : dataTableRow.keySet()) {
                List<String> values = dataTableRow.get(key);
                List<SingularValueDto> singularValueDtos = new ArrayList<>();
                for (String value : values) {
                  SingularValueDto singularValueDto = new SingularValueDto();
                  singularValueDto.setId(null);
                  singularValueDto.setValue(value);
                  singularValueDtos.add(singularValueDto);
                }
                customRow.put(key, singularValueDtos);
              }
              customTableRows.add(customRow);
            }

            //GET THE NEW JSON FORMAT FOR DATA TABLE
            String newTableJSON = objectMapper.writeValueAsString(customTableRows);

            //SET THE VALUE TO THAT JSON
            SingularValue singularValue = new SingularValue();
            singularValue.setValue(newTableJSON);
            valueEntity.getValues().add(singularValue);
          } catch (Exception ignored) {
          }
        }
      } else {
        for (String fieldValue : fieldValues) {
          SingularValue singularValue = new SingularValue();
          singularValue.setValue(fieldValue);
          valueEntity.getValues().add(singularValue);
        }
      }
    }
  }
}
