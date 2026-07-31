package com.africinvest.migration.partitions.bloc108;

import com.africinvest.erp.domain.fund.CashflowFieldValues;
import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.domain.position.Position;
import com.africinvest.erp.domain.position.PositionFieldValues;
import com.africinvest.erp.domain.position.PositionFields;
import com.africinvest.erp.repository.position.PositionFieldsRepository;
import com.africinvest.erp.repository.position.PositionRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class V1_494_0__addPositionFieldValues extends BaseJavaMigration {

    private final PositionRepository positionRepository= SpringUtility.getBean(PositionRepository.class);
    private  final PositionFieldsRepository positionFieldsRepository= SpringUtility.getBean(PositionFieldsRepository.class);
    List<String> positionFieldsToIgnore=List.of("id","positionFieldValues","fundCashflow","lastModification");


    @Transactional
    @Override
    public void migrate(Context context) throws Exception {

        List<Position> positionsList = positionRepository.findAll();
        positionsList.forEach(position -> {
            List<PositionFieldValues> positionFieldValues=position.getPositionFieldValues();
            Set<String> existingFieldLabels = new HashSet<>() ;
            for(PositionFieldValues fieldValues : positionFieldValues){
                existingFieldLabels.add(fieldValues.getPositionField().getLabel());
            }
            for (Field field : Position.class.getDeclaredFields()) {
                field.setAccessible(true);
                try {
                    String fieldName = field.getName();
                    if(!positionFieldsToIgnore.contains(fieldName)){
                        String positionFieldLabel= getLabelFromFieldName(fieldName);
                        Optional<PositionFields>  positionFields = positionFieldsRepository.findByLabel(positionFieldLabel);
                        if(positionFields.isPresent()){
                            boolean valueAlreadyExists = existingFieldLabels.contains(positionFields.get().getLabel());

                            if(!valueAlreadyExists){
                                PositionFieldValues fieldValues = new PositionFieldValues();
                                fieldValues.setPositionField(positionFields.get());
                                Object value = field.get(position);
                                if(value instanceof MultiCurrencyAmount amount)
                                {
                                    fieldValues.setAmountValue(amount);
                                }
                                else
                                {
                                    fieldValues.setQuantityValue((Double) value);
                                }

                                positionFieldValues.add(fieldValues);

                            }


                        }


                    }



                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }


        });
        positionRepository.saveAll(positionsList);

    }

    public String getLabelFromFieldName(String fieldName) {
        if (fieldName == null || fieldName.isEmpty()) {
            return fieldName;
        }

        String withSpaces = fieldName.replaceAll("([a-z])([A-Z])", "$1 $2");
        return withSpaces.substring(0, 1).toUpperCase() + withSpaces.substring(1);
    }
}
