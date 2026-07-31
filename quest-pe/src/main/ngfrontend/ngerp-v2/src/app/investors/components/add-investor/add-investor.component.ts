import { Component, ComponentFactoryResolver, OnDestroy, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { InvestorsService } from '../../services/investors.service';
import {
  ConfirmationDialogService,
  DynamicWindowComponent,
  INTRO_CONFIG_COMPANY,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_INVESTOR,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import {
  CustomModuleFormDetails,
  Investor,
  Address,
  WindowDisplayConfiguration,
  CustomForm,
  SubModuleScopeEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  EntityEnum,
  CustomSectionDetails,
  CustomTabView,
} from 'models-lib';
import { InvestorDTO } from '../../models/InvestorDTO';
import { AddRelationComponent } from '../add-relation/add-relation.component';
import { Relation } from '../../models/Relation';
import { isNil, isUndefined } from 'lodash';
import { ADD_Relation_CONFIG } from '../../investors.config';
import { Subject } from 'rxjs';
import { AddSummarizedContactComponent } from '../../../utils/components/add-summarized-contact/add-summarized-contact.component';
import { SUMMARIZED_CONTACT_CONFIG } from '../../../utils/components/add-summarized-contact/summarized-contact.config';
import { ADD_COMPANY_CONFIG } from '../../../utils/components/add-company/company.config';
import { SearchService } from '../../../utils/services/search.service';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { CompanyService } from 'src/app/company/services/company.service';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { NotificationService } from 'src/app/utils/services/notification.service';
import { MultipleAddressComponent } from 'src/app/utils/components/multiple-address/multiple-address.component';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { ContactService } from '../../../crm-contact/services/contact.service';
import { FormBuilderService } from 'src/app/custom-form/services/form-builder.service';
import { CustomSearchEntityEnum } from 'utils-lib';
import { GlobalMessageService } from '../../../utils/services/global-message.service';

@Component({
  selector: 'add-investor',
  templateUrl: './add-investor.component.html',
  styleUrls: ['./add-investor.component.css'],
})
export class AddInvestorComponent extends Window implements OnInit, OnDestroy {
  @ViewChild('MultipleAddress', { read: ViewContainerRef, static: true }) multipleAddressContainer: ViewContainerRef;
  multipleAddressComponent: MultipleAddressComponent;
  investorCategories: any[] = [];
  addRelationComponent: DynamicWindowComponent;
  newInvestor: Investor = new Investor();
  relationsList: Relation[] = [];
  colsRelation: any[] = [{ header: 'Name' }, { header: 'Role' }, { header: 'Type' }, { header: 'Fund Name' }];
  submitted: boolean = false;
  addLink: boolean = false;
  websiteLink: string;
  touchedCategory: boolean;
  isDuplicatedShortName: boolean = false;
  isDuplicatedName: boolean = false;
  validCustomFields: boolean = true;
  countries: any = [];
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  customForm: CustomForm;
  searchingList: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.COMPANY, CustomSearchEntityEnum.CONTACT];
  userSearchEntity: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  customFormModuleDetails: CustomModuleFormDetails;
  customSection: CustomSectionDetails;
  customTabView: CustomTabView;
  private destroyed$: Subject<{}> = new Subject();

  constructor(
    private windowConfigService: WindowConfigService,
    private investorsService: InvestorsService,
    private windowService: WindowService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private moduleLoadService: ModuleLoadService,
    private notificationService: NotificationService,
    private companyService: CompanyService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private contactService: ContactService,
    private parameterStorageService: ParameterStorageService,
    private formBuilderService: FormBuilderService,
  ) {
    super();
    /*   this.investorsService.getRelation().subscribe(relation => {
              this.relationsList.push(relation);
              this.newInvestor.relations.push(relation);
              this.addRelationComponent.display = false;
              this.windowService.removeFromActiveWindow(this.addRelationComponent);
          }); */
    /*
                this.investorsService.getCloseWindowNotification()
                    .pipe(
                        takeUntil(this.destroyed$)
                    )
                    .subscribe(destination => {
                        console.log("destroyed")
                        if (destination == 'add investor') {

                             this.investorsService.getRelation().subscribe(relation => {
                                this.relationsList.push(relation);
                                this.newInvestor.relations.push(relation);
                                this.addRelationComponent.display = false;
                                this.windowService.removeFromActiveWindow(this.addRelationComponent);
                            });
                            this.closeAddRelationWindow();
                        }
                    }); */
  }

  async ngOnInit(): Promise<void> {
    await this.getCustomModulesInfo();
    this.customSection = this.customFormModuleDetails.customSections.find(
      (section) => section.sectionName === 'INVESTORS.PROFILE_ITEMS.MAIN' && section.isDynamicSection == false,
    );
    this.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Investor Profile',
    );
    this.getCustomForm();
    this.getInvestorProfileParameters();
    this.newInvestor.status = 'PROSPECTIVE_INVESTOR';
    this.newInvestor.investorOwners = [{ ...this.notificationService.user }];
    if (this.newInvestor.investorOwners != null) {
      this.newInvestor.investorOwners.forEach(
        (investorOwner) => (investorOwner.name = `${investorOwner.firstName} ${investorOwner.lastName}`),
      );
    }
    this.countries = this.getCountryHQ(this.parameterStorageService.companySummaryParameters['countries']);
    this.insertMultipleAddressComponent([]);
  }
  getCustomForm() {
    this.formBuilderService.getFormByCustomTabViewId(this.customTabView.id).subscribe(
      (customForm: CustomForm) => {
        this.customForm = customForm;
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: null,
          fieldSets: [],
        };
      },
    );
  }

  selectDefaultValues() {
    this.investorCategories.forEach((Category: any) => {
      if (Category.defaultValue) {
        this.newInvestor.investorCategory = Category;
      }
    });
  }

  insertMultipleAddressComponent(currentUserAddress: any) {
    this.multipleAddressContainer.clear();
    const factory = this.componentFactoryResolver.resolveComponentFactory(MultipleAddressComponent);
    const component = factory.create(this.multipleAddressContainer.injector);
    this.multipleAddressComponent = component.instance;
    this.multipleAddressComponent.data = { readOnly: false, currentUserAddress };
    this.multipleAddressContainer.insert(component.hostView);
  }

  showLinkSection() {
    this.addLink = true;
    this.websiteLink = this.newInvestor.website != null ? this.newInvestor.website : '';
  }

  saveLink() {
    this.newInvestor.website =
      this.websiteLink.length != 0
        ? this.websiteLink.startsWith('http://') || this.websiteLink.startsWith('https://')
          ? this.websiteLink
          : `http://${this.websiteLink}`
        : null;
    this.addLink = false;
  }

  getInvestorProfileParameters() {
    this.investorsService.getInvestorProfileParameters().subscribe((res) => {
      res['investorCategory'].map((category) => this.investorCategories.push(category));
      this.selectDefaultValues();
    });
  }

  validSave(): boolean {
    console.log(this.newInvestor);
    return (
      !(this.newInvestor.investorEntity.name == '') &&
      !isNil(this.newInvestor.investorEntity) &&
      !this.isDuplicatedName &&
      !isNil(this.newInvestor.investorCategory) &&
      !isNil(this.newInvestor.investorOwners) &&
      this.newInvestor.investorOwners.length != 0 &&
      this.newInvestor.countries.length != 0
    );
  }

  checkAndDeleteEmptyAddress() {
    this.newInvestor.addresses = [];
    if (this.multipleAddressComponent.addresses.length == 0) {
      this.newInvestor.addresses.push(this.multipleAddressComponent.address);
    } else {
      this.multipleAddressComponent.addresses.map((address) => {
        if (!this.isEmptyAddress(address)) this.newInvestor.addresses.push(address);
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

  saveInvestor() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    this.newInvestor.relations = this.relationsList;
    this.checkAndDeleteEmptyAddress();
    this.newInvestor.investorEntityType = this.newInvestor.investorEntity.type;
    document.getElementById('submit').setAttribute('disabled', 'true');
    this.investorsService.updateInvestor(this.newInvestor).subscribe(
      (investor) => {
        let i: InvestorDTO = new InvestorDTO();
        i.convertToInvestorDTO(investor);
        if (investor.investorEntity != null) {
          investor.investorEntity.name = this.newInvestor.investorEntity?.name;
        }
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.INVESTOR,
        );
        this.investorsService.sendUpdateNotification('investor');
        document.getElementById('submit').setAttribute('disabled', 'false');
        this.dataChangeEvent.emit(investor);
        this.closeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.INVESTOR,
        );
        document.getElementById('submit').setAttribute('disabled', 'false');
      },
    );
  }

  addRelation() {
    let windowConf = { ...ADD_Relation_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_INVESTOR.addrelation;
    this.moduleLoadService.originModule = 'InvestorsModule';
    this.windowService
      .openWindowDeprecated(AddRelationComponent, { isContactRelation: false }, windowConf)
      .then((addRelationWindow) => {
        addRelationWindow.onDataChange.subscribe((res) => {
          this.addRelationComponent = addRelationWindow;
          this.relationsList.push(res);
        });
      });
  }

  addSummarizedContact(field) {
    let windowConf = { ...SUMMARIZED_CONTACT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addSummarizedContact;
    this.windowService
      .openWindowDeprecated(
        AddSummarizedContactComponent,
        {
          category: {
            category: 'INVESTOR',
            value: 'INVESTOR',
          },
        },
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
          this.newInvestor.investorEntityType = 'CONTACT';
          entry = {
            id: contact.id,
            name: `${contact.firstName} ${contact.lastName}`,
            type: 'CONTACT',
            category: 'INVESTOR',
          };
          this.newInvestor[field] = entry;
          this.newInvestor[field] = { ...this.newInvestor[field] };
        });
      });
  }

  addOtherCompany(field) {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        {
          category: {
            category: 'INVESTOR',
            value: 'INVESTOR',
          },
          isQuickAddOtherCompany: true,
        },
        this.windowConfigService.createConfig(windowConf, 'Add other company'),
      )
      .then((otherCompanyWindow) => {
        otherCompanyWindow.onDataChange.subscribe((company) => {
          console.log(company);
          this.newInvestor.investorEntityType = 'COMPANY';
          let entry: any = {};
          entry = { id: company.id, name: company.name, type: 'COMPANY' };
          this.newInvestor[field] = entry;
          this.newInvestor[field] = { ...this.newInvestor[field] };
        });
      });
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  sendCloseWindowNotification() {
    this.investorsService.sendCloseWindowNotification('investor');
  }

  ngOnDestroy(): void {
    this.destroyed$.next(true);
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
    cntryHq = this.sortByPropertyName(cntryHq, 'name');
    return cntryHq;
  }

  sortByPropertyName<T>(items: T[], propertyName: keyof T): T[] {
    return items.sort((a, b) => {
      const aValue = a[propertyName];
      const bValue = b[propertyName];

      if (typeof aValue === 'string' && typeof bValue === 'string') {
        return aValue.localeCompare(bValue);
      }

      return 0;
    });
  }

  updateInvestorEntityType(event) {
    this.investorsService.checkInvestorNameExistence(event.name).subscribe((res) => {
      this.isDuplicatedName = res.result;

      if (this.newInvestor.investorEntity.type == 'CONTACT') {
        this.newInvestor.investorEntityType = 'CONTACT';
        this.contactService.getAddressByContact(this.newInvestor.investorEntity.id).subscribe((res) => {
          this.newInvestor.addresses = res;
          this.insertMultipleAddressComponent(this.newInvestor.addresses);
        });
      } else if (this.newInvestor.investorEntity.type == 'COMPANY') {
        this.newInvestor.investorEntityType = 'COMPANY';
        this.newInvestor.addresses = [];
        this.companyService.getAddressByCompany(this.newInvestor.investorEntity.id).subscribe((res) => {
          if (res != null) {
            this.newInvestor.addresses.push(res);
          }

          this.insertMultipleAddressComponent(this.newInvestor.addresses);
        });

        this.companyService.getCompanyType(this.newInvestor.investorEntity.id).subscribe((res) => {
          this.newInvestor.investorCategory = res;
        });
      }
    });
  }

  setInvestorEntity(event) {
    if (event.type == 'OTHER_COMPANY' || event.type == 'INVESTOR_COMPANY') {
      this.newInvestor.investorEntityType = 'COMPANY';
      let entry: any = {};
      entry = { id: event.id, name: event.name, type: 'COMPANY' };
      this.newInvestor.investorCategory = event.companyType;
      this.newInvestor.investorEntity = entry;
      this.newInvestor.investorEntity = { ...this.newInvestor.investorEntity };
    }
  }

  private async getCustomModulesInfo() {
    this.customFormModuleDetails = await this.formBuilderService
      .getCustomFormModuleDetailsByModuleName('INVESTOR')
      .toPromise();
  }
}
