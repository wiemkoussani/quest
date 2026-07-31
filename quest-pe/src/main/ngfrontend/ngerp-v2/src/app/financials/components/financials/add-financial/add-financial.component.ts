import {
  Component,
  OnInit,
  Input,
  ViewChild,
  ViewContainerRef,
  ComponentFactoryResolver,
  EventEmitter,
  Output,
} from '@angular/core';
import { SelectItem } from 'primeng/api';
import { Window } from 'window-lib';
import { BankingFinancialSectorComponent } from '../banking-financial-sector/banking-financial-sector.component';
import { ClassicFinancialSectorComponent } from '../classic-financial-sector/classic-financial-sector.component';
import { InsuranceFinancialSectorComponent } from '../insurance-financial-sector/insurance-financial-sector.component';
import { ReducedClassicFinancialSectorComponent } from '../reduced-classic-financial-sector/reduced-classic-financial-sector.component';
import { isNil, isUndefined } from 'lodash';
import { FinancialService } from 'src/app/financials/services/financial.service';
import { Financial } from 'src/app/financials/models/financial';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { ConfigurationTree } from 'src/app/parameters/models/configuration-tree';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-add-financial',
  templateUrl: './add-financial.component.html',
  styleUrls: ['./add-financial.component.css'],
})
export class AddFinancialComponent extends Window implements OnInit {
  @ViewChild('financialBanking', { read: ViewContainerRef, static: false }) financialBankingContainer: ViewContainerRef;
  @ViewChild('financialClassic', { read: ViewContainerRef, static: false }) financialClassicContainer: ViewContainerRef;
  @ViewChild('reducedFinancialClassic', { read: ViewContainerRef, static: false })
  reducedFinancialClassicContainer: ViewContainerRef;
  @ViewChild('financialInsurance', { read: ViewContainerRef, static: false })
  financialInsuranceContainer: ViewContainerRef;

  public onClose = new EventEmitter<any>();

  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Input() financials: Financial;

  config: ConfigurationTree;

  banking: boolean = false;
  classic: boolean = false;
  reducedClassic: boolean = false;
  insurance: boolean = false;

  sector: any = {};
  currencies: any[];
  financialStatus: any[];
  financialTypes: any[];
  financialSector: SelectItem[];
  years: SelectItem[];

  financialBankingComponent: BankingFinancialSectorComponent;
  financialClassicComponent: ClassicFinancialSectorComponent;
  financialInsuranceComponent: InsuranceFinancialSectorComponent;
  reducedFinancialClassicComponent: ReducedClassicFinancialSectorComponent;

  dealId: number;
  companyId: number;
  nextFinancialId: number = null;
  previousFinancialId: number = null;
  submitted: boolean = false;

  constructor(
    private financialService: FinancialService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
    private moduleLoadService: ModuleLoadService,
  ) {
    super();
  }

  ngOnInit() {
    this.onClose.subscribe(() => {
      this.closeEvent.emit();
    });
    this.dealId = this.data.dealId;
    this.companyId = this.data.companyId;

    this.sector =
      !isNil(this.data.financialSector) && this.data.isEdit == true ? this.data.financialSector : { value: '' };
    if (this.data.isEdit) {
      this.financialService.getFinancialOverview(this.data.id).subscribe((res) => {
        this.nextFinancialId = res['nextFinancialId'] != res['id'] ? res['nextFinancialId'] : null;
        this.previousFinancialId = res['previousFinancialId'] != res['id'] ? res['previousFinancialId'] : null;
      });
    }
    this.getParameters();
    this.years = [];
    for (let index = 2027; index >= 1970; index--) {
      this.years.push({ label: index.toString(), value: index.toString() });
    }
    this.financials = new Financial();
    if (this.data.isEdit == true) {
      let yearObj: any = { label: this.data.year.toString(), value: this.data.year.toString() };
      this.data.year = yearObj;
    }
    if (!isNil(this.data.financialType)) {
      this.changeView(this.data.financialType);
      if (this.banking) this.insertFinancialBankingComponent();
      if (this.classic) {
        this.insertFinancialClassicComponent();
        this.insertReducedFinancialClassicComponent();
      }
      if (this.insurance) this.insertFinancialInsuranceComponent();
      if (this.reducedClassic) {
        this.insertFinancialClassicComponent();
        this.insertReducedFinancialClassicComponent();
      }
    } else {
      this.insertFinancialBankingComponent();
      this.insertFinancialClassicComponent();
      this.insertFinancialInsuranceComponent();
      this.insertReducedFinancialClassicComponent();
    }
  }

