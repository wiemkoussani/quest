package com.africinvest.erp.repository.complianceRule;

import com.africinvest.erp.domain.complianceRule.ComplianceEntity;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplianceEntityRepository extends JpaRepository<ComplianceEntity, Long> {

  List<ComplianceEntity> findByShowEntityTrue();

  ComplianceEntity findByClassPath(String classPath);

  @EntityGraph(attributePaths = {"complianceEntityFields.fieldOwner",
      "complianceEntityFields.fieldOperators"})
  @Query("select c from ComplianceEntity c")
  List<ComplianceEntity> findAllEager();


}