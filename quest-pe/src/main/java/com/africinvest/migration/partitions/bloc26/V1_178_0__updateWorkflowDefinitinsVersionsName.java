package com.africinvest.migration.partitions.bloc26;

import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.repository.workflow.CustomWorkflowRepository;
import com.africinvest.erp.repository.workflow.WorkflowDefinitionRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class V1_178_0__updateWorkflowDefinitinsVersionsName extends
    BaseJavaMigration {
  private final WorkflowDefinitionRepository workflowDefinitionRepository = SpringUtility.getBean(
      WorkflowDefinitionRepository.class);
  private final CustomWorkflowRepository customWorkflowRepository = SpringUtility.getBean(
      CustomWorkflowRepository.class);

  public static String extractVersionString(String inputString) {
    Pattern pattern = Pattern.compile("\\((\\d+)\\)");
    Matcher matcher = pattern.matcher(inputString);
    if (matcher.find()) {
      return matcher.group();
    } else {
      return null;
    }
  }

  @Override
  public void migrate(Context context) throws Exception {

    List<WorkflowDefinition> versions = (List<WorkflowDefinition>) workflowDefinitionRepository.findAll();

    versions.stream().map(version -> {
      if (version.getVersion() != null && !version.getVersion().isEmpty()) {
        String sufix = extractVersionString(version.getVersion());
        if (sufix != null)
          version.setVersion(version.getCustomWorkflow().getName() + " " + sufix);
        else
          version.setVersion(version.getCustomWorkflow().getName());

      }
      return version;
    }).toList();
    workflowDefinitionRepository.saveAll(versions);

  }

}
