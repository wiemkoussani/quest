package com.africinvest.migration.partitions.bloc68;

import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

import static com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum.CONTACT_OWNER;

public class V1_336_0__removeContactOwnersDynamicLinksOfTypeContact extends BaseJavaMigration {

  private final Environment env = SpringUtility.getBean(Environment.class);

  private final DynamicLinkRepository dynamicLinkRepository = SpringUtility.getBean(
      DynamicLinkRepository.class
  );


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    Set<DynamicLink> dynamicLinkSet = dynamicLinkRepository.findAll().stream()
        .filter(dynamicLink -> dynamicLink.getEntityType().equals(AfricinvestEntityEnumType.CONTACT) &&
            dynamicLink.getLinkType().equals(CONTACT_OWNER.getLabelKey())).collect(Collectors.toSet());
    dynamicLinkRepository.deleteAll(dynamicLinkSet);
  }
}