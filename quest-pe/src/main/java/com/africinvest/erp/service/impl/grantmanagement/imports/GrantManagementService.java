package com.africinvest.erp.service.impl.grantmanagement.imports;


import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.grantManagement.FolderAccessAttempt;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.dto.grantmanagement.GrantRelatedEntities;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.enumerations.grantmanagement.UnlockRequestStatusEnum;
import com.africinvest.erp.exception.GrantManagement.*;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.grantmanagement.*;
import com.africinvest.erp.service.impl.grantmanagement.GrantRelatedEntitiesExtractor;
import com.africinvest.erp.service.impl.grantmanagement.process.GrantProcessLauncher;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GrantManagementService {

  private static final String PREFIX_DECISION_FOLDER_NAME = "D-";
  private static final String PREFIX_FIRST_UNLOCK_REQUEST_FOLDER_NAME = "UR1-";
  private static final String PREFIX_SECOND_UNLOCK_REQUEST_FOLDER_NAME = "UR2-";
  private static final int MAX_NUMBER_OF_ACCESS_ATTEMPTS = 5;
  private static final Logger logger = Logger.getLogger(FolderService.class.getName());
  private static final String GRANT_TASK_NOTIFICATION_EMAIL_TEMPLATE = "Grant Task Notification";
  private final GrantRelatedEntitiesExtractor grantRelatedEntitiesExtractor;
  private final FolderService folderService;
  private final IEdmService edmService;
  private final GrantProcessLauncher grantProcessLauncher;
  private final IUnlockRequestHistoryService unlockRequestHistoryService;
  private final IImportExceptionHistoryService importExceptionsHistoryService;
  private final IGrantTaskService iGrantTaskService;
  private final IEntityRelationValidator iEntityRelationValidator;
  private final FolderAccessAttemptService folderAccessAttemptsService;
  private final IFtiGrantService ftiGrantService;
  private final IQuestConfigService questConfigService;

  @Transactional
  @Scheduled(fixedRateString = "${grant.process.fixedRate}")
  public void processFolders() {
    if (questConfigService.isApplicableValue(CalculationKey.GRANTS_ACTIVE, CalculationMode.YES)) {
      if (folderService.checkFolderExistence()) {
        boolean decisionExists = processFolders(PREFIX_DECISION_FOLDER_NAME, GrantStatusEnum.DECISION);
        boolean fistUnlockExists = processFolders(PREFIX_FIRST_UNLOCK_REQUEST_FOLDER_NAME, GrantStatusEnum.FIRST_UNLOCK_REQUEST);
        boolean secondUnlockExists = processFolders(PREFIX_SECOND_UNLOCK_REQUEST_FOLDER_NAME, GrantStatusEnum.SECOND_UNLOCK_REQUEST);
        if (!(decisionExists || fistUnlockExists || secondUnlockExists)) {
          importExceptionsHistoryService.save(importExceptionsHistoryService.createFolderWithUnknownPrefixException());
          folderService.moveAntiPatternFolderToFailedFolders();
        }
      }
    }
  }

  @Transactional
  public boolean processFolders(String prefixFolderName, GrantStatusEnum status) {
    List<String> filesNames;
    boolean folderExists = folderService.checkFolderWithPrefixExistence(prefixFolderName);
    if (folderExists) {
      String folderName = folderService.getFolderName(status);
      FolderAccessAttempt folderAccessAttempt = folderAccessAttemptsService.getFolderAccessAttempts(folderName);
      this.handleFolderAndAccessAttemps(folderAccessAttempt, status);
      boolean filesCopyOperationIsComplete = folderService.isFilesCopyOperationIsComplete(prefixFolderName);
      if (filesCopyOperationIsComplete) {
        boolean relatedFilesExist = folderService.checkRelatedFilesExistence(status);
        String filePath = folderService.constructFilePath(prefixFolderName);
        try {
          if (relatedFilesExist && isFolderProcessable(filePath, status)) {
            filesNames = folderService.constructFilesNames(prefixFolderName);

            //Get Existing Entities
            GrantRelatedEntities grantRelatedEntities = grantRelatedEntitiesExtractor.extractEntities(filePath, status);

            //import Entities From Excel File
            Map<FtiGrant, GrantTypeEnum> map = importRelatedEntities(filesNames, filePath, grantRelatedEntities, status,
                folderAccessAttempt);

            if (map != null && !map.isEmpty()) {
              // launch process related to first and second unlock request
              if (status != GrantStatusEnum.DECISION) {
                UnlockRequestHistory unlockRequestHistory = unlockRequestHistoryService.createUnlockRequestHistory(status);
                UnlockRequestHistory savedUnlockRequestHistory = unlockRequestHistoryService.save(unlockRequestHistory);
                FtiGrant ftiGrant = iGrantTaskService.getGrantFromMap(map);
                UnlockRequestHistory unlockRequestHistoryWithLaunchedSteps = grantProcessLauncher.launchProcess(savedUnlockRequestHistory,
                    ftiGrant);
                unlockRequestHistoryService.setUnlockRequestHistoryToRelatedGrant(map, unlockRequestHistoryWithLaunchedSteps);
                grantProcessLauncher.sendTaskEmailNotification(GRANT_TASK_NOTIFICATION_EMAIL_TEMPLATE,
                    unlockRequestHistoryWithLaunchedSteps.getSteps().get(1)); //send check list task email notification
              }
              importExceptionsHistoryService.save(importExceptionsHistoryService.createSuccessHistory(status, filePath));
              // Move folder After Treating it
              folderService.moveFolderFromUnTreatedFoldersToTreatedFolders(status, folderAccessAttempt, true);
            }
          } else if (!relatedFilesExist) {
            importExceptionsHistoryService.save(importExceptionsHistoryService.createMissingRequiredFileException(status));
            folderService.moveFolderFromUnTreatedFoldersToTreatedFolders(status, folderAccessAttempt, false);
          } else {
            importExceptionsHistoryService.save(importExceptionsHistoryService.createOnGoingProcessException(filePath, status));
            folderService.moveFolderFromUnTreatedFoldersToTreatedFolders(status, folderAccessAttempt, false);
          }
        } catch (DecisionFolderNotYetTreated e) {
          importExceptionsHistoryService.save(importExceptionsHistoryService.createMissingDecisionFolder(status, filePath));
          folderService.moveFolderFromUnTreatedFoldersToTreatedFolders(status, folderAccessAttempt, false);

        } catch (FirstUnlockRequestNotYetTreated e) {
          importExceptionsHistoryService.save(importExceptionsHistoryService.createMissingFirstUnlockRequestFolder(status, filePath));
          folderService.moveFolderFromUnTreatedFoldersToTreatedFolders(status, folderAccessAttempt, false);

        } catch (Exception rq) {
          folderService.moveFolderFromUnTreatedFoldersToTreatedFolders(status, folderAccessAttempt, false);
        }
      } else {
        logger.log(Level.INFO, "Files Still copying.");
      }
    }
    return folderExists;
  }

  @Transactional
  public Map<FtiGrant, GrantTypeEnum> importRelatedEntities(List<String> filesNames, String filePath,
      GrantRelatedEntities grantRelatedEntities, GrantStatusEnum status, FolderAccessAttempt folderAccessAttempt) {
    try {

      // upload documents
      List<Document> uploadedDocuments = edmService.uploadDocumentFromGrantPath(filePath, filesNames);

      if (iEntityRelationValidator.testAllEntitiesRelationValidation(filePath, status)) {

        // import grant related Entities
        return grantRelatedEntitiesExtractor.importEntities(filePath, uploadedDocuments, status, folderAccessAttempt, grantRelatedEntities);

      }
    } catch (Exception e) {
      folderService.moveFolderFromUnTreatedFoldersToTreatedFolders(status, folderAccessAttempt, false);
    }
    return Collections.emptyMap();
  }

  private boolean isFolderProcessable(String filePath, GrantStatusEnum status) {
    FtiGrant grant = null;
    try {
      grant = ftiGrantService.getExistingGrantIfExist(filePath, status).orElse(null);
    } catch (RequiredFieldEmptyException eq) {
      throw new RequiredFieldEmptyException(" benefit decision number empty");
    } catch (ParameterNotFoundException eq) {
      throw new ParameterNotFoundException(" benefit name parameter not found");
    } catch (DuplicatedParameterException eq) {
      throw new DuplicatedParameterException(" benefit name parameter duplicated");
    }

    if (grant != null) {
      UnlockRequestStatusEnum processStatus = unlockRequestHistoryService.getProcessStatusFromGrant(grant, status);
      switch (status) {
        case FIRST_UNLOCK_REQUEST -> {
          return processStatus == null || processStatus.equals(UnlockRequestStatusEnum.REJECTED);
        }
        case DECISION -> {
          return !processStatus.equals(UnlockRequestStatusEnum.PENDING);
        }
        case SECOND_UNLOCK_REQUEST -> {
          if (grant.getStatus().equals(GrantStatusEnum.DECISION) && grant.getUnlockRequestHistory().size() == 1) {
            throw new FirstUnlockRequestNotYetTreated("Could not treat second unlock request while first one is not yet treated");
          }
          return processStatus == null || processStatus.equals(UnlockRequestStatusEnum.REJECTED);
        }
      }

    } else {
      if (status.equals(GrantStatusEnum.FIRST_UNLOCK_REQUEST) || status.equals(GrantStatusEnum.SECOND_UNLOCK_REQUEST)) {
        throw new DecisionFolderNotYetTreated("Could not treat an unlock request while decision folder is not yet treated");
      }
    }
    return true;

  }

  private void handleFolderAndAccessAttemps(FolderAccessAttempt folderAccessAttempt, GrantStatusEnum status) {
    folderAccessAttemptsService.addAccessAttempt(folderAccessAttempt);
    folderAccessAttemptsService.saveAccessAttempt(folderAccessAttempt);
    if (Boolean.FALSE.equals(folderAccessAttempt.getIsProcessed())
        && folderAccessAttempt.getNumberOfAttempts() == MAX_NUMBER_OF_ACCESS_ATTEMPTS + 1) {
      importExceptionsHistoryService.save(importExceptionsHistoryService.createTooManyAccessAttemptsException(status));
      folderService.moveFolderFromUnTreatedFoldersToTreatedFolders(status, folderAccessAttempt, false);
    }
  }

}