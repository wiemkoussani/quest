package com.africinvest.migration.partitions.bloc46;

import com.africinvest.erp.domain.general.StaticCategory;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.general.IStaticCategoryRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

public class V1_258_0__UpdateContactStaticCategoriesValues extends BaseJavaMigration {

    private final ContactRepository contactRepository = SpringUtility.getBean(
            ContactRepository.class);
    private final IStaticCategoryRepository iStaticCategoryRepository = SpringUtility.getBean(
            IStaticCategoryRepository.class);

    @Override
    @Transactional
    public void migrate(Context context) throws Exception {

        List<StaticCategory> staticCategories = iStaticCategoryRepository.findAll();

        for (StaticCategory staticCategory : staticCategories) {
            Set<String> subCategories = staticCategory.getSubCategories();
            if (!subCategories.isEmpty() && subCategories.contains(LinkTypeEnum.AC_COMPOSITION.getLabelKey())
                    && subCategories.contains("Advisory Committee")) {
                subCategories.remove("Advisory Committee");
            } else if (!subCategories.isEmpty() && !subCategories.contains(LinkTypeEnum.AC_COMPOSITION.getLabelKey()) &&
                    subCategories.contains("Advisory Committee")) {
                subCategories.remove("Advisory Committee");
                subCategories.add(LinkTypeEnum.AC_COMPOSITION.getLabelKey());
            }

            if (!subCategories.isEmpty() && subCategories.contains(LinkTypeEnum.IC_COMPOSITION.getLabelKey())
                    && subCategories.contains("Investment Committee")) {
                subCategories.remove("Investment Committee");
            } else if (!subCategories.isEmpty() && !subCategories.contains(LinkTypeEnum.IC_COMPOSITION.getLabelKey()) &&
                    subCategories.contains("Investment Committee")) {
                subCategories.remove("Investment Committee");
                subCategories.add(LinkTypeEnum.IC_COMPOSITION.getLabelKey());
            }
        }
    }
}
