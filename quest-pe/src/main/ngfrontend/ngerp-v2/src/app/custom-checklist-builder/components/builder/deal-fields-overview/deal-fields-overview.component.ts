import { Component, Input, OnInit } from '@angular/core';
import { noop } from 'rxjs';
import { AboutCompanyParameters, CompanyDetails, CompanyKeyDate, DealDetails, MainTerms } from 'models-lib';
import { AboutTheCompanyService } from 'src/app/pipeline/services/about-the-company.service';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { PipelineService } from 'src/app/pipeline/services/pipeline.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { isNil } from 'lodash';

@Component({
  selector: 'app-deal-fields-overview',
  templateUrl: './deal-fields-overview.component.html',
  styleUrls: ['./deal-fields-overview.component.css'],
})
export class DealFieldsOverviewComponent implements OnInit {
  @Input() overviesFields: any[] = [];
  @Input() deal: any;
  dealUnfilledKeys: any = {};
  dealAndCompanyUnfilledKeys: any[] = [];
  companyUnfilledKeys: any = {};
  dealDetails: DealDetails = new DealDetails();
  isFillMandatoryMode: boolean = true;
  totalByConfig: Map<string, any> = new Map();
  icApprovals: any[] = [];
  iCAproval: any = [];
  subICApproval: any = [];
  dynamicDealMainTerm: any = [];
  allDealDynamicMainTerms: any = [];
  unfilledDealDynamicMainTerms: any = [];
  icApprovalStructure: any[] = [];
  dealICApproval: any[] = [];
  dealMainterms: any[] = [];
  dynamicCompanyKeyDate: any = [];
  companyStatus: any;
  company: CompanyDetails = new CompanyDetails();
  companyLogo: any[] = [];
  items: any[] = [];
  companyKeyDates: CompanyKeyDate[] = [];
  parameters: AboutCompanyParameters = new AboutCompanyParameters();
  constructor(
    private dealCompanyOverviewService: DealCompanyOverviewService,
    private pipelineService: PipelineService,
    private aboutTheCompanyService: AboutTheCompanyService,
    private overviewService: DealCompanyOverviewService,
    public featureToggleService: FeatureToggleService,
  ) {
    this.totalByConfig.set('Fcy', { firstValue: 'eqFcy', secondValue: 'quasiEqFcy', total: 0 });
    this.totalByConfig.set('Lcy', { firstValue: 'eqLcy', secondValue: 'quasiEqLcy', total: 0 });
    this.totalByConfig.set('CoFcy', { firstValue: 'coInvEqFcy', secondValue: 'coInvQuasiEqFcy', total: 0 });
    this.totalByConfig.set('CoLcy', { firstValue: 'coInvEqLcy', secondValue: 'coInvQuasiEqLcy', total: 0 });
    this.totalByConfig.set('FoFcy', { firstValue: 'eqFcy', secondValue: 'quasiEqFcy', total: 0 });
    this.totalByConfig.set('FoLcy', { firstValue: 'eqLcy', secondValue: 'quasiEqLcy', total: 0 });

    this.companyStatus = {
      IDENTIFIED: 'Identified Company',
      PIPELINE: 'Pipeline Company',
      IN_PORTFOLIO: 'In Portfolio Company',
      EXITED: 'Exited Company',
    };
  }

  ngOnInit(): void {
    this.overviesFields.forEach((f) => {
      if (f.mandatoryFieldsEnum != null) this.dealAndCompanyUnfilledKeys.push(f.mandatoryFieldsEnum);
      if (f.relatedFieldSetEnum == 'DEAL_IC_APPROVAL') this.iCAproval.push(f);
      if (f.relatedFieldSetEnum == 'COMPANY_DATES') this.dynamicCompanyKeyDate.push(f);
      if (f.relatedFieldSetEnum == 'DEAL_MAIN_TERMS') this.dynamicDealMainTerm.push(f);
    });
    this.generateKeys();
    this.getParameters();
    this.getDealDetailsByDealId();
    this.getCompany();
  }

