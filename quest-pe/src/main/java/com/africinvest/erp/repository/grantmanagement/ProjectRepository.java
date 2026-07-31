package com.africinvest.erp.repository.grantmanagement;

import com.africinvest.erp.domain.grantManagement.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

  List<Project> findAllByOrderByIdDesc();


  Page<Project> findAll(Specification spec, Pageable pageable);

  Long count(Specification spec);

  Optional<Project> findByDeclarationDepositCertificateNumber(String declarationDepositCertificationNumber);

  List<Project> findByPromoter_Id(Long promoterId);

  @Modifying
  @Query("delete from Project p where p.id = ?1")
  void delete(Long projectId);
}
