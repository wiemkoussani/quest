package com.africinvest.erp.repository.formBuilder;

import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubmittedFormRepository extends JpaRepository<SubmittedForm, Long> {

  @Query("SELECT s.submittedForm FROM Stakeholder s " +
      "WHERE s.deal.id IN :dealIds " +
      "AND s.submittedForm IS NOT NULL")
  List<SubmittedForm> findByDealIds(@Param("dealIds") List<Long> dealIds);


  @Query("SELECT d.submittedForm FROM Deal d " +
      "WHERE d.id IN :dealIds " +
      "AND d.submittedForm IS NOT NULL")
  List<SubmittedForm> findSubmittedFormByDealIds(@Param("dealIds") List<Long> dealIds);



  @Query("SELECT DISTINCT sh.submittedForm FROM Shareholding sh " +
      "JOIN sh.company c " +
      "JOIN c.deals d " +
      "WHERE d.id IN :dealIds AND sh.submittedForm IS NOT NULL")
  List<SubmittedForm> findShareholdingSubmittedFormByDealIds(@Param("dealIds") List<Long> dealIds);

  @Query("SELECT DISTINCT f.submittedForm FROM FicheESG f " +
      "JOIN f.company c " +
      "JOIN c.deals d " +
      "WHERE d.id IN :dealIds AND f.submittedForm IS NOT NULL")
  List<SubmittedForm> findFicheEsgSubmittedFormByDealIds(@Param("dealIds") List<Long> dealIds);

  @NativeQuery("SELECT sf.* FROM submitted_form sf, deal d "
      + " WHERE d.id IN ?1 AND sf.id = d.customKeyFigures_id "
      + " UNION "
      + " SELECT sf.* FROM submitted_form sf, deal d "
      + " WHERE d.id IN ?1 AND sf.id = d.customValuationAtEntry_id "
      + " UNION "
      + " SELECT sf.* FROM submitted_form sf, deal d "
      + " WHERE d.id IN ?1 AND sf.id = d.customDealInfo_id "
      + " UNION "
      + " SELECT sf.* FROM submitted_form sf, deal d "
      + " WHERE d.id IN ?1 AND sf.id = d.submittedForm_id")
  List<SubmittedForm> findAllDealProfilesSubmittedFormsByDealsIds(@Param("dealIds") List<Long> dealIds);
}
