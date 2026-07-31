package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.chat.MessageDocument;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.chat.MessageDocumentDto;
import com.africinvest.erp.enumerations.FileTypeEnum;
import java.util.Set;
import org.apache.commons.io.FilenameUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {DocumentMapper.class})
public abstract class MessageDocumentMapper {

  @Autowired
  public DocumentMapper documentMapper;

  @Mapping(target = "fileType", source = "messageDocument", qualifiedByName = "setMessageDocumentDtoFileType")
  public abstract MessageDocumentDto messageDocumentToMessageDocumentDto(MessageDocument messageDocument);

  @Named("setMessageDocumentDtoFileType")
  public FileTypeEnum setMessageDocumentDtoFileType(MessageDocument messageDocument) {
    return messageDocument.getFileType() != null ? messageDocument.getFileType() : this.getDocumentType(messageDocument.getDocument());
  }

  @Mapping(target = "fileType", source = "messageDocumentDto", qualifiedByName = "setMessageDocumentFileType")
  public abstract MessageDocument messageDocumentDtoToMessageDocument(MessageDocumentDto messageDocumentDto);

  @Named("setMessageDocumentFileType")
  public FileTypeEnum setMessageDocumentFileType(MessageDocumentDto messageDocumentDto) {
    return messageDocumentDto.getFileType() != null ? messageDocumentDto.getFileType()
        : this.getDocumentType(documentMapper.documentDtoToDocument(messageDocumentDto.getDocument()));
  }

  public abstract Set<MessageDocumentDto> messageDocumentListToMessageDocumentDtoList(Set<MessageDocument> messageDocumentList);

  public abstract Set<MessageDocument> messageDocumentDtoListToMessageDocumentList(Set<MessageDocumentDto> messageDocumentDtoList);

  public FileTypeEnum getDocumentType(Document document) {
    String extension = FilenameUtils.getExtension(document.getName()).toUpperCase();
    return switch (extension) {
      case "JPG", "PNG", "GIF" -> FileTypeEnum.IMAGE;
      case "MP4", "AVI", "MKV" -> FileTypeEnum.VIDEO;
      default -> FileTypeEnum.OTHER;
    };
  }

  @Named("copyMessageDocument")
  public abstract MessageDocument copyMessageDocument(MessageDocument messageDocument);


}