  getParameters() {
    if (!isNil(this.dealId)) {
      this.financialService.getParameters(this.dealId).subscribe((conf) => {
        this.config = conf;
        this.currencies = [];
        this.config['currencies'].map((element) => {
          this.currencies.push(element);
        });
        this.financialStatus = [];
        this.config['financialStatus'].forEach((element) => {
          this.financialStatus.push(element);
        });
        this.financialTypes = [];
        this.config['financialType'].forEach((element) => {
          this.financialTypes.push(element);
        });
        if (this.data.isEdit != true) {
          this.sector = !isNil(conf['financialSector']) ? conf['financialSector'] : { value: '' };
        }
      });
    } else {
      this.financialService.getParametersByCompany(this.companyId).subscribe((conf) => {
        this.config = conf;
        this.currencies = [];
        this.config['currencies'].map((element) => {
          this.currencies.push(element);
        });
        this.financialStatus = [];
        this.config['financialStatus'].forEach((element) => {
          this.financialStatus.push(element);
        });
        this.financialTypes = [];
        this.config['financialType'].forEach((element) => {
          this.financialTypes.push(element);
        });
        if (this.data.isEdit != true) {
          this.sector = !isNil(conf['financialSector']) ? conf['financialSector'] : { value: '' };
        }
      });
    }
  }

  loadFinancial(parameter: string) {
    let financialId: number = parameter.toLowerCase() == 'previous' ? this.previousFinancialId : this.nextFinancialId;
    this.financialService.getFinancialOverview(financialId).subscribe((res) => {
      this.data = new Financial();
      this.data.id = res['id'];
      this.sector = res['financialSector'];
      this.data.currency = res['currency'];
      this.data.financialStatus = res['financialStatus'];
      this.data.financialType = res['financialType'];
      this.data.comment = res['comment'];
      this.data.company = res['company'];
      this.data.consolidated = res['consolidated'];
      this.data.entryOrExit = res['entryOrExit'];
      this.data.documents = res['documents'];
      this.data.isEdit = true;
      let yearObj: any = { label: '', value: '' };
      yearObj.label = res['year'];
      yearObj.value = res['year'];
      this.data.year = yearObj;
      this.changeView(this.data.financialType);
      if (this.banking) {
        this.financialBankingContainer.detach();
        this.insertFinancialBankingComponent();
      }
      if (this.classic) {
        this.financialClassicContainer.detach();
        this.reducedFinancialClassicContainer.detach();
        this.insertFinancialClassicComponent();
        this.insertReducedFinancialClassicComponent();
      }
      if (this.insurance) {
        this.financialInsuranceContainer.detach();
        this.insertFinancialInsuranceComponent();
      }
      if (this.reducedClassic) {
        this.financialClassicContainer.detach();
        this.reducedFinancialClassicContainer.detach();
        this.insertFinancialClassicComponent();
        this.insertReducedFinancialClassicComponent();
      }
      this.financialService.getFinancialOverview(this.data.id).subscribe((res) => {
        this.nextFinancialId = res['nextFinancialId'] != res['id'] ? res['nextFinancialId'] : null;
        this.previousFinancialId = res['previousFinancialId'] != res['id'] ? res['previousFinancialId'] : null;
      });
    });
  }

  changeView(object: any) {
    switch (this.sector.value) {
      case 'Classic':
        this.banking = false;
        this.insurance = false;
        if (object.reduced) {
          this.reducedClassic = true;
          this.classic = false;
        } else {
          this.reducedClassic = false;
          this.classic = true;
        }
        break;
      case 'Banking':
        this.reducedClassic = false;
        this.classic = false;
        this.banking = true;
        this.insurance = false;
        break;
      case 'Insurance':
        this.reducedClassic = false;
        this.classic = false;
        this.banking = false;
        this.insurance = true;
        break;

      default:
        break;
    }
  }

