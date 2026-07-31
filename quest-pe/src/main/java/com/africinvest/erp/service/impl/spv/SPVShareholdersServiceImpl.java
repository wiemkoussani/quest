package com.africinvest.erp.service.impl.spv;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.SPVMapper;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.shareholding.ShareholdingSPV;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.shareholding.ShareholderDto;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingSPVRepository;
import com.africinvest.erp.service.spv.ISPVShareholdersService;
import com.africinvest.utils.CollectionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SPVShareholdersServiceImpl implements ISPVShareholdersService {

  private final SPVMapper spvMapper;

  private final SPVRepository spvRepository;

  private final ShareholdingSPVRepository shareholdingSpvRepository;

  private final DocumentMapper documentMapper;

  @Override
  @Transactional
  public ShareholderDto saveSpvShareholding(Long spvId, ShareholderDto shareholderDto,
                                            List<Long> ids) {
    SPV spv = spvRepository.findById(spvId).orElse(null);
    ShareholdingSPV savedshareholdingSpv;
    ShareholdingSPV shareholdingSpvDom = spvMapper.shareholderDtoToShareholderSPV(shareholderDto);
    if (shareholderDto.getId() != null) {
      ShareholdingSPV shareholdingSpv = shareholdingSpvRepository.findById(shareholderDto.getId())
          .orElse(null);
      if (!shareholderDto.getDate().equals(shareholdingSpv.getDate().getTime())) {
        shareholdingSpvDom.setId(null);
      }
    }
    shareholdingSpvDom.setSpv(spv);
    savedshareholdingSpv = shareholdingSpvRepository.save(shareholdingSpvDom);

    savedshareholdingSpv.getDocuments().clear();
    if (shareholderDto.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      for (DocumentDto documentDto : shareholderDto.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documents.add(document);
      }
      savedshareholdingSpv.getDocuments().addAll(documents);
      savedshareholdingSpv = shareholdingSpvRepository.save(savedshareholdingSpv);
    }

    List<ShareholdingSPV> shareholdersSpv = CollectionUtils.toList(
        shareholdingSpvRepository.findAllById(ids));
    shareholdingSpvRepository.deleteAll(shareholdersSpv);
    ShareholderDto shareholderToReturn = spvMapper.shareholdingSPVToShareHolderDto(
        savedshareholdingSpv);
    shareholderToReturn.setShareholder(shareholderDto.getShareholder());
    return shareholderToReturn;
  }

  @Override
  @Transactional
  public List<ShareholderDto> getSpvShareholders(Long id) {
    List<ShareholderDto> shareholderDtos = new ArrayList<>();
    SPV spv = spvRepository.findById(id).orElse(null);
    // shareholders
    ShareholderDto shareholderDto;
    for (ShareholdingSPV shareholdingSpv : spv.getShareholdingsSPV()) {
      shareholderDto = spvMapper.shareholdingSPVToShareHolderDto(shareholdingSpv);
      shareholderDtos.add(shareholderDto);
    }
    return shareholderDtos;
  }
}
