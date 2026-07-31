package com.africinvest.erp.repository.formBuilder;

import com.africinvest.erp.domain.formBuilder.CustomSection;
import com.africinvest.erp.domain.formBuilder.CustomTabView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomTabViewRepository extends JpaRepository<CustomTabView, Long> {
    @Query("select ctv from CustomTabView ctv where ctv.customSection.sectionName = ?1 and ctv.invisible = false")
    Optional<CustomTabView> findBySectionName(String sectionName);
    CustomTabView findByCustomSectionAndTabViewNameAndIsDynamicTabViewFalse(CustomSection customSection,String tabViewName);

}
