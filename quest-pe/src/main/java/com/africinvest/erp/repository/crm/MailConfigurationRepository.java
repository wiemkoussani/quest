package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.crm.MailConfiguration;
import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MailConfigurationRepository extends CrudRepository<MailConfiguration, Integer>,
    JpaSpecificationExecutor<MailConfiguration> {


  public MailConfiguration findByDomain(String domain);

  public List<MailConfiguration> findAll();

  @Query("select m from MailConfiguration m where m.defaultConfig = true")
  public MailConfiguration findByDefaultConfigIsTrue();

  @NativeQuery("SELECT * FROM mail_configuration ORDER BY id ASC LIMIT 1")
  MailConfiguration findFirstMailConfigurationById();

  @Query("select m from MailConfiguration m where m.id = ?1")
  MailConfiguration findById(Long id);

  @NativeQuery("SELECT * FROM mail_configuration WHERE id != :id ORDER BY id ASC LIMIT 1")
  MailConfiguration findNextMailConfiguration(@Param("id") Long id);
}
