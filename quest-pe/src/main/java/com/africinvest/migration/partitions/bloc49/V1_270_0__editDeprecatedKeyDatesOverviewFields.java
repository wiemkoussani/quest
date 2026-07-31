package com.africinvest.migration.partitions.bloc49;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.Arrays;
import java.util.List;

public class V1_270_0__editDeprecatedKeyDatesOverviewFields extends BaseJavaMigration {

    private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(OverviewFieldsRepository.class);

    @Override
    public void migrate(Context context) throws Exception {

        List<String> labelsToEdit = Arrays.asList("Investment date", "Incorporation date", "Year of identification");
        List<String> labelsToKeep = Arrays.asList("Investment Date", "Incorporation Date", "Year of Identification");

        List<OverviewFields> overviewFieldsToEdit = overviewFieldsRepository.findAllByLabelInAndHasMandatory(labelsToEdit);
        List<OverviewFields> overviewFieldsToKeep = overviewFieldsRepository.findAllByLabelInAndNoMandatory(labelsToKeep);

        MandatoryFieldsEnum  MandatoryFieldsEnum = overviewFieldsToEdit.stream().findFirst().get().getMandatoryFieldsEnum();

        overviewFieldsToEdit.forEach(ov -> ov.setMandatoryFieldsEnum(null));
        overviewFieldsToKeep.forEach(ov -> ov.setMandatoryFieldsEnum(MandatoryFieldsEnum));

        overviewFieldsRepository.saveAll(overviewFieldsToEdit);
        overviewFieldsRepository.saveAll(overviewFieldsToKeep);
    }
}
