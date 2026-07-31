import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { ParametersService } from '../../../parameters/services/parameters.service';
import { ParameterTypeEnum } from '../../../parameters/enumerations/ParameterTypeEnum';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { TranslateService } from '@ngx-translate/core';
import { Parameter } from 'models-lib';

@Component({
  selector: 'app-add-contact-category',
  templateUrl: './add-contact-category.component.html',
  styleUrls: ['./add-contact-category.component.css'],
})
export class AddContactCategoryComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  categoryOptions: any[] = [];
  category: any;
  subCategoryOptions: any[] = [];
  subCategory: any;
  submitted: boolean = false;
  translateItems: any;

  constructor(
    sharedService: SharedAuditService,
    private translateService: TranslateService,
    private parameterService: ParametersService,
  ) {
    super(sharedService);
  }

  ngOnInit(): void {
    this.translateService.get(['ESG', 'FUND', 'LINKS', 'TABLE', 'CONTACTS', 'FUND_ITEMS', 'DEAL']).subscribe((res) => {
      this.translateItems = res;
    });
    this.initCategories();
  }

  initCategories() {
    this.categoryOptions = [
      {
        value: 'Company Governance',
        label: 'Company Governance',
        isParameter: true,
        type: ParameterTypeEnum.COMMITTEE_MEMBER,
      },
      {
        value: 'DEAL.STAKEHOLDER',
        label: this.translateItems.DEAL.STAKEHOLDER,
        isParameter: true,
        type: ParameterTypeEnum.DEAL_STAKEHOLDER_ROLE,
      },
      {
        value: 'DEAL.DEAL_ITEMS.SHAREHOLDERS',
        label: this.translateItems.DEAL.DEAL_ITEMS.SHAREHOLDERS,
        isParameter: false,
        type: 'SHAREHOLDER',
      },
      {
        value: 'Company key contact',
        label: 'Company key contact',
        isParameter: false,
        type: 'COMPANY_KEY_CONTACT',
      },
      {
        value: 'Fund Governance',
        label: 'Fund Governance',
        isParameter: false,
        type: 'FUND_GOVERNANCE',
      },
      {
        value: 'Fundraising Agent',
        label: 'Fundraising Agent',
        isParameter: false,
        type: 'FUNDRAISING_AGENT',
      },
      {
        value: 'ESG ',
        label: 'ESG ',
        isParameter: false,
        type: 'ESG',
      },
      {
        value: 'Investor Key Contact',
        label: 'Investor Key Contact',
        isParameter: false,
        type: 'INVESTOR_KEY_CONTACT',
      },
      {
        value: 'Investor',
        label: 'Investor',
        isParameter: false,
        type: 'INVESTOR',
      },
    ];
  }

  getSubCategoriesParameters(selectedCategory) {
    this.parameterService.getParametersByType(selectedCategory.type).subscribe((res: Parameter[]) => {
      this.subCategoryOptions = res.map((param) => {
        return {
          value: param.value,
          label: param.value,
        };
      });
      if (selectedCategory.type == ParameterTypeEnum.DEAL_STAKEHOLDER_ROLE) {
        this.subCategoryOptions.unshift({ value: 'LINKS.DEAL_SOURCE', label: this.translateItems.LINKS.DEAL_SOURCE });
        this.subCategoryOptions.unshift({ value: 'FUND.AUDITOR', label: this.translateItems.FUND.AUDITOR });
      }
    });
  }

  getHardcodedSubCategories(selectedCategory) {
    switch (selectedCategory.type) {
      case 'COMPANY_KEY_CONTACT': {
        this.subCategoryOptions.push({
          value: 'CONTACTS.OPERATIONAL_CONTACTS',
          label: this.translateItems.CONTACTS.OPERATIONAL_CONTACTS,
        });
        this.subCategoryOptions.push({
          value: 'LINKS.COMPANY_MAIN_CONTACT',
          label: this.translateItems.LINKS.COMPANY_MAIN_CONTACT,
        });
        break;
      }
      case 'FUND_GOVERNANCE': {
        this.subCategoryOptions.push({ value: 'FUND.KEY_PERSONS', label: this.translateItems.FUND.KEY_PERSONS });
        this.subCategoryOptions.push({
          value: 'LINKS.FUND_LEGAL_REPRESENTATIVE',
          label: this.translateItems.LINKS.FUND_LEGAL_REPRESENTATIVE,
        });
        this.subCategoryOptions.push({
          value: 'LINKS.FUND_PLACEMENT_AGENT',
          label: this.translateItems.LINKS.FUND_PLACEMENT_AGENT,
        });
        this.subCategoryOptions.push({ value: 'TABLE.SIGNATORY', label: this.translateItems.TABLE.SIGNATORY });
        this.subCategoryOptions.push({ value: 'TABLE.MONITORING', label: this.translateItems.TABLE.MONITORING });
        this.subCategoryOptions.push({ value: 'Administration', label: 'Administration' });
        this.subCategoryOptions.push({ value: 'TABLE.CAPITAL_CALLS', label: this.translateItems.TABLE.CAPITAL_CALLS });
        this.subCategoryOptions.push({ value: 'TABLE.LEGAL', label: this.translateItems.TABLE.LEGAL });
        this.subCategoryOptions.push({
          value: 'FUND.FUND_ITEMS.FUNDRAISING',
          label: this.translateItems.FUND.FUND_ITEMS.FUNDRAISING,
        });
        this.subCategoryOptions.push({
          value: 'TABLE.PROXY_AC_MEMBER',
          label: this.translateItems.TABLE.PROXY_AC_MEMBER,
        });
        this.subCategoryOptions.push({ value: 'TABLE.AC_MEMBER', label: this.translateItems.TABLE.AC_MEMBER });
        this.subCategoryOptions.push({ value: 'AC Composition', label: 'AC Composition' });
        this.subCategoryOptions.push({ value: 'IC Composition', label: 'IC Composition' });
        break;
      }
      case 'FUNDRAISING_AGENT': {
        this.subCategoryOptions.push({ value: 'Fundraising Lead Contact', label: 'Fundraising Lead Contact' });
        this.subCategoryOptions.push({ value: 'Fundraising Placement Agent', label: 'Fundraising Placement Agent' });
        break;
      }
      case 'ESG': {
        this.subCategoryOptions.push({ value: 'ESG.HSE_DIRECTOR', label: this.translateItems.ESG.HSE_DIRECTOR });
        this.subCategoryOptions.push({ value: 'ESG Action Responsible', label: 'ESG Action Responsible' });
        this.subCategoryOptions.push({
          value: 'Value Creation Action Responsible',
          label: 'Value Creation Action Responsible',
        });
        break;
      }
      case 'INVESTOR_KEY_CONTACT': {
        this.subCategoryOptions.push({
          value: 'LINKS.INVESTOR_PLACEMENT_AGENT',
          label: this.translateItems.LINKS.INVESTOR_PLACEMENT_AGENT,
        });
        break;
      }
      case 'SHAREHOLDER': {
        this.subCategoryOptions = [];
        break;
      }
      default: {
        this.subCategoryOptions = [];
      }
    }
  }

  getSubCategories(selectedCategory) {
    this.subCategoryOptions = [];
    this.subCategory = null;

    if (selectedCategory.isParameter) {
      this.getSubCategoriesParameters(selectedCategory);
    } else {
      this.getHardcodedSubCategories(selectedCategory);
    }
  }

  saveCategory() {
    this.submitted = true;
    const isCategoryNotFilled: boolean = this.category == null;
    const isSubCategoryMandatoryAndNotFilled: boolean = this.subCategoryOptions.length > 0 && this.subCategory == null;
    if (isCategoryNotFilled || isSubCategoryMandatoryAndNotFilled) {
      return;
    }

    const data: any = {
      category: this.category.value,
      subCategory: this.subCategoryOptions.length > 0 ? this.subCategory.value : null,
    };
    this.dataChangeEvent.emit(data);
    this.closeEvent.emit();
  }
}
