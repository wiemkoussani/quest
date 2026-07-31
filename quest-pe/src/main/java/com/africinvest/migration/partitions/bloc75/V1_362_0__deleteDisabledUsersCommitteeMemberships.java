package com.africinvest.migration.partitions.bloc75;

import com.africinvest.erp.repository.committee.CommitteeUserMembershipRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;

public class V1_362_0__deleteDisabledUsersCommitteeMemberships extends BaseJavaMigration {

    private final CommitteeUserMembershipRepository committeeUserMembershipRepository = SpringUtility.getBean(CommitteeUserMembershipRepository.class);

    private final AIUserRepository aiUserRepository = SpringUtility.getBean(AIUserRepository.class);


    @Override
    public void migrate(Context context) throws Exception {

        List<Long> disabledUsers = aiUserRepository.findDisabledUsersIds();
        disabledUsers.forEach(
                userId->  committeeUserMembershipRepository.deleteByUser_Id(userId)
        );

    }



}
