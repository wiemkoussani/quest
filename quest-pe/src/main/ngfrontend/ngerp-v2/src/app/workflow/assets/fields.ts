import { MandatoryFieldsEnum } from 'models-lib';
import { TranslateService } from '@ngx-translate/core';

export class Fields {
  static translateField(field: string, translate: any): any {
    let translatedItem: string;
    translate.get(field).subscribe((translation) => {
      translatedItem = translation;
    });
    return translatedItem;
  }

  public static fields(translate: TranslateService): any {
    let translateData;
    translate.get('FIELDS').subscribe((res) => {
      translateData = res;
    });

    return {
      aboutDealFields: [
        {
          section: translateData.DEAL_PROFILE,
          fields: [
            // {
            //   "label": "Investment Type",
            //   "mandatory": false,
            //   "key": MandatoryFieldsEnum.AboutDeal_investmentType
            // },
            {
              label: 'Investment Entity',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_investmentEntity,
            },
            {
              label: this.translateField('DEAL_AND_COMPANY.FUND_INVESTMENT_SIZE', translate), //"Fund Investment Size (In FCY)",
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_investmentSize,
            },
            {
              label: this.translateField('DEAL_AND_COMPANY.TOTAL_TRANSACTION_SIZE', translate), //"Total Transaction Size (In FCY)",
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_initialTicket,
            },
            {
              label: this.translateField('DEAL_AND_COMPANY.POTENTIAL_FOLLOW_ON', translate), //"Potential Follow-on Invest.(In FCY)",
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_potentialFollowOnInvestment,
            },
            {
              label: translateData.CURRENCY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_currency,
            },
            {
              label: translateData.OPERATION_TYPE,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_operationType,
            },
            {
              label: translateData.DEAL_TEMPERATURE,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_hotDeal,
            },
            {
              label: translateData.DEAL_SUB_STATUS,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_subStatus,
            },
            {
              label: translateData.DEAL_QUALITY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_quality,
            },
          ],
        },
        {
          section: translateData.DEAL_CASH_IN_OUT,
          fields: [
            {
              label: this.translateField('DEAL_AND_COMPANY.CASH_IN', translate), //"Cash in (in K'Fcy)",
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_cashInAmount,
            },
            {
              label: this.translateField('DEAL_AND_COMPANY.CASH_OUT', translate), //"Cash out (in K'Fcy)",
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_cashOutAmount,
            },
          ],
        },
        {
          section: translateData.FINANCIAL_AT_ENTRY,
          fields: [
            {
              label: translateData.AS_OF_DATE,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_asOfDate,
            },
            {
              label: translateData.CURRENCY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_financialsCurrency,
            },
            {
              label: translateData.PRE_MONEY_VALUATION,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_premoneyEval,
            },
            {
              label: translateData.POST_MONEY_VALUATION,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_postmoneyEval,
            },
            {
              label: translateData.SALES,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_sales,
            },
            {
              label: 'EBITDA',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_ebitda,
            },
            {
              label: translateData.NET_INCOME,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_netIncome,
            },
            {
              label: translateData.NET_EQUITY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_netEquity,
            },
            {
              label: translateData.NET_DEBT,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_netDebt,
            },
            {
              label: translateData.TOTAL_ASSETS,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_totalAssets,
            },
            {
              label: translateData.SALARIES,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_salaries,
            },
            {
              label: translateData.NB_OF_EMPLOYEES,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_numberOfEmployees,
            },
          ],
        },
        {
          section: translateData.MAIN_TERMS,
          fields: [
            {
              label: translateData.INVESTMENT_THESIS,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_investmentThesis,
            },
            {
              label: translateData.SOURCING_CONTEXT,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_sourcingContext,
            },
            {
              label: translateData.USE_OF_FUNDS,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_useOfFunds,
            },
            {
              label: translateData.IDENTIFIED_RISK,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_identifiedRisk,
            },
            {
              label: translateData.SOUGHT_TRANSACTION,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_currency,
            },
            {
              label: translateData.DESCRIPTION_APPROVED_TRANSACTION,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_descriptionApprovedTransaction,
            },
          ],
        },
        {
          section: translateData.MULTIPLES_AT_ENTRY,
          fields: [
            {
              label: translateData.SALES,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_turnover,
            },
            {
              label: 'EBITDA',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_multipleEbitda,
            },
            {
              label: 'P/E',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_priceEarning,
            },
            {
              label: 'P/B',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_priceToBook,
            },
            {
              label: translateData.COMMENTS,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_comments,
            },
            {
              label: 'Documents',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_documents,
            },
          ],
        },
        {
          section: translateData.IC_APPROVAL,
          fields: [
            {
              label: translateData.IC_APPROVAL,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_icApproval,
            },
            {
              label: 'Date',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_icApprovalDate,
            },
            {
              label: translateData.EQUITY_IN_LCY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_eqLcy,
            },
            {
              label: translateData.QUASI_EQUITY_IN_LCY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_quasiEqLcy,
            },
            {
              label: translateData.EQUITY_IN_FCY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_eqFcy,
            },
            {
              label: translateData.QUASI_EQUITY_IN_FCY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_quasiEqFcy,
            },
          ],
        },
        {
          section: translateData.OTHER_INFORMATION,
          fields: [
            {
              label: translateData.DEAL_OWNER,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_dealOwners,
            },
            {
              label: translateData.SOURCE_TYPE,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_sourceType,
            },
            {
              label: translateData.SELLER,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_sellers,
            },
            {
              label: translateData.SOURCE_NAME,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_sourceName,
            },
            {
              label: translateData.DROPBOX_LINK,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_dropboxLink,
            },
            {
              label: 'SPV',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutDeal_spv,
            },
          ],
        },
      ],
      aboutCompanyFields: [
        {
          section: translateData.MAIN_INFORMATION,
          fields: [
            {
              label: translateData.NAME,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_name,
            },
            {
              label: translateData.SHORT_NAME,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_shortName,
            },
            {
              label: 'Alias',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_alias,
            },
            {
              label: translateData.PARENT_GROUP,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_parentGroup,
            },
            {
              label: translateData.MONITORING_CATEGORY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_monitoringCategory,
            },
          ],
        },
        {
          section: translateData.REGION,
          fields: [
            {
              label: translateData.OFFICE_IN_CHARGE,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_office,
            },
            {
              label: translateData.COUNTRY_REGION,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_country,
            },
            {
              label: translateData.ADDRESS,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_address,
            },
            {
              label: translateData.COUNTRIES_OF_OPERATION,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_countriesOfOperations,
            },
          ],
        },
        {
          section: translateData.OTHER_INFORMATION,
          fields: [
            {
              label: 'Websites',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_website,
            },
            {
              label: translateData.AUDITORS,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_auditors,
            },
            {
              label: translateData.E_S_CATEGORY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_eAndgCategory,
            },
            {
              label: translateData.LEGAL_FORM,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_legalForm,
            },
          ],
        },
        {
          section: translateData.ACTIVITY,
          fields: [
            {
              label: translateData.SECTOR,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_sectors,
            },
            {
              label: translateData.FINANCIAL_SECTOR,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_financialESGSector,
            },
            {
              label: translateData.AFRICINVEST_SECTOR,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_africinvestSector,
            },
            {
              label: translateData.BUSINESS_DECRIPTION,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_businessDescription,
            },
          ],
        },
        {
          section: translateData.MAIN_FINANCIALS,
          fields: [
            {
              label: translateData.AS_OF_DATE,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_asOfYear,
            },
            {
              label: translateData.CURRENCY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_currency,
            },
            {
              label: translateData.TURNOVER,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_turnover,
            },
            {
              label: translateData.NB_OF_EMPLOYEES,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_numberOfEmployees,
            },
            {
              label: translateData.TOTAL_ASSETS,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_totalAssets,
            },
            {
              label: 'EBITDA',
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_ebitda,
            },
            {
              label: translateData.NET_INCOME,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_netIncome,
            },
            {
              label: translateData.NET_DEBT,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_netDebt,
            },
            {
              label: translateData.EQUITY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_equity,
            },
          ],
        },
        {
          section: translateData.SHAREHOLDING,
          fields: [
            {
              label: translateData.INDICATIVE_SHAREHOLDING,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_shareholdingText,
            },
          ],
        },
        {
          section: 'Dates',
          fields: [
            {
              label: translateData.IDENTIFICATION_YEAR,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_identificationYear,
            },
            {
              label: translateData.DATE_OF_START_ACTIVITY,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_dateOfStartOfActivity,
            },
            {
              label: translateData.INCORPORATION_DATE,
              mandatory: false,
              key: MandatoryFieldsEnum.AboutCompany_incorporationDate,
            },
          ],
        },
      ],
    };
  }
}
