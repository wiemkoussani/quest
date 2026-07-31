package com.africinvest.migration.partitions.bloc62;

import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_310_0__FixDynmiclink extends BaseJavaMigration {

  private final DynamicLinkRepository dynamicLinkRepository = SpringUtility.getBean(DynamicLinkRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<DynamicLink> dynamicLinkList = dynamicLinkRepository.findAll();
    dynamicLinkList.forEach(dynamicLink -> {
      update(dynamicLink);
    });
    dynamicLinkRepository.saveAll(dynamicLinkList);
  }

  public void update(DynamicLink dynamicLink) {
    if (dynamicLink.getLinkType() != null) {
      dynamicLink.setLinkScopeType(Arrays.stream(LinkTypeScopeEnum.values())
          .filter(linkTypeScopeEnum -> linkTypeScopeEnum.getLabelKey().equals(dynamicLink.getLinkType()))
          .findFirst().orElse(null));
    }

    if (dynamicLink.getLinkSubType() != null) {
      dynamicLink.setLinkSubScopeType(Arrays.stream(LinkTypeEnum.values())
          .filter(linkTypeScopeEnum -> linkTypeScopeEnum.getLabelKey().equals(dynamicLink.getLinkSubType()))
          .findFirst().orElse(null));
    }

    if (dynamicLink.getLinkScopeType() == null) {
      LinkTypeEnum typeEnum = Arrays.stream(LinkTypeEnum.values())
          .filter(linkTypeScopeEnum -> linkTypeScopeEnum.getLabelKey().equals(dynamicLink.getLinkType()))
          .findFirst().orElse(null);
      if (typeEnum != null) {
        dynamicLink.setLinkScopeType(typeEnum.getParentLinkType());
        dynamicLink.setLinkSubScopeType(typeEnum);
      }
    }
  }
}
