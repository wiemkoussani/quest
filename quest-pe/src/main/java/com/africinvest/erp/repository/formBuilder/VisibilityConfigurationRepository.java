package com.africinvest.erp.repository.formBuilder;

import com.africinvest.erp.domain.formBuilder.VisibilityConfiguration;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VisibilityConfigurationRepository extends
    JpaRepository<VisibilityConfiguration, Long> {

  List<VisibilityConfiguration> findByVisibilityRuleId(Long ruleId);
}