package com.africinvest.migration.partitions.bloc67;

import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_332_0__AddComplianceCompanyDeliverableAndApporpriateOpertaionsForAllStaticRoles extends BaseJavaMigration {

  private final OperationRepository operationRepository = SpringUtility.getBean(OperationRepository.class);
  private final RoleRepository roleRepository = SpringUtility.getBean(RoleRepository.class);

  private static final List<String> OPERATION_LIST = Arrays.asList(
      "addCapitalCall", "removeCapitalCall", "importCapitalCall", "exportCapitalCall",
      "showCompanyModule", "addCompany", "removeCompany", "exportCompanyToExcel",
      "importCompanyToExcel", "showModuleDeliverable", "addTask", "removeTask",
      "addMetrics", "removeMetrics", "exportMetrics", "importMetric",
      "manageConfiguration", "showCompliance", "addRule", "removeRule",
      "addComplianceAlert", "removeComplianceAlert", "manageAccessRights",
      "importFundCashflowToExcel"
  );

  @Override
  public void migrate(Context context) throws Exception {
    Map<String, Operation> operationMap = getExistingOperations();
    List<Operation> operationsToBeSaved = getOperationsToBeSaved(operationMap);
    List<Operation> savedOperations = (List<Operation>) operationRepository.saveAll(operationsToBeSaved);

    List<Role> roles = roleRepository.findAllActiveStaticRoles();
    if (roles.isEmpty()) {
      throw new RuntimeException("No active static roles found.");
    }

    for (Role role : roles) {
      role.getOperations().addAll(savedOperations);
      addValuationOperations(role);
    }

    roleRepository.saveAll(roles);
  }

  private Map<String, Operation> getExistingOperations() {
    List<Operation> existingOperations = operationRepository.findByOperationIn(OPERATION_LIST);
    return existingOperations.stream()
        .collect(Collectors.toMap(Operation::getOperation, Function.identity()));
  }

  private List<Operation> getOperationsToBeSaved(Map<String, Operation> operationMap) {
    List<Operation> operationsToBeSaved = new ArrayList<>();
    for (String op : OPERATION_LIST) {
      Operation existingOperation = operationMap.getOrDefault(op, new Operation());
      existingOperation.setOperation(op);
      operationsToBeSaved.add(existingOperation);
    }
    return operationsToBeSaved;
  }

  private void addValuationOperations(Role role) {
    Map<String, Operation> fundCashflowOperations = fetchFundCashflowOperations();
    if (fundCashflowOperations.size() != 4) {
      throw new RuntimeException("Required fundCashflow operations are missing.");
    }

    addOperationIfRoleHas(role, "addFundCashflow", "addPortfolioValuation");
    addOperationIfRoleHas(role, "removeFundCashflow", "removePortfolioValuation");
    addOperationIfRoleHas(role, "exportFundCashflowToExcel", "exportPortfolioValuationToExcel");
    addOperationIfRoleHas(role, "importFundCashflowToExcel", "importPortfolioValuationToExcel");
  }

  private Map<String, Operation> fetchFundCashflowOperations() {
    return operationRepository.findByOperationIn(Arrays.asList(
        "addFundCashflow", "removeFundCashflow", "exportFundCashflowToExcel", "importFundCashflowToExcel"
    )).stream().collect(Collectors.toMap(Operation::getOperation, Function.identity()));
  }

  private void addOperationIfRoleHas(Role role, String fundOperation, String valuationOperation) {
    Operation fundOp = operationRepository.findByOperation(fundOperation);
    if (fundOp != null && role.getOperations().contains(fundOp)) {
      Operation valOp = operationRepository.findByOperation(valuationOperation);
      if (valOp == null) {
        throw new RuntimeException(valuationOperation + " not found.");
      }
      role.getOperations().add(valOp);
    }
  }
}