  generateKeys(): Promise<any> {
    if (this.dealAndCompanyUnfilledKeys != null) {
      this.dealAndCompanyUnfilledKeys.map((fullKey) => {
        const scope = fullKey.slice(0, fullKey.indexOf('_'));
        const key = fullKey.slice(fullKey.indexOf('_') + 1);
        if (scope == 'AboutDeal') {
          this.dealUnfilledKeys[key] = true;
        } else if (scope == 'AboutCompany') {
          this.companyUnfilledKeys[key] = true;
        }
      });
    }
    return new Promise((resolve, reject) => resolve(null));
  }

  async getDealDetailsByDealId() {
    await this.pipelineService
      .getDealDetailsById(this.deal.id)
      .toPromise()
      .then((dealDetails) => {
        this.dealDetails = Object.assign(new DealDetails(), dealDetails);
        if (this.dealDetails?.dealOwners != null) {
          this.dealDetails.dealOwners.forEach((owner) => {
            owner.fullName = `${owner.firstName} ${owner.lastName}`;
          });
        }
      });
  }

  isCoInvestedDeal() {
    return !isNil(this.dealDetails.investmentType)
      ? this.dealDetails.investmentType.investmentType == 'COINV'
      : false;
  }

  getParameters() {
    this.dealCompanyOverviewService.getIcApprovalInstrumentTypes().subscribe((res) => {
      this.icApprovalStructure = res;
    });
    this.dealCompanyOverviewService.getOverview(this.deal.id).subscribe((res) => {
      this.dealICApproval = res.overviewIcApproval.icApprovals;
      this.deal = res;
      this.dealMainterms = res.overviewMainTerms.mainTerms;
      this.dealCompanyOverviewService.getMainTermsParams().subscribe((res) => {
        this.allDealDynamicMainTerms = res;
        res.forEach((element) => {
          if (this.dynamicDealMainTerm != null && this.dynamicDealMainTerm.find((e) => e.label == element.value)) {
            let mainTerm = new MainTerms();
            mainTerm.mainTermParameter = this.allDealDynamicMainTerms.find((el) => el.value == element.value);
            let mt: any = this.dealMainterms.find((el) => el.mainTermParameter.id == mainTerm.mainTermParameter.id);
            if (mt != undefined) mainTerm.value = mt.value;
            else mainTerm.value = '_';
            this.unfilledDealDynamicMainTerms.push(mainTerm);
          }
        });
      });
      this.getDynamicICApprovalMandatoryField();
    });
  }

  getDynamicICApprovalMandatoryField() {
    let dynamicICApproval: any = [];
    this.icApprovalStructure.forEach((element) => {
      if (this.iCAproval != null && this.iCAproval.find((el) => el.label == element.value)) {
        let obj: any = {
          id: element.id,
          label: `${element.value} (Lcy)`,
          mandatory: false,
          value: this.getLcyICApprovalValue(element.value),
          type: 'ICApproval',
        };
        dynamicICApproval.push(obj);
        let obj2: any = {
          id: element.id,
          label: `${element.value} (Fcy)`,
          mandatory: false,
          value: this.getFcyICApprovalValue(element.value),
          type: 'ICApproval',
        };
        dynamicICApproval.push(obj2);
        element.subInstrumentType.forEach((subICApproval) => {
          let obj: any = {
            id: subICApproval.id,
            label: `${subICApproval.value} (Lcy)`,
            value: this.getLcySubICApprovalValue(subICApproval.value),
            mandatory: false,
            type: 'SubICApproval',
          };
          dynamicICApproval.push(obj);
          let obj2: any = {
            id: subICApproval.id,
            label: `${subICApproval.value} (Fcy)`,
            value: this.getFcySubICApprovalValue(subICApproval.value),
            mandatory: false,
            type: 'SubICApproval',
          };
          dynamicICApproval.push(obj2);
        });
      }
    });
    this.icApprovals = dynamicICApproval;
  }

