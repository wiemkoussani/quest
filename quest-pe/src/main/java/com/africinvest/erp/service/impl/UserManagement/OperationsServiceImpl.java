package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.CommitteeOperationMapper;
import com.africinvest.erp.converters.mappers.OperationMapper;
import com.africinvest.erp.domain.committee.CommitteeOperation;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Operation;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.committee.CommitteeOperationDto;
import com.africinvest.erp.dto.userManagement.OperationDto;
import com.africinvest.erp.repository.committee.CommitteeOperationRepository;
import com.africinvest.erp.repository.userManagement.OperationRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.service.UserManagement.IOperationsService;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OperationsServiceImpl implements IOperationsService {

  private final CommitteeOperationRepository committeeOperationRepository;

  private final OperationRepository operationRepository;

  private final SessionBean sessionBean;

  private final OperationMapper operationMapper;

  private final CommitteeOperationMapper committeeOperationMapper;

  private final RoleRepository roleRepository;

  @Override
  public Map<String, CommitteeOperationDto> getCommitteeOperationsMap() {
    Map<String, CommitteeOperationDto> operationsMap = new HashMap<>();
    operationsMap.putAll(committeeOperationRepository.findAllByActiveTrue().stream().collect(
        Collectors.toMap(CommitteeOperation::getOperation,
            committeeOperationMapper::committeeOperationToCommitteeOperationDto)));
    return operationsMap;
  }

  @Override
  public List<CommitteeOperationDto> getCommitteeOperations() {
    List<CommitteeOperationDto> operations = new ArrayList<>();
    operations.addAll(committeeOperationRepository.findAllByActiveTrue().stream()
        .map(committeeOperationMapper::committeeOperationToCommitteeOperationDto)
        .collect(Collectors.toList()));
    return operations;
  }

  @Override
  public List<CommitteeOperationDto> getCurrentCommitteeOperations() {
    AIUser user = sessionBean.getUser();
    List<CommitteeOperationDto> userOperations = new ArrayList<>();
    for (Role role : user.getRoles()) {
      userOperations.addAll(role.getCommitteeOperations().stream()
          .map(committeeOperationMapper::committeeOperationToCommitteeOperationDto)
          .collect(Collectors.toList()));
    }
    return userOperations;
  }

  /**
   * return all operations
   */
  @Override
  public Map<String, OperationDto> getOperations() {
    Map<String, OperationDto> operationsMap = new HashMap<>();
    List<Operation> listOperations = operationRepository.findAll();
    for (Operation operation : listOperations) {
      operationsMap.put(operation.getOperation(),
          operationMapper.operationToOperationDto(operation));
    }
    return operationsMap;
  }

  @Transactional
  public void splitAddEditMigration(String oldOperation, String newOperation) {
    Operation editOperation = operationRepository.findByOperation(newOperation);
    if (editOperation == null) {
      List<Role> roles = roleRepository.findAllActiveStaticRoles();
      editOperation = new Operation(newOperation);
      editOperation = operationRepository.save(editOperation);
      for (Role role : roles) {
        Set<Operation> operations = role.getOperations();
        List<String> operationNames = operations.stream().map(Operation::getOperation).toList();
        boolean oldOperationFound = operationNames.contains(oldOperation);
        boolean newOperationFound = operationNames.contains(newOperation);
        if (oldOperationFound && !newOperationFound) {
          role.getOperations().add(editOperation);
          roleRepository.save(role);
        }
      }
    }
  }
}
