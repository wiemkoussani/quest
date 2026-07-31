package com.africinvest.erp.service.impl.spv;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.SPVMapper;
import com.africinvest.erp.domain.deal.FinancialSPV;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.spv.FinancialSPVDto;
import com.africinvest.erp.repository.deal.FinancialSPVRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.service.spv.ISPVFinancialService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SPVFinancialServiceImpl implements ISPVFinancialService {

  private final SPVMapper spvMapper;

  private final SPVRepository spvRepository;

  private final FinancialSPVRepository financialSpvRepository;

  private final DocumentMapper documentMapper;

  @Override
  public FinancialSPVDto saveSpvFinancial(Long spvId, FinancialSPVDto financialDto) {
    SPV spv = spvRepository.findById(spvId).orElse(null);
    FinancialSPV savedFinancialSpv = null;
    FinancialSPV financialSpv = null;
    FinancialSPV financialSpvDom = spvMapper.financialSPVDtoToFinancialSPV(financialDto);
    financialSpvDom.setSpv(spv);
    savedFinancialSpv = financialSpvRepository.save(financialSpvDom);
    if (financialDto.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      savedFinancialSpv.getDocuments().clear();
      for (DocumentDto documentDto : financialDto.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documents.add(document);
      }
      savedFinancialSpv.getDocuments().addAll(documents);
      financialSpv = financialSpvRepository.save(savedFinancialSpv);
    }
    return spvMapper.financialSPVToFinancialSPVDto(financialSpv);
  }

  @Override
  @Transactional
  public FinancialSPVDto getSpvFinancial(Long id) {
    return spvMapper.financialSPVToFinancialSPVDto(
        financialSpvRepository.findById(id).orElse(null));
  }

  @Override
  @Transactional
  public List<FinancialSPVDto> getFinancialsSpv(Long spvId, Integer revisionId) {
    List<FinancialSPVDto> financialSpvDtos = new ArrayList<>();
    SPV spv = findSPVFromRepository(spvId, revisionId);
    FinancialSPVDto financialDto;
    for (FinancialSPV financialSpv : spv.getFinancialsSpv()) {
      financialDto = spvMapper.financialSPVToFinancialSPVDto(financialSpv);
      financialSpvDtos.add(financialDto);
    }
    return financialSpvDtos;
  }

  @Override
  @Transactional
  public List<FinancialSPVDto> getDeletedFinancialsSpv(Long spvId, Integer revisionNumber) {
    List<FinancialSPVDto> financialSpvDtos = new ArrayList<>();
    List<FinancialSPV> financialSPVS = spvRepository.getRemovedFinancials(spvId, revisionNumber);
    // fianancials
    for (FinancialSPV financialSpv : financialSPVS) {
      financialSpvDtos.add(spvMapper.financialSPVToFinancialSPVDto(financialSpv));
    }
    return financialSpvDtos;
  }


  @Override
  public void deleteFinancial(Long id) {
    financialSpvRepository.deleteById(id);

  }

  private SPV findSPVFromRepository(Long spvId, Integer revisionId) {
    if (revisionId == null) {
      return spvRepository.findById(spvId).orElse(null);
    } else {
      return spvRepository.findRevision(spvId, revisionId).get().getEntity();
    }
  }
}
