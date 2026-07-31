package com.africinvest.migration.partitions.bloc114;

import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.domain.parameter.CashflowFields;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.financialInstrument.InstrumentInfoRepository;
import com.africinvest.erp.repository.parameter.CashflowFieldsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import jakarta.transaction.Transactional;
import java.util.List;

public class V1_516_0__addShortCodeToInstrumentsName extends BaseJavaMigration {

    private final InstrumentInfoRepository instrumentInfoRepository= SpringUtility.getBean( InstrumentInfoRepository.class);
    private final CompanyRepository companyRepository= SpringUtility.getBean( CompanyRepository.class);


    @Transactional
    @Override
    public void migrate(Context context) throws Exception {

        List<Long> companyIds=companyRepository.findAllIds();
        List<InstrumentInfo> instrumentInfoList = instrumentInfoRepository.findByCompanyIdIn(companyIds);
        instrumentInfoList.forEach(instrument -> {

            if(instrument.getShortCode() !=null && instrument.getShortCode()!=""){
                String baseShortCode=" _ "+instrument.getShortCode();
                if(!instrument.getName().endsWith(baseShortCode))
                {
                    String newName = instrument.getName()+baseShortCode;
                    instrument.setName(newName);
                }

            }



        });
        instrumentInfoRepository.saveAll(instrumentInfoList);

    }


}
