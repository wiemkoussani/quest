package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.FolderAccessAttempt;
import com.africinvest.erp.enumerations.grantmanagement.FilesPrefixesEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.ImportedFolderTypeEnum;
import com.africinvest.erp.service.grantmanagement.imports.IFolderManagement;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FolderService implements IFolderManagement {

  private static final String PREFIX_DECISION_FOLDER = "D-";
  private static final String PREFIX_FIRST_UNLOCK_REQUEST_FOLDER_NAME = "UR1-";
  private static final String PREFIX_SECOND_UNLOCK_REQUEST_FOLDER_NAME = "UR2-";
  private static final int COPY_TEST_INTERVAL = 5000;
  private static final Logger logger = Logger.getLogger(FolderService.class.getName());
  private final FolderAccessAttemptService folderAccessAttemptsService;
  @Value("${grant.unprocessed.folder:unprocessed_folders/}")
  private String UNPROCESSED_FOLDER_NAME;
  @Value("${grant.processed.folder.success:processed_folders/succeeded/}")
  private String SUCCEEDED_PROCESSED_FOLDER_NAME;
  @Value("${grant.processed.folder.failed:processed_folders/failed/}")
  private String FAILED_PROCESSED_FOLDER_NAME;

  @Override
  public ImportedFolderTypeEnum getFolderType(GrantStatusEnum status) {
    if (status != null) {
      if (status.equals(GrantStatusEnum.DECISION)) {
        return ImportedFolderTypeEnum.DECISION;
      } else {
        return ImportedFolderTypeEnum.UNLOCK_REQUEST;
      }
    } else {
      return null;
    }
  }


  @Override
  public String getFolderName(GrantStatusEnum status) {
    String prefix;
    if (status != null) {
      switch (status) {
        case DECISION:
          prefix = PREFIX_DECISION_FOLDER;
          break;
        case FIRST_UNLOCK_REQUEST:
          prefix = PREFIX_FIRST_UNLOCK_REQUEST_FOLDER_NAME;
          break;
        case SECOND_UNLOCK_REQUEST:
          prefix = PREFIX_SECOND_UNLOCK_REQUEST_FOLDER_NAME;
          break;
        default:
          return null;
      }
    } else {
      prefix = null;
    }

    Path path = Path.of(UNPROCESSED_FOLDER_NAME);

    try (Stream<Path> stream = Files.walk(path)) {
      if (prefix != null) {
        return stream
            .filter(Files::isDirectory)
            .map(Path::getFileName)
            .map(Path::toString)
            .filter(folderName -> folderName.startsWith(prefix))
            .findFirst()
            .orElse(null);
      } else {
        return stream
            .filter(Files::isDirectory)
            .filter(childPath -> !childPath.equals(path))
            .map(Path::getFileName)
            .map(Path::toString)
            .findFirst()
            .orElse(null);
      }
    } catch (IOException e) {
      logger.log(Level.SEVERE, "An error occurred while processing the folders.", e);
      return "";
    }
  }

  public boolean checkFolderExistence() {
    boolean isFolderExisting = false;
    Path path = Path.of(UNPROCESSED_FOLDER_NAME);
    try (Stream<Path> stream = Files.walk(path)) {
      isFolderExisting = stream
          .filter(Files::isDirectory)
          .anyMatch(p -> !p.equals(path));
      if (!isFolderExisting) {
        logger.log(Level.INFO, "Unprocessed folder empty.");
      }
    } catch (IOException e) {
      logger.log(Level.SEVERE, "An error occurred while processing the folders.", e);
    }
    return isFolderExisting;
  }

  public boolean checkFolderWithPrefixExistence(String prefixFolderName) {
    boolean isFolderExisting = false;
    Path path = Path.of(UNPROCESSED_FOLDER_NAME);
    try (Stream<Path> stream = Files.walk(path)) {
      isFolderExisting = stream
          .filter(Files::isDirectory)
          .map(Path::getFileName)
          .map(Path::toString)
          .anyMatch(folderName -> folderName.startsWith(prefixFolderName));
      if (!isFolderExisting) {
        logger.log(Level.INFO, "Folder with required prefix does not exist.");
      }
    } catch (IOException e) {
      logger.log(Level.SEVERE, "An error occurred while processing the folders.", e);
    }
    return isFolderExisting;
  }

  public boolean checkRelatedFilesExistence(GrantStatusEnum status) {

    if (findMissingFilesIfExists(status).isEmpty()) {
      logger.log(Level.INFO, "All files with specified prefixes exist in the directory.");
      return true;
    } else {
      logger.log(Level.INFO, "Not all files with specified prefixes exist in the directory.");
    }
    return false;
  }

  @Override
  public Set<String> findMissingFilesIfExists(GrantStatusEnum status) {
    String directoryPath = UNPROCESSED_FOLDER_NAME;

    File directory = new File(directoryPath);
    Set<String> convertedPrefixes = new HashSet<>();
    if (!directory.exists() || !directory.isDirectory()) {
      // throw exception
    }

    FilesPrefixesEnum prefixes = getPrefixesForStatus(status);

    Collections.addAll(convertedPrefixes, prefixes.getPrefixes());

    String grantCode = getGrantCodeFromFolderName(status);
    String folderPrefix = getFolderPrefixFromStatus(status);
    return findMissingFilesWithPrefix(convertedPrefixes, grantCode, folderPrefix, status);
  }

  public Set<String> findMissingFilesWithPrefix(Set<String> prefixes, String grantCode, String folderPrefix, GrantStatusEnum status) {

    Set<String> existingFiles = findExistingFilesWithPrefix(prefixes, grantCode, folderPrefix, status);

    Set<String> allRequiredFiles = getAllRequiredFilesWithPrefix(prefixes, grantCode, status);

    // Remove existing files from all files to get missing files
    allRequiredFiles.removeAll(existingFiles);

    return allRequiredFiles;
  }

  public Set<String> findExistingFilesWithPrefix(Set<String> prefixes, String grantCode, String folderPrefix, GrantStatusEnum status) {
    Set<String> existingFiles = new HashSet<>();
    final String EXCEL_FILE_PREFIX = "DEB_";
    final String FIRST_UNLOCK_REQUEST_SUFFIX = "_1";
    final String SECOND_UNLOCK_REQUEST_SUFFIX = "_2";
    File folder = new File(UNPROCESSED_FOLDER_NAME);
    File[] subdirectories = folder.listFiles((dir, name) -> name.startsWith(folderPrefix));

    if (subdirectories != null) {
      for (File subdirectory : subdirectories) {
        if (subdirectory.isDirectory()) {
          File[] files = subdirectory.listFiles((dir, name) -> {
            for (String prefix : prefixes) {
              if (name.startsWith(prefix)) {
                String fileName = name.substring(prefix.length());
                int lastDotIndex = fileName.lastIndexOf('.');
                if (lastDotIndex >= 0) {
                  String fileString = fileName.substring(0, lastDotIndex);
                  if (fileString.equals(grantCode) ||
                      (prefix.equals(EXCEL_FILE_PREFIX) && (
                          (status == GrantStatusEnum.FIRST_UNLOCK_REQUEST && fileString.equals(grantCode + FIRST_UNLOCK_REQUEST_SUFFIX)) ||
                              (status == GrantStatusEnum.SECOND_UNLOCK_REQUEST && fileString.equals(
                                  grantCode + SECOND_UNLOCK_REQUEST_SUFFIX))
                      ))) {
                    return true;
                  }
                }
              }
            }
            return false;
          });

          if (files != null && files.length > 0) {
            List<String> existingFilesNames = Arrays.stream(files)
                .map(file -> {
                  int lastDotIndex = file.getName().lastIndexOf('.');
                  return file.getName().substring(0, lastDotIndex);
                }).toList();
            existingFiles.addAll(existingFilesNames);
          }
        }
      }
    }

    return existingFiles;
  }

  public boolean isFilesCopyOperationIsComplete(String prefixFolderName) {
    File folder = new File(UNPROCESSED_FOLDER_NAME);
    File[] subdirectories = folder.listFiles((dir, name) -> name.startsWith(prefixFolderName));
    if (subdirectories != null) {
      for (File subdirectory : subdirectories) {
        for (File file : Objects.requireNonNull(subdirectory.listFiles())) {
          if (this.isFileCopying(file)) {
            return false;
          }
        }
      }
    }
    return true;
  }

  //  check if file copy operation is complete
  public boolean isFileCopying(File file) {
    boolean isFileCopying = true;
    long initialSize = file.length();
    try {
      Thread.sleep(COPY_TEST_INTERVAL);
      long currentSize = file.length();
      if (currentSize == initialSize) {
        isFileCopying = false;
      }
    } catch (InterruptedException e) {
      logger.log(Level.INFO, "An error occurred");
    }
    return isFileCopying;
  }

  public Set<String> getAllRequiredFilesWithPrefix(Set<String> prefixes, String grantCode, GrantStatusEnum status) {
    Set<String> allRequiredFiles = new HashSet<>();
    final String EXCEL_FILE_PREFIX = "DEB_";
    final String FIRST_UNLOCK_REQUEST_SUFFIX = "_1";
    final String SECOND_UNLOCK_REQUEST_SUFFIX = "_2";

    for (String prefix : prefixes) {
      if (prefix.equals(EXCEL_FILE_PREFIX) && status == GrantStatusEnum.FIRST_UNLOCK_REQUEST) {
        allRequiredFiles.add(prefix + grantCode + FIRST_UNLOCK_REQUEST_SUFFIX);
      } else if (prefix.equals(EXCEL_FILE_PREFIX) && status == GrantStatusEnum.SECOND_UNLOCK_REQUEST) {
        allRequiredFiles.add(prefix + grantCode + SECOND_UNLOCK_REQUEST_SUFFIX);
      } else {
        allRequiredFiles.add(prefix + grantCode);
      }
    }

    return allRequiredFiles;
  }

  private String getFolderPrefixFromStatus(GrantStatusEnum status) {
    return switch (status) {
      case DECISION -> PREFIX_DECISION_FOLDER;
      case FIRST_UNLOCK_REQUEST -> PREFIX_FIRST_UNLOCK_REQUEST_FOLDER_NAME;
      case SECOND_UNLOCK_REQUEST -> PREFIX_SECOND_UNLOCK_REQUEST_FOLDER_NAME;
    };
  }

  private FilesPrefixesEnum getPrefixesForStatus(GrantStatusEnum status) {
    return switch (status) {
      case DECISION -> FilesPrefixesEnum.DECISION;
      case FIRST_UNLOCK_REQUEST -> FilesPrefixesEnum.FIRST_UNLOCK_REQUEST;
      case SECOND_UNLOCK_REQUEST -> FilesPrefixesEnum.SECOND_UNLOCK_REQUEST;
    };
  }

  public void moveAntiPatternFolderToFailedFolders() {
    String folderName = getFolderName(null);
    FolderAccessAttempt folderAccessAttempt = folderAccessAttemptsService.getFolderAccessAttempts(folderName);
    folderAccessAttemptsService.addAccessAttempt(folderAccessAttempt);
    File destinationFolder;
    Date finishDate = new Date();
    Timestamp ts = new Timestamp(finishDate.getTime());
    File sourceFolder = new File(UNPROCESSED_FOLDER_NAME + folderName);
    destinationFolder = new File(FAILED_PROCESSED_FOLDER_NAME + folderName + "_" + ts.getTime());
    this.moveFolderToFailedFolders(sourceFolder, destinationFolder, folderAccessAttempt);
    folderAccessAttemptsService.saveAccessAttempt(folderAccessAttempt);
  }

  public void moveFolderFromUnTreatedFoldersToTreatedFolders(GrantStatusEnum status, FolderAccessAttempt folderAccessAttempt,
      boolean isSuccess) {
    String folderName = getFolderName(status);
    File destinationFolder;
    Date finishDate = new Date();
    Timestamp ts = new Timestamp(finishDate.getTime());
    File sourceFolder = new File(UNPROCESSED_FOLDER_NAME + folderName);
    if (isSuccess) {
      destinationFolder = new File(SUCCEEDED_PROCESSED_FOLDER_NAME + folderName + "_" + ts.getTime());
    } else {
      destinationFolder = new File(FAILED_PROCESSED_FOLDER_NAME + folderName + "_" + ts.getTime());
    }
    this.moveFolderToFailedFolders(sourceFolder, destinationFolder, folderAccessAttempt);
  }

  public void moveFolderToFailedFolders(File sourceFolder, File destinationFolder, FolderAccessAttempt folderAccessAttempt) {
    if (sourceFolder.exists() && sourceFolder.isDirectory()) {
      if (sourceFolder.renameTo(destinationFolder)) {
        folderAccessAttempt.setIsProcessed(true);
        logger.log(Level.INFO, "Folder moved successfully.");
      } else {
        logger.log(Level.INFO, "Failed to move folder.");
      }
    } else {
      logger.log(Level.INFO, "Source folder does not exist or is not a directory.");
    }
  }

  public String constructFilePath(String folderPrefix) {
    Set<String> excelExtensions = new HashSet<>(Arrays.asList(".xlsx", ".xls"));

    File folder = new File(UNPROCESSED_FOLDER_NAME);
    File[] subdirectories = folder.listFiles((dir, name) -> name.startsWith(folderPrefix));

    if (subdirectories != null) {
      for (File subdirectory : subdirectories) {
        if (subdirectory.isDirectory()) {
          File[] files = subdirectory.listFiles((dir, name) -> excelExtensions.stream().anyMatch(name::endsWith));
          if (files != null && Arrays.stream(files).findFirst().isPresent()) {
            return Arrays.stream(files).findFirst().get().getAbsolutePath();
          }
        }
      }
    }

    return null;
  }

  public String getGrantCodeFromFolderName(GrantStatusEnum grantStatusEnum) {
    String folderName = getFolderName(grantStatusEnum);
    if (folderName != null) {
      return folderName.substring(folderName.indexOf('-') + 1);
    }
    return null;
  }

  public List<String> constructFilesNames(String folderPrefix) {

    String folderPath = UNPROCESSED_FOLDER_NAME;

    File folder = new File(folderPath);
    File[] subdirectories = folder.listFiles((dir, name) -> name.startsWith(folderPrefix));

    if (subdirectories != null) {
      for (File subdirectory : subdirectories) {
        if (subdirectory.isDirectory()) {
          File[] files = subdirectory.listFiles();
          if (files != null) {
            Stream<String> fileNames = Arrays.stream(files)
                .map(File::getName)
                .filter(name -> !name.contains("~lock"));
            return fileNames.toList();
          }
        }
      }
    }
    return Collections.emptyList();
  }
}
