package com.africinvest.erp.repository.formBuilder;

import com.africinvest.erp.domain.formBuilder.CustomFieldset;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomFieldSetRepository extends JpaRepository<CustomFieldset, Long> {

  Optional<CustomFieldset> findFirstByHtmlId(String htmlId);
}
