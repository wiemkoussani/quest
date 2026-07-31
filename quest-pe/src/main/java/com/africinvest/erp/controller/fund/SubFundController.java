package com.africinvest.erp.controller.fund;


import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundExportFto;
import com.africinvest.erp.dto.fund.SubFundDto;
import com.africinvest.erp.dto.fund.SubFundExportDto;
import com.africinvest.erp.service.Fund.IFundExportWithVisibilityService;
import com.africinvest.erp.service.Fund.ISubFundExportWithVisibilityService;
import com.africinvest.erp.service.Fund.ISubFundService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/sub-fund")
public class SubFundController {

    private final ISubFundService subFundService;
    private final ISubFundExportWithVisibilityService subFundExportWithVisibilityService;



    @GetMapping("/{fundId}")
    public ResponseEntity<ResultListWrapper<SubFundDto>> getSubFundsPageByFundId(
            @PathVariable Long fundId,
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
            @RequestParam(name = "sortField", required = false, defaultValue = "fund.name") String sortField,
            @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
            @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
            @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
             @RequestParam(name = "date", required = false) Long date
            ) {
        Date endDate = new Date();
        if(date != null){
            endDate = new Date(date);
        }


        SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
                groupByField, searchTerm);
        return new ResponseEntity<>(
                subFundService.getSubFundsPageByFund(fundId,page, itemPerPage,specificationConfig,endDate), HttpStatus.OK);
    }
    @GetMapping("page/all")
    public ResponseEntity<ResultListWrapper<SubFundDto>> getSubFundsPage(
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
            @RequestParam(name = "sortField", required = false, defaultValue = "fund.name") String sortField,
            @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
            @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
            @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
            @RequestParam(name = "date", required = false) Long date,
            @RequestParam(name = "applyAccessRights", required = false, defaultValue = "true") boolean applyAccessRights,
            @RequestParam(name = "ruleId", required = false) long ruleId
    ) {


        Date endDate = new Date();
        if(date != null){
            endDate = new Date(date);
        }

        SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
                groupByField, searchTerm);
        return new ResponseEntity<>(
                subFundService.getSubFundsPage(page, itemPerPage,specificationConfig,endDate,applyAccessRights,ruleId), HttpStatus.OK);
    }

    @GetMapping("fund/{fundId}")
    public ResponseEntity<List<SubFundDto>> getSubFundsListByFundId(
            @PathVariable Long fundId
    ) {
        return new ResponseEntity<>(
                subFundService.getSubFundsListByFundId(fundId), HttpStatus.OK);
    }
    @GetMapping("/all")
    public ResponseEntity<List<SubFundDto>> getAllSubFundsList(
    ) {
        return new ResponseEntity<>(
                subFundService.getAllSubFundsList(), HttpStatus.OK);
    }

    @PostMapping("/export")
    public ResponseEntity<DocumentDto> exportSubFundsPage(
            @RequestParam(name = "sortField", required = false, defaultValue = "fund.name") String sortField,
            @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
            @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
            @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
            @RequestParam(name = "date", required = false) Long date,
            @RequestParam(name = "fundId", required = false) Long fundId,
            @RequestBody SubFundExportDto subFundExportDto

    ) {
        Date endDate = new Date();
        if(date != null){
            endDate = new Date(date);
        }
        SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
                groupByField, searchTerm);
        DocumentDto documentDto =
                subFundExportWithVisibilityService.exportSubFunds(
                        specificationConfig, subFundExportDto, endDate,fundId);
        ResponseEntity<DocumentDto> result= new ResponseEntity<>(documentDto, HttpStatus.OK);
        return result;
    }
}
