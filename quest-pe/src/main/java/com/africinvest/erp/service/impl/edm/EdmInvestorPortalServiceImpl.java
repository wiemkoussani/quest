package com.africinvest.erp.service.impl.edm;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.converters.mappers.FundDocumentMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.dto.fund.FundDocumentDto;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundDocumentRepositoryCustom;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.parameter.EdmCategoryRepository;
import com.africinvest.erp.service.edm.IEdmInvestorPortalService;
import java.io.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EdmInvestorPortalServiceImpl implements IEdmInvestorPortalService {

  public static final int DEFAULT_PAGE_SIZE = 10;
  private static Comparator<EdmCategoryDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  private final InvestorPortalSession investorSessionBean;
  private final DocumentRepository documentRepository;
  private final FundDocumentRepositoryCustom fundDocumentRepositoryCustom;
  private final FundRepository fundRepository;
  private final EdmCategoryRepository edmCategoryRepository;
  private final FundDocumentMapper fundDocumentMapper;

  @Override
  public void downloadInvestorDocuments(HttpServletRequest request, HttpServletResponse response,
      ArrayList<Long> ids) throws ServletException, IOException {
    response.setContentType("Content-type: text/zip");
    response.setHeader("Content-Disposition", "attachment; filename=Documents.zip");

    Investor investor = investorSessionBean.getActiveInvestor();
    List<Fund> investorFunds = fundRepository.findFundsByInvestor(investor.getId());

    HashMap<String, File> mapFiles = new HashMap<>();
    if (!investorFunds.isEmpty()) {
      for (Long id : ids) {

        Document doc = documentRepository.findById(id).orElse(null);
        mapFiles.put(doc.getName(), new File(doc.getPath()));
      }
      ServletOutputStream out = response.getOutputStream();
      ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(out));

      for (Map.Entry<String, File> e : mapFiles.entrySet()) {
        System.out.println("Adding " + e.getKey());
        zos.putNextEntry(new ZipEntry(e.getKey()));
        FileInputStream fis = null;
        try {
          fis = new FileInputStream(e.getValue());

        } catch (FileNotFoundException fnfe) {
          zos.closeEntry();
          System.out.println("Could not find file " + e.getValue().getAbsolutePath());
          continue;
        }
        BufferedInputStream fif = new BufferedInputStream(fis);
        int data = 0;
        while ((data = fif.read()) != -1) {
          zos.write(data);
        }
        fif.close();
        zos.closeEntry();
        System.out.println("Finished file " + e.getKey());
      }
      zos.close();
    } else {
      System.out.println("empty");
    }
  }


  @Transactional
  @Override
  public ResultListWrapper<FundDocumentDto> getFundDocumentsByPage(int page, int itemPerPage,
      String sortParam, DocumentsFilterDto filters) {
    int pageSize = itemPerPage;
    ResultListWrapper<Document> documents = fundDocumentRepositoryCustom.findDocumentsCustomFilter(
        filters.getFunds(), filters.getCategories(), filters.getYears(),
        PageRequest.of(page - 1, pageSize), true);
    List<FundDocumentDto> documentsDto = new ArrayList<>();
    for (Document document : documents.getResults()) {
      documentsDto.add(fundDocumentMapper.documentToFundDocumentDto(document));
    }
    return new ResultListWrapper<>(documents.getCount(), documentsDto);
  }


  @Override
  @Transactional
  public ResultListWrapper<FundDocumentDto> getFundDocuments(DocumentsFilterDto filters) {
    ResultListWrapper<Document> documents = fundDocumentRepositoryCustom.findDocumentsCustomFilter(
        filters.getFunds(), filters.getCategories(), filters.getYears(), PageRequest.of(0, DEFAULT_PAGE_SIZE),
        false);
    List<FundDocumentDto> documentsDto = new ArrayList<>();
    for (Document document : documents.getResults()) {
      documentsDto.add(fundDocumentMapper.documentToFundDocumentDto(document));
    }
    return new ResultListWrapper<>(documents.getCount(), documentsDto);
  }


  @Override
  @Transactional
  public List<EdmCategoryDto> getCategories() {
    List<EdmCategory> parentFolders = edmCategoryRepository.findRoots();
    List<EdmCategoryDto> parentFoldersDto = new ArrayList<>();
    for (EdmCategory parentFolder : parentFolders) {
      EdmCategoryDto parentFolderDto;
      if (parentFolder.getFolders() != null && !parentFolder.getFolders().isEmpty()) {
        parentFolderDto = getFolderChildren(parentFolder);
        parentFolderDto.setId(parentFolder.getId());
        parentFolderDto.setName(parentFolder.getName());
        parentFolderDto.setActive(parentFolder.getActive());
        parentFolderDto.setSortRank(parentFolder.getSortRank());
      } else {
        parentFolderDto = fundDocumentMapper.edmCategoryToEdmCategoryDto(parentFolder);
      }
      parentFoldersDto.add(parentFolderDto);
    }
    return parentFoldersDto;
  }

  private EdmCategoryDto getFolderChildren(EdmCategory folder) {
    EdmCategoryDto folderDto = new EdmCategoryDto();
    if (folder.getFolders() != null) {
      for (EdmCategory childFolder : folder.getFolders()) {
        if (childFolder.getActive() == true) {
          if (childFolder.getFolders() != null && childFolder.getFolders().isEmpty()) {
            folderDto.getFolders().add(fundDocumentMapper.edmCategoryToEdmCategoryDto(childFolder));
          } else {
            EdmCategoryDto childFolderDto = getFolderChildren(childFolder);
            childFolderDto.setId(childFolder.getId());
            childFolderDto.setName(childFolder.getName());
            childFolderDto.setActive(childFolder.getActive());
            childFolderDto.setSortRank(childFolder.getSortRank());
            folderDto.getFolders().add(childFolderDto);
          }
        }
      }
    }
    Collections.sort(folderDto.getFolders(), paramComparator);
    return folderDto;
  }

}
