package com.africinvest.erp.converters.mappers.externalDrive;


import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.dto.thirdParty.CommonFileDto;
import com.google.api.services.drive.model.File;
import java.util.List;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class)
public interface CommonFileMapper {

  @Named("googleDriveFileToCommonFileDto")
  default CommonFileDto googleDriveFileToCommonFileDto(File googleDriveFile) {
    if (googleDriveFile == null) {
      return null;
    }

    CommonFileDto dto = new CommonFileDto();
    dto.setId(googleDriveFile.getId() != null ? googleDriveFile.getId() : null);
    dto.setName(googleDriveFile.getName() != null ? googleDriveFile.getName() : null);
    dto.setMimeType(googleDriveFile.getMimeType() != null ? googleDriveFile.getMimeType() : null);
    dto.setThumbnailLink(googleDriveFile.getThumbnailLink() != null ? googleDriveFile.getThumbnailLink() : null);
    return dto;
  }

  @IterableMapping(qualifiedByName = "googleDriveFileToCommonFileDto")
  List<CommonFileDto> googleDriveFileListToCommonFileDtoList(List<File> googleDriveFileList);
}
