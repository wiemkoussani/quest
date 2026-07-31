import {
  Component,
  OnInit,
  ComponentFactoryResolver,
  ViewChild,
  ViewContainerRef,
  Output,
  EventEmitter,
  Input,
  ɵConsole,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { InvestorsService } from 'src/app/investors/services/investors.service';
import { Company } from '../../../investors/models/Company';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { NotificationStatusEnum, WindowDisplayConfiguration } from 'models-lib';
import { PARENT_GROUP_TYPES } from './company.config';
import { Observable } from 'rxjs';
import { UsersService } from 'src/app/user-management/services/users.services';
import { rawListeners } from 'process';
import { DateAdapter } from 'angular-calendar';
import { FeatureToggleService } from '../../services/feature-toggle.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../services/shared-audit.service';
import { GlobalMessageService } from '../../services/global-message.service';

@Component({
  selector: 'add-company',
  templateUrl: 'add-company.component.html',
  styleUrls: ['add-company.component.css'],
})
export class AddCompanyComponent extends AuditComponent implements OnInit {
  @Input() data;
  @Output() success: EventEmitter<any> = new EventEmitter();
  @Output() error: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Output() original: EventEmitter<any> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();

  @Output() submit: EventEmitter<any> = new EventEmitter();
  searchParentGroup: any;

  companyTypes: any[] = [];
  filteredTypes: any[] = [''];
  countries: any[] = [];
  countryData: any[] = [];
  investorCountryValid: boolean = false;
  displayAdd: boolean = false;
  newCompany: Company = new Company();
  parentGroupe: any;
  selectedType: any;
  isOverlayPanel: boolean = false;
  submitted = false;
  infoDetails: any;
  windowDisplayConfig: WindowDisplayConfiguration;
  parentGroupTypes: string[] = [];
  requiredParentGroupe: boolean = false;
  alreadyExists: boolean;
  isDuplicatedName: any;
  constructor(
    private globalMessageService?: GlobalMessageService,
    sharedService?: SharedAuditService,
    private renderer?: Renderer2,
    private elementRef?: ElementRef,
    private investorsService?: InvestorsService,
    private componentFactoryResolver?: ComponentFactoryResolver,
    public searchService?: SearchService,
    private usersService?: UsersService,
    public featureToggleService?: FeatureToggleService,
  ) {
    super(sharedService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit() {
    this.getCompanyParameters();
    console.log('data==>', this.data);
    if (!isNil(this.data)) {
      // if (this.data.isEditMode) {
      this.newCompany.name = this.data.name;
      this.newCompany.countries = this.data.countries;
      this.newCompany.telephones = this.data.telephones;
      this.newCompany.email = this.data.email;
      this.newCompany.address = this.data.address;
      this.selectedType = this.data.type;
      this.infoDetails = {};
      this.newCompany.parentGroup = this.data.parentGroup;
      if (!isNil(this.newCompany.parentGroup))
        this.newCompany.parentGroupType = (
          this.newCompany.parentGroup.type[0].toUpperCase() + this.newCompany.parentGroup.type.slice(1).toLowerCase()
        ).replace('_', ' ');
      //if(!isNil(this.newCompany.parentGroup))this.setParentGroupType(this.newCompany.parentGroupType)
      // }
    }
    this.getParentGroupTypes();
  }

  setTypes() {
    this.selectedType = this.newCompany.type;
    this.newCompany.parentGroupType = this.newCompany.parentGroup.type;
  }

  validateEmail(): boolean {
    let isValid: boolean = true;
    if (this.newCompany.email != null) {
      if (this.newCompany.email.length > 0) {
        this.usersService.checkValidUserEmail(this.newCompany.email).subscribe((res) => {
          this.alreadyExists = res.alreadyExists;
          isValid = !this.alreadyExists;
        });
      }
    }
    return isValid;
  }

  validateMail() {
    if (this.newCompany.email != null && this.newCompany.email.length > 0) {
      var re =
        /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
      return re.test(String(this.newCompany.email).toLowerCase());
    }
    return true;
  }

  getCompanyParameters() {
    this.investorsService.getCompanyParameters().subscribe((res) => {
      res.types.map((t) => this.companyTypes.push(t));
    });
  }

  filter(event) {
    this.filteredTypes = [];
    this.companyTypes
      .filter((t) => t.value.toLowerCase().includes(event.query.toLowerCase()))
      .map((t) => {
        let entry: any = {};
        entry.value = t.value;
        entry.original = t;
        this.filteredTypes.push(entry);
      });
  }

  validateNameExistence() {
    if (!isNil(this.newCompany.name))
      this.investorsService.checkOtherCompanyNameExistence(this.newCompany.name).subscribe((res) => {
        this.isDuplicatedName = res.result;
      });
  }

  validSave(): boolean {
    this.parentGroupe = this.newCompany.parentGroup;
    if (
      !isNil(this.newCompany.parentGroupType) &&
      (isNil(this.newCompany.parentGroup) || this.parentGroupe == '')
    ) {
      this.requiredParentGroupe = true;
    } else {
      this.requiredParentGroupe = false;
    }
    return (
      !isNil(this.newCompany.name) &&
      !isNil(this.newCompany.type) &&
      !isNil(this.newCompany.countries) &&
      this.newCompany.countries.length != 0 &&
      this.newCompany.name != '' &&
      this.validateEmail() &&
      this.validateMail() &&
      !this.isDuplicatedName &&
      !this.requiredParentGroupe
    ); //this.investorCountryValid
  }
  onSubmit(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Company name field may contain code injection',
        'Code Injection',
      );
      return;
    }
    if (this.selectedType.original) {
      this.newCompany.type = this.selectedType.original;
    } else {
      this.newCompany.type = this.selectedType;
    }
    if (this.data) {
      //if (this.data.isEditMode) {
      this.newCompany.id = this.data.id;
      //}
    }
    this.investorsService.addOtherCompany(this.newCompany).subscribe(
      (company) => {
        this.dataChangeEvent.emit(company);
        this.closeEvent.emit();
      },
      (error) => {
        this.error.emit('error');
      },
    );
  }
  onSelectedPhone(phoneList: any) {
    this.newCompany.telephones = [...phoneList.phones];
    this.newCompany.deletedInfos = [...phoneList.deletedPhones];
  }

  getParentGroupTypes() {
    this.parentGroupTypes = PARENT_GROUP_TYPES;
    this.searchParentGroup = this.searchService.searchInvestorsCompaniesOtherCompanies;
  }

  getParentGroupType(event) {
    this.newCompany.parentGroup = null;
    if (this.newCompany.parentGroupType == 'Company') {
      this.searchParentGroup = this.searchService.searchCompanies;
    } else if (this.newCompany.parentGroupType == 'Investor') {
      this.searchParentGroup = this.searchService.searchInvestors;
    } else if (this.newCompany.parentGroupType == 'Other company') {
      this.searchParentGroup = this.searchService.foundOtherCompanies;
    } else this.searchParentGroup = this.searchService.searchInvestorsCompaniesOtherCompanies;
  }

  setParentGroupType(event) {
    if (event.type[0] == 'C') {
      this.newCompany.parentGroupType = 'Company';
    } else if (event.type[0] == 'I') {
      this.newCompany.parentGroupType = 'Investor';
    } else {
      this.newCompany.parentGroupType = 'Other company';
    }
  }
}
