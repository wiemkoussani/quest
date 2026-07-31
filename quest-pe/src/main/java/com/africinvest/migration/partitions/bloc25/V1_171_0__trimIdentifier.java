package com.africinvest.migration.partitions.bloc25;


import com.africinvest.erp.repository.deliverable.CrossFormulaRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;


public class V1_171_0__trimIdentifier extends BaseJavaMigration {

    private final CrossFormulaRepository crossFormulaRepository = SpringUtility.getBean(
            CrossFormulaRepository.class);

    @Override
    public void migrate(Context context) throws Exception {
        crossFormulaRepository.findAll().forEach(crossFormula ->crossFormula.setIdentifier(crossFormula.getIdentifier().trim()));

    }
}