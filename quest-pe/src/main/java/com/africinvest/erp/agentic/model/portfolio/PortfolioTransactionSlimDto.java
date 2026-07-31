package com.africinvest.erp.agentic.model.portfolio;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Lightweight DTO for portfolio transactions - only essential fields for AI model clarity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioTransactionSlimDto {

    private String company;
    private String fund;
    private String subFund;
    private String committee;
    private String sector;
    private String instrument;
    private String investmentScope;
    private Double amountInFcy;
    private String currency;
    private String transactionType;
    private String status;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", timezone = "UTC")
    private Date date;
    private String transactionNature;
    private String description;
}
