package com.africinvest.migration.partitions.bloc33;

import com.africinvest.erp.domain.parameter.BidirectionalRelationParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.BidirectionalRelationParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_205_0__MigrateUnidirectionalRelationParametersToBidirectional extends
    BaseJavaMigration {


  private final ParameterRepository parameterRepository =
      SpringUtility.getBean(ParameterRepository.class);

  private final BidirectionalRelationParameterRepository bidirectionalRelationParameterRepository =
      SpringUtility.getBean(BidirectionalRelationParameterRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    List<Parameter> relationRoleParams = parameterRepository
        .findByType(ParameterTypeEnum.RELATION_ROLE);

    List<BidirectionalRelationParameter> bidirectionalRelationParameterList = new ArrayList<>();

    Integer sortRank = 0;
    for (Parameter relationRoleParam : relationRoleParams) {
      BidirectionalRelationParameter param = new BidirectionalRelationParameter();
      param.setValue(relationRoleParam.getValue() + " # " + relationRoleParam.getValue());
      param.setActive(relationRoleParam.isActive());
      param.setType(ParameterTypeEnum.BIDIRECTIONAL_RELATION);
      param.setSortRank(sortRank);
      param.setOriginalLink(relationRoleParam.getValue());
      param.setReverseLink(relationRoleParam.getValue());

      sortRank++;

      bidirectionalRelationParameterList.add(param);
    }

    bidirectionalRelationParameterRepository.saveAll(bidirectionalRelationParameterList);
  }

}
