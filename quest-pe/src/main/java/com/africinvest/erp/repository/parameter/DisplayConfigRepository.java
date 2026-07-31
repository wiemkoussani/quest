package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.DisplayConfig;
import java.util.Optional;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DisplayConfigRepository extends CrudRepository<DisplayConfig, Long> {

  @NativeQuery("select * from display_config limit 1")
  Optional<DisplayConfig> findOne();
}

