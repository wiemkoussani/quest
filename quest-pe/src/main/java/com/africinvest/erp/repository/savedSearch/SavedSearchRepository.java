package com.africinvest.erp.repository.savedSearch;

import com.africinvest.erp.domain.savedSearch.SavedSearch;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.SavedSearchTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface SavedSearchRepository extends JpaRepository<SavedSearch, Long> {

    List<SavedSearch> findBySavedSearchTypeEnumAndOfUser(
            SavedSearchTypeEnum savedSearchTypeEnum, AIUser user);

    List<SavedSearch> findBySavedSearchTypeEnumAndSavedSearchNameIn(
            SavedSearchTypeEnum savedSearchTypeEnum, Collection<String> savedSearchNames);

    SavedSearch findBySavedSearchNameAndSavedSearchTypeEnum(
            String savedSearchName, SavedSearchTypeEnum savedSearchTypeEnum);

    void deleteAllBySavedSearchNameIn(Collection<String> savedSearchNames);

    @Modifying
    @Query("DELETE FROM SavedSearch s WHERE s.ofUser = :user")
    void deleteByOfUser(@Param("user") AIUser user);
}
