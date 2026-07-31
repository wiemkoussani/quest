package com.africinvest.migration.partitions.bloc33;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_204_0__addUserPositions extends
    BaseJavaMigration {

  private final ParameterRepository parameterRepository =
      SpringUtility.getBean(ParameterRepository.class);

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    Parameter analyst, associate, dealManager;
    analyst = createPositionParameter("Analysts");
    associate = createPositionParameter("Associates");
    dealManager = createPositionParameter("Deal Managers");
    dealManager.setSortRank(3);
    associate.setSortRank(4);
    analyst.setSortRank(5);
    saveNewPosition(dealManager);
    saveNewPosition(associate);
    saveNewPosition(analyst);
  }

  void saveNewPosition(Parameter position) {
    Parameter parameter = parameterRepository.findByTypeAndValue(position.getType(),
        position.getValue());
    if (parameter == null) {
      parameterRepository.save(position);
    }
  }

  Parameter createPositionParameter(String name) {
    Parameter position = new Parameter();
    position.setType(ParameterTypeEnum.USER_POSITION);
    position.setActive(true);
    position.setValue(name);
    return position;
  }


}