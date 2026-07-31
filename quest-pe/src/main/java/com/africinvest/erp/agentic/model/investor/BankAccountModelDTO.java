package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankAccountModelDTO {

    private String beneficiaryName;
    private String beneficiaryBank;
    private String ibanNumber;
    private String codeSWIFT;
    private String correspondentBank;
    private String correspondentBankAddress;
    private String correspondentBankCodeSWIFT;

    private String fundName;
    private String vehicleName;
    private String investorName;
}