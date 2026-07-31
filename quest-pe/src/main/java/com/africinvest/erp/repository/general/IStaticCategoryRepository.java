package com.africinvest.erp.repository.general;

import com.africinvest.erp.domain.general.StaticCategory;

import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IStaticCategoryRepository extends JpaRepository<StaticCategory, Long> {

  Set<StaticCategory> findAllByValue(String value);
  List<StaticCategory> findAll();
}
