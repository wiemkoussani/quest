package com.africinvest.erp.repository.shared.dynamicTable;

import com.africinvest.erp.domain.shared.DynamicTableDetails;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface DynamicTableColumnRepository extends JpaRepository<DynamicTableDetails, Long> {

    DynamicTableDetails findByDynamicTableEnumAndUserAndMainConfigTrue(
            ComponentIdentifierForVisibilityEnum dynamicTableEnum, AIUser aiUser);

    DynamicTableDetails findByDynamicTableEnumAndUserAndLabelAndMainConfigFalse(
            ComponentIdentifierForVisibilityEnum dynamicTableEnum, AIUser aiUser, String label);

    List<DynamicTableDetails> findByDynamicTableEnumAndUserAndMainConfigFalse(
            ComponentIdentifierForVisibilityEnum dynamicTableEnum, AIUser aiUser);


    List<DynamicTableDetails> findAllByLabelInAndDynamicTableEnum(Collection<String> labels,
                                                                  ComponentIdentifierForVisibilityEnum dynamicTableEnum);

    List<DynamicTableDetails> findAllByDynamicTableEnumAndMainConfigTrue(ComponentIdentifierForVisibilityEnum dynamicTableEnum);

    @Modifying
    @NativeQuery("DELETE FROM dynamic_table_details WHERE user_id= :userId")
    void deleteByUserId(@Param("userId") Long userId);

    @Modifying
    @NativeQuery("DELETE FROM dynamic_table_details__table_columns WHERE dynamic_table_details_Id IN (SELECT Id FROM dynamic_table_details WHERE user_id = :userId)")
    void deleteTableColumnsByUserId(@Param("userId") Long userId);
}