  insertFinancialBankingComponent() {
    this.moduleLoadService.loadModule(BankingFinancialSectorComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(BankingFinancialSectorComponent);
      const component = factory.create(this.financialBankingContainer.parentInjector);
      component.instance.financial = this.data;
      component.instance.close = this.onClose;
      this.financialBankingComponent = component.instance;
      this.financialBankingComponent.dataChangeEvent.subscribe(() => {
        this.dataChangeEvent.emit();
      });
      this.financialBankingContainer.insert(component.hostView);
    });
  }

  insertFinancialClassicComponent() {
    this.moduleLoadService.loadModule(ClassicFinancialSectorComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(ClassicFinancialSectorComponent);
      const component = factory.create(this.financialClassicContainer.parentInjector);
      component.instance.financial = this.data;
      component.instance.close = this.onClose;
      this.financialClassicComponent = component.instance;
      this.financialClassicComponent.dataChangeEvent.subscribe(() => {
        this.dataChangeEvent.emit();
      });
      this.financialClassicContainer.insert(component.hostView);
    });
  }

  insertFinancialInsuranceComponent() {
    this.moduleLoadService.loadModule(InsuranceFinancialSectorComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(InsuranceFinancialSectorComponent);
      const component = factory.create(this.financialInsuranceContainer.parentInjector);
      component.instance.financial = this.data;
      component.instance.close = this.onClose;
      this.financialInsuranceComponent = component.instance;
      this.financialInsuranceComponent.dataChangeEvent.subscribe(() => {
        this.dataChangeEvent.emit();
      });
      this.financialInsuranceContainer.insert(component.hostView);
    });
  }

  insertReducedFinancialClassicComponent() {
    this.moduleLoadService.loadModule(ReducedClassicFinancialSectorComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(ReducedClassicFinancialSectorComponent);
      const component = factory.create(this.reducedFinancialClassicContainer.parentInjector);
      component.instance.financial = this.data;
      component.instance.close = this.onClose;
      this.reducedFinancialClassicComponent = component.instance;
      this.reducedFinancialClassicComponent.dataChangeEvent.subscribe(() => {
        this.dataChangeEvent.emit();
      });
      this.reducedFinancialClassicContainer.insert(component.hostView);
    });
  }

  onClear(field: string) {
    switch (field) {
      case 'Currency': {
        this.data.currency = null;
        break;
      }
      case 'FinancialStatus': {
        this.data.financialStatus = null;
        break;
      }
      case 'Year': {
        this.data.year = null;
        break;
      }
      case 'FinancialType': {
        this.data.financialType = null;
        break;
      }
    }
  }

  validSave(): boolean {
    return (
      !isNil(this.data.currency) &&
      !isNil(this.data.year) &&
      !isNil(this.data.financialType) &&
      this.sector.value.length != 0
    );
  }

  saveFinancial(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    let generalInfos: any = {};
    generalInfos.financialId = this.data.id;
    generalInfos.financialSector = this.sector;
    generalInfos.company = this.data.company;
    generalInfos.consolidated = this.data.consolidated;
    generalInfos.currency = this.data.currency;
    generalInfos.financialStatus = this.data.financialStatus;
    generalInfos.financialType = this.data.financialType;
    generalInfos.year = this.data.year;
    generalInfos.entryOrExit = this.data.entryOrExit;
    generalInfos.comment = this.data.comment;
    generalInfos.documents = [...this.data.documents];
    if (this.reducedClassic) {
      this.reducedFinancialClassicComponent.saveFinancialClassic(this.dealId, this.companyId, generalInfos);
    }
    if (this.classic) {
      this.financialClassicComponent.saveFinancialClassic(this.dealId, this.companyId, generalInfos);
    }
    if (this.banking) {
      this.financialBankingComponent.saveFinancialBanking(this.dealId, this.companyId, generalInfos);
    }
    if (this.insurance) {
      this.financialInsuranceComponent.saveFinancialInsurance(this.dealId, this.companyId, generalInfos);
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
}