  getLcyICApprovalValue(value: string) {
    let lcy: number = 0;
    this.dealICApproval.forEach((ic) => {
      if (ic.icApprovalInstrumentType.value == value) lcy = ic.lcyValue;
    });
    return lcy;
  }

  getLcySubICApprovalValue(value: string) {
    let lcy: number = 0;
    this.dealICApproval.forEach((ic) => {
      ic.subIcApprovals.forEach((element) => {
        if (element.subInstrumentType.value == value) lcy = element.lcyValue;
      });
    });
    return lcy;
  }

  getFcyICApprovalValue(value: string) {
    let fcy: number = 0;
    this.dealICApproval.forEach((ic) => {
      if (ic.icApprovalInstrumentType.value == value) fcy = ic.fcyValue;
    });
    return fcy;
  }

  getFcySubICApprovalValue(value: string) {
    let fcy: number = 0;
    this.dealICApproval.forEach((ic) => {
      ic.subIcApprovals.forEach((element) => {
        if (element.subInstrumentType.value == value) fcy = element.fcyValue;
      });
    });
    return fcy;
  }

  getTotal(operation: string, followOnTotal?: boolean) {
    this.totalByConfig.get(operation).total = this.calculateTotal(
      (followOnTotal ? this.dealDetails.followOnDeal : this.dealDetails)[this.totalByConfig.get(operation).firstValue],
      (followOnTotal ? this.dealDetails.followOnDeal : this.dealDetails)[this.totalByConfig.get(operation).secondValue],
    );
  }

  calculateTotal = (firstOperator: number, secondOperator: number): number => {
    return (
      (!isNil(firstOperator) ? firstOperator : 0) +
      (!isNil(secondOperator) ? secondOperator : 0)
    );
  };

  async getCompany() {
    await this.aboutTheCompanyService
      .getCompany(this.deal.id)
      .toPromise()
      .then((res) => {
        this.company.convertToCompany(res);
        this.getCompanyKeyDate();
        this.company.companyLogo != null ? this.companyLogo.push(this.company.companyLogo) : noop();
        if (!isNil(this.company.companyOwners))
          this.company.companyOwners.forEach((owner) => {
            owner.name = `${owner.firstName} ${owner.lastName}`;
          });
      });
  }

  getCompanyKeyDate() {
    this.overviewService.getCompanykeyDateParameters().subscribe((res) => {
      this.items = [];
      this.companyKeyDates = [];
      this.parameters.companyKeyDate = [...res];
      this.parameters.companyKeyDate.map((keyDate) => {
        let companyKeys = this.company.companyKeys.filter((elt) => elt.companyKeyParameter.id == keyDate.id);
        let obj = { id: keyDate.id, label: keyDate.value, value: null, type: keyDate.yearDate ? 'Number' : 'Date' };
        if (companyKeys.length == 0) {
          let companyKeyDate = new CompanyKeyDate();
          companyKeyDate.companyKeyParameter = keyDate;
          this.companyKeyDates.push(companyKeyDate);
        } else {
          companyKeys.map((targetKeyDate) => {
            targetKeyDate.companyKeyParameter.yearDate && !isNil(targetKeyDate.date)
              ? (targetKeyDate.date = targetKeyDate.date.getFullYear())
              : noop();
            this.companyKeyDates.push(targetKeyDate);
            if (!isNil(targetKeyDate.date))
              obj.value = keyDate.yearDate
                ? targetKeyDate.date
                : new Date(targetKeyDate.date).toLocaleDateString('en-US');
          });
        }
        if (this.dynamicCompanyKeyDate && this.dynamicCompanyKeyDate.find((e) => e.label == obj.label) != undefined)
          this.items.push(obj);
      });
    });
  }
}
enum INVESTMENTTYPE {
  COINV = 'COINV',
  INITIALINV = 'INITIALINV',
  CROSSINV = 'CROSSINV',
}
