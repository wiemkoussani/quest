package com.africinvest.migration.partitions.bloc118;

import com.africinvest.erp.domain.formBuilder.*;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.repository.formBuilder.*;
import com.africinvest.migration.SpringUtility;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;


public class V1_532_0__addStaticFiscalDataTabView extends BaseJavaMigration {

    private final CustomFormModuleRepository customFormModuleRepository = SpringUtility.getBean(CustomFormModuleRepository.class);
    private final CustomSectionRepository customSectionRepository = SpringUtility.getBean(CustomSectionRepository.class);
    private final CustomTabViewRepository customTabViewRepository = SpringUtility.getBean(CustomTabViewRepository.class);
    private final CustomFormRepository customFormRepository= SpringUtility.getBean(CustomFormRepository.class);
    private final CustomFieldSetRepository customFieldSetRepository= SpringUtility.getBean(CustomFieldSetRepository.class);


    @Transactional
    @Override
    // le tab view name pour les tab statique doit etre un key d'abordpour eviter la dup deuxiemeent pour la traducion
    public void migrate(Context context) throws Exception {

        CustomFormModule fundModule = customFormModuleRepository.findByModuleName(CustomFormModulesEnum.FUND);

        if (fundModule != null) {
            CustomSection fundProfileSection =
                    customSectionRepository.findByCustomFormModuleAndSectionName(fundModule, "FUND.FUND_ITEMS.PROFILE");
            if(fundProfileSection!=null)
            {
                CustomTabView fiscalDataTabView =customTabViewRepository.
                        findByCustomSectionAndTabViewNameAndIsDynamicTabViewFalse(fundProfileSection,"FUND.FISCAL_DATA_TAB");
                if(fiscalDataTabView==null)
                {
                    CustomForm customForm = new CustomForm(CustomFormModulesEnum.FUND);
                    customFormRepository.save(customForm);
                    fiscalDataTabView=new CustomTabView("FUND.FISCAL_DATA_TAB",
                            fundProfileSection.getCustomTabViews().size(),
                            "FUND.FISCAL_DATA_TAB",
                            true,
                            false,
                            false,
                            fundProfileSection,
                            customForm

                            );
                }
                if(fiscalDataTabView.getCustomForm()!=null && fiscalDataTabView.getCustomForm().getFieldSets() !=null)
                {
                    boolean containsFieldset=false;
                    for(CustomFieldset customFieldset : fiscalDataTabView.getCustomForm().getFieldSets())
                    {
                        if (customFieldset.isStaticFieldset() && customFieldset.getHtmlId().equals("Fund: Fiscal Data")) {
                            containsFieldset = true;
                            break;
                        }

                    }
                    if(!containsFieldset)
                    {
                        CustomFieldset fiscalDataFielSet =new CustomFieldset("Fund: Fiscal Data","Fiscal data",
                                fiscalDataTabView.getCustomForm().getFieldSets().size(),true,fiscalDataTabView.getCustomForm(),
                                false);
                        customFieldSetRepository.save(fiscalDataFielSet);
                    }


                }
                customTabViewRepository.save(fiscalDataTabView);
            }



        }


    }


}
