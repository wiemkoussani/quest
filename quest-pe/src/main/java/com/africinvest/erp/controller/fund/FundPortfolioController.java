package com.africinvest.erp.controller.fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.Fund.IFundPortfolioService;
import com.africinvest.erp.service.Investor.IInvestorPortalService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/funds/portfolios")
public class FundPortfolioController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IFundPortfolioService fundPortfolioService;

    private final IInvestorPortalService investorPortalService;

    @PostMapping(value = "/deals")
    public ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> getFilteredFundRaisings(
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "date", required = false) Long calculationDate,
            @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy,
            @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
            @RequestBody DealPortfolioFilterDto filter) {
        ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> portfolios;
        try {
            Date date;
            if (calculationDate == null || calculationDate <= 0) {
                date = new Date();
            } else {
                date = new Date(calculationDate);
            }

            portfolios = new ResponseEntity<>(
                    fundPortfolioService.getFilteredDealPortfolio(
                            page,
                            date,
                            filter,
                            fcy,
                            itemsPerPage
                    ),
                    HttpStatus.OK
            );
        } catch (IllegalStatementException e) {
            logger.error("An error occurred", e);
            portfolios = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return portfolios;
    }

    @PostMapping(value = "/page")
    public ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> getPortfolioPage(
            @RequestParam(name = "page", required = false, defaultValue = "1") int page,
            @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
            @RequestParam(name = "sortField", required = false, defaultValue = "creationDate") String sortField,
            @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
            @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
            @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
            @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy,
            @RequestParam(name = "date", required = false) Long calculationDate,
            @RequestParam(name = "displayedFollowOn", required = false, defaultValue = "false") String displayedFollowOn,
            @RequestParam(name = "portfolioType", required = false, defaultValue = "all") String portfolioType,
            @RequestBody DealPortfolioFilterDto filter) {
        Date date;
        if (calculationDate == null || calculationDate <= 0) {
            date = new Date();
        } else {
            date = new Date(calculationDate);
        }
        PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
        SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
                groupByField, searchTerm);
        try {
            return new ResponseEntity<>(
                    fundPortfolioService.getDealPortfolioPage(filter, pageRequest, specificationConfig, fcy,
                            date, displayedFollowOn, portfolioType), HttpStatus.OK);
        } catch (IllegalStatementException e) {
            logger.error("An error occurred", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = "/investor/{investorId}")
    public ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> getPortfolioByInvestor(@PathVariable Long investorId,
                                                                                                               @RequestParam(name = "page", required = false, defaultValue = "1") int page,
                                                                                                               @RequestParam(name = "date", required = false) Long calculationDate,
                                                                                                               @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy,
                                                                                                               @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
        Date date;
        if (calculationDate == null) {
            date = new Date();
        } else {
            date = new Date(calculationDate);
        }
        ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> responseEntity;
        try {
            responseEntity = new ResponseEntity<>(
                    investorPortalService.getPortfolioByInvestor(page, date, fcy, itemPerPage, investorId),
                    HttpStatus.OK);
        } catch (IllegalStatementException e) {
            logger.error("An error occurred", e);
            responseEntity = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return responseEntity;
    }

    @GetMapping(value = "{investorId}")
    public ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> getPortfolioByInvestorAndFund(
            @PathVariable Long investorId,
            @RequestParam(name = "fundId", required = false, defaultValue = "1") Long fundId,
            @RequestParam(name = "date", required = false) Long calculationDate,
            @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy,
            @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
        searchTerm = "%" + searchTerm + "%";
        Date date;
        if (calculationDate == null) {
            date = new Date();
        } else {
            date = new Date(calculationDate);
        }
        ResponseEntity<ResultListWrapper<DealPortfolioWithPerformanceSimulationDto>> responseEntity;
        try {
            responseEntity = new ResponseEntity<>(
                    investorPortalService.getPortfolioByInvestorByFundId(fundId, date, fcy, searchTerm, investorId),
                    HttpStatus.OK);
        } catch (IllegalStatementException e) {
            responseEntity = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return responseEntity;
    }

}
