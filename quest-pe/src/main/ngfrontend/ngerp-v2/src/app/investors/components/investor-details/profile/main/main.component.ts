import {
  AfterViewInit,
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import {
  CustomFormVisibilityMap,
  CustomSectionDetails,
  Investor,
  EntityAuditEnum,
  Address,
  CustomForm,
  SubModuleScopeEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  EntityEnum,
  CustomTabView,
} from 'models-lib';
import { InvestorsService } from '../../../../services/investors.service';
import { isNil } from 'lodash';
import {
  WindowService,
  WindowConfigService,
  ConfirmationDialogService,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_INVESTOR,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_COMPANY,
} from 'window-lib';
import { AddSummarizedContactComponent } from '../../../../../utils/components/add-summarized-contact/add-summarized-contact.component';
import { SUMMARIZED_CONTACT_CONFIG } from '../../../../../utils/components/add-summarized-contact/summarized-contact.config';
import { AddCompanyComponent } from '../../../../../utils/components/add-company/add-company.component';
import { ADD_COMPANY_CONFIG } from '../../../../../utils/components/add-company/company.config';
import { SearchService } from '../../../../../utils/services/search.service';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { RevisionsListComponent } from '../../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../../utils/config/audits.config';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { CompanyService } from 'src/app/company/services/company.service';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { MultipleAddressComponent } from 'src/app/utils/components/multiple-address/multiple-address.component';
import { UpDownBarType } from 'igniteui-angular-excel';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { FormBuilderService } from 'src/app/custom-form/services/form-builder.service';
import { GlobalMessageService } from '../../../../../utils/services/global-message.service';

@Component({
  selector: 'profile-main',
  templateUrl: './main.component.html',
  styleUrls: ['./main.component.css'],
})
export class ProfileMainComponent extends AuditComponent implements OnInit, AfterViewInit {
  @Output() closeEvent: EventEmitter<any> = new EventEmitter<any>();

  @ViewChild('MultipleAddress', { read: ViewContainerRef, static: true }) multipleAddressContainer: ViewContainerRef;
  multipleAddressComponent: MultipleAddressComponent;
  id: number;
  investor: Investor = new Investor();
  investorCategories: any[] = [];
  investorCategory: any;
  submitted: boolean = false;
  addLink: boolean = false;
  dropboxLink: string;
  hasUpdateAccess: boolean;
  isOwner: boolean = true;
  isDuplicatedShortName: any;
  isDuplicatedInstitutionName: any;
  oldShortName: string;
  oldInstitutionName: string;
  countries: any = [];
  validCustomFields: boolean = true;
  revisionId;
  customForm: CustomForm;
  searchingList: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.COMPANY, CustomSearchEntityEnum.CONTACT];
  userSearchEntity: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  customSection: CustomSectionDetails;
  customTabView: CustomTabView;

  constructor(
    sharedService: SharedAuditService,
    private investorsService: InvestorsService,
    private compsonentFactoryResolver: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    public searchService: SearchService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private moduleLoadService: ModuleLoadService,
    private confirmationDialogService: ConfirmationDialogService,
    public featureToggleService: FeatureToggleService,
    private companyService: CompanyService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private parameterStorageService: ParameterStorageService,
    private formBuilderService: FormBuilderService,
  ) {
    super(sharedService);
  }

  async ngOnInit() {
    this.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Investor Profile',
    );
    this.getCustomForm();
    this.investor = this.data.investor;
    console.log(this.data);
    if (this.investor.investorOwners != null) {
      this.investor.investorOwners.forEach(
        (investorOwner) => (investorOwner.name = `${investorOwner.firstName} ${investorOwner.lastName}`),
      );
    }
    this.getInvestorProfileParameters();
    this.insertMultipleAddressComponent();
    this.countries = this.getCountryHQ(this.parameterStorageService.companySummaryParameters['countries']);
  }
  getCustomForm() {
    this.formBuilderService.getFormByCustomTabViewId(this.customTabView.id, this.id).subscribe(
      (customForm: CustomForm) => {
        this.customForm = customForm;
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: null,
          fieldSets: [],
          customFormVisibilityMap: new CustomFormVisibilityMap(),
        };
      },
    );
  }

  insertMultipleAddressComponent() {
    const factory = this.componentFactoryResolver.resolveComponentFactory(MultipleAddressComponent);
    const component = factory.create(this.multipleAddressContainer.injector);
    this.multipleAddressComponent = component.instance;

    this.multipleAddressComponent.data = { readOnly: this.data.readOnly, currentUserAddress: this.investor.addresses };
    this.multipleAddressContainer.insert(component.hostView);
  }

  showLinkSection() {
    this.addLink = true;
    this.dropboxLink = !isNil(this.investor.website) ? this.investor.website : '';
  }

  saveLink() {
    this.investor.website =
      this.dropboxLink.length != 0
        ? this.dropboxLink.startsWith('http://') || this.dropboxLink.startsWith('https://')
          ? this.dropboxLink
          : `http://${this.dropboxLink}`
        : null;
    this.addLink = false;
  }

  getInvestorById() {
    if (isNil(this.data.revisionId)) {
      return this.investorsService.getInvestorById(this.id).toPromise();
    }
    return this.investorsService.getInvestorByIdAtSpecificRevision(this.id, this.data.revisionId).toPromise();
  }

  validSave(): boolean {
    return (
      !isNil(this.investor.investorCategory) &&
      !isNil(this.investor.investorOwners) &&
      this.investor.investorOwners.length > 0 &&
      this.investor.countries.length != 0
    );
  }

  checkAndDeleteEmptyAddress() {
    this.investor.addresses = [];
    if (this.multipleAddressComponent.addresses.length == 0) {
      this.investor.addresses.push(this.multipleAddressComponent.address);
    } else {
      this.multipleAddressComponent.addresses.map((address) => {
        if (!this.isEmptyAddress(address)) this.investor.addresses.push(address);
      });
    }
  }

  isEmptyValue(field) {
    return field === null || field === undefined || field === '';
  }

  isEmptyAddress(address: Address): boolean {
    return (
      this.isEmptyValue(address.address) &&
      this.isEmptyValue(address.type) &&
      this.isEmptyValue(address.city) &&
      this.isEmptyValue(address.country) &&
      this.isEmptyValue(address.state) &&
      this.isEmptyValue(address.zip)
    );
  }

  onSubmit() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }

    this.checkAndDeleteEmptyAddress();
    this.investorsService.updateInvestor(this.investor).subscribe(
      (investor) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.INVESTOR,
        );
        /*this.investorsService.saveKycDocuments(this.investor.documents, this.id).subscribe(
                    documents => {
                    });*/
        this.dataChangeEvent.emit(investor);
        this.closeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.INVESTOR,
        );
      },
    );
  }

  getInvestorProfileParameters() {
    this.investorCategories = [];
    this.investorsService.getInvestorProfileParameters().subscribe((res) => {
      this.investorCategories = res['investorCategory'];
    });
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  cancel() {
    this.closeEvent.emit('close');
  }

  addSummarizedContact(field) {
    let windowConf = { ...SUMMARIZED_CONTACT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addSummarizedContact;
    this.windowService
      .openWindowDeprecated(
        AddSummarizedContactComponent,
        null,
        this.windowConfigService.createConfig(windowConf, 'Add contact'),
      )
      .then((summarizedContactWindow) => {
        summarizedContactWindow.onDataChange.subscribe((contact) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Contact has been saved successfully',
            'Success',
          );
          let entry: any = {};
          entry = { id: contact.id, name: `${contact.firstName} ${contact.lastName}`, type: 'CONTACT' };
          this.investor[field].push(entry);
        });
      });
  }

  addOtherCompany(field) {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        { category: { category: 'OTHER', value: 'Other' }, isQuickAddOtherCompany: true },
        this.windowConfigService.createConfig(windowConf, 'Add other company'),
      )
      .then((otherCompany) => {
        otherCompany.onDataChange.subscribe((company) => {
          let entry: any = {};
          entry = { id: company.id, name: company.name, type: 'OTHER_COMPANY' };
          this.investor[field].push(entry);
        });
      });
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  getCountryHQ(countries: any): any[] {
    let cntryHq: any[] = [];
    countries.map((region) => {
      if (region.active) {
        if (region.subRegions.length != 0) {
          region.subRegions.map((subRegion) => {
            if (subRegion.active) {
              if (subRegion.countries.length != 0) {
                subRegion.countries.map((country) => {
                  if (country.active) {
                    cntryHq.push(country);
                  }
                });
              }
            }
          });
        }
      }
    });
    return cntryHq;
  }

}
