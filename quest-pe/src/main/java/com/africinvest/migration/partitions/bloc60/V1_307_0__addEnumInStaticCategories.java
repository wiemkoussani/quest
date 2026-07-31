package com.africinvest.migration.partitions.bloc60;

import com.africinvest.erp.domain.general.StaticCategory;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.repository.general.IStaticCategoryRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_307_0__addEnumInStaticCategories extends BaseJavaMigration {

  private final IStaticCategoryRepository staticCategoryRepository = SpringUtility.getBean(IStaticCategoryRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<StaticCategory> staticCategories = staticCategoryRepository.findAll();
    for (StaticCategory staticCategory : staticCategories) {
      String value = staticCategory.getValue();
      LinkTypeScopeEnum scope = Arrays.stream(LinkTypeScopeEnum.values()).filter(val -> val.getLabelKey().equals(value)).findFirst()
          .orElse(null);
      staticCategory.setStaticCategoryType(scope);
      Set<String> subStringCategories = staticCategory.getSubCategories();
      Set<LinkTypeEnum> subScopeCategories = Arrays.stream(LinkTypeEnum.values())
          .filter(val -> subStringCategories.contains(val.getLabelKey())).collect(Collectors.toSet());
      staticCategory.setStaticSubCategory(subScopeCategories);
      staticCategoryRepository.save(staticCategory);
    }
  }
}
