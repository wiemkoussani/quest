package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.task.DeliverableTaskInstance;
import com.africinvest.erp.domain.userManagement.AIUser;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter

public class TaskInstanceValidationFactoryWrapper {
    private  AIUser concernedUser;

    private  List<Parameter> categoriesToValidate;

    private  DeliverableTaskInstance taskInstance;

    public TaskInstanceValidationFactoryWrapper(AIUser concernedUser, List<Parameter> categoriesToValidate, DeliverableTaskInstance taskInstance) {
        this.concernedUser = concernedUser;
        this.categoriesToValidate = categoriesToValidate;
        this.taskInstance = taskInstance;
    }
}
