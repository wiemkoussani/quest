import {
  ChangeDetectorRef,
  Component,
  ComponentFactoryResolver,
  ElementRef,
  OnDestroy,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { DomSanitizer, SafeUrl } from '@angular/platform-browser';
import {
  ComponentIdentifierForVisibilityEnum,
  Contact,
  EntityAuditEnum,
  EntityEnum,
  Investor,
  NotificationStatusEnum,
  NotificationTypeEnum,
  PageQuery,
  TagParameters,
} from 'models-lib';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_COMPANY,
  INTRO_CONFIG_CONTACT,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PIPELINE,
  WindowConfig,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { PrimeNGConfig, SelectItem } from 'primeng/api';
import { PermissionService } from '../../../utils/services/permission.service';
import { ContactGrid } from 'src/app/crm-contact/models/ContactGrid';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { AddActivityComponent } from 'src/app/crm-activity/components/add-activity/add-activity.component';
import { AddSummarizedContactComponent } from 'src/app/utils/components/add-summarized-contact/add-summarized-contact.component';
import { Deal } from 'src/app/pipeline/models/Deal';
import { SearchService } from 'src/app/utils/services/search.service';
import { FilterContact } from '../../models/filterContact';
import { ADD_ACTIVITY_CONFIG } from '../../../crm-activity/crm-activity.config';
import { ADD_COMPANY_CONFIG } from '../../../utils/components/add-company/company.config';
import { SUMMARIZED_CONTACT_CONFIG } from '../../../utils/components/add-summarized-contact/summarized-contact.config';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { ContactConverter } from '../../converter/contact-converter';
import {
  AuditComponent,
  CategoriesTreeDirective,
  ContentUtil,
  FilterService,
  ImgUtilsService,
  LARGE,
  SearchableEntityEnum,
  TableDirective,
} from 'utils-lib';
import { isNil } from 'lodash';
import { noop, Observable, Subject } from 'rxjs';
import { shareReplay, switchMap, takeUntil } from 'rxjs/operators';
import { UntypedFormBuilder } from '@angular/forms';
import { TableConfig } from '../../crm-contacts.config';
import { TableUtil } from 'src/app/utils/models/table-util';
import { ContactTypesEnum } from '../../models/ContactTypes';
import { UploadService } from 'src/app/utils/services/upload.service';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { ContactDetailsComponent } from '../contact-details/contact-details.component';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { ContactLinkType } from '../../models/contactLinkType-enum';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { MassMailingWizardComponent } from 'src/app/crm-mailing/components/mass-mailing-wizard/mass-mailing-wizard.component';
import { ContactHistoryComponent } from '../contact-history/contact-history.component';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import { AddKeyContactComponent } from '../../../pipeline/components/deal-details/profile/deal-key-contacts/add-key-contact/add-key-contact.component';
import { TableColumn } from '../../../utils/models/table-column';
import { CurrentSubscriptionServiceDestroyer } from '../../../utils/services/rxjs-subscription-cleaner/current-subscription-service-destroyer.service';

import { OverlayPanel } from 'primeng/overlaypanel';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { DynamicCategory } from '../../models/dynamic-category';
import { ParametersService } from '../../../parameters/services/parameters.service';
import { Item } from 'src/app/utils/components/process-items/ordered-items.component';
import { ExportBackendService } from '../../../utils/services/export/export.backend.service';
import { Operations } from '../../../utils/components/downloading-file/waiting-state.component';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { CompanyService } from '../../../company/services/company.service';
import { ContactTypeComponent } from '../../../utils/components/contact-type/contact-type.component';
import { EntityComponentBuilderService } from '../../../utils/services/entity-component-builder.service';
import { ClickableColumnsFormPickerService } from '../../../utils/services/table/clickable-columns-form-picker.service';
import { SavedSearchService } from '../../../utils/modules/saved-search/services/saved-search.service';
import { CountryTreeComponent } from '../../../utils/components/country-tree/country-tree.component';
import { CategoryTreeComponent } from '../../../utils/components/category-tree/category-tree.component';
import { formControlProperty } from '../../../utils/models/table/form-control-property';
import { FilterCalculatorService } from '../../../utils/services/table/filterCalculator';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { Sidebar } from 'primeng/sidebar';
import { ScrollUpService } from 'src/app/utils/services/scroll-up.service';

@Component({
  selector: 'app-contact-window',
  templateUrl: './contact-window.component.html',
  styleUrls: ['./contact-window.component.css'],
  providers: [CurrentSubscriptionServiceDestroyer],
})
export class ContactWindowComponent extends AuditComponent implements OnInit, OnDestroy {
  @ViewChild('container', { read: ViewContainerRef, static: true }) TableColumEditorContainer: ViewContainerRef;
  @ViewChild('AddActivity', { read: ViewContainerRef, static: true }) addActivityContainerRef: ViewContainerRef;
  @ViewChild('savedSearchComponent') savedSearchComponent: SavedSearchComponent;
  @ViewChild('contactTypeTreeComponent') contactTypeComponent!: ContactTypeComponent;
  @ViewChild('countryTreeComponent') countryTreeComponent!: CountryTreeComponent;
  @ViewChild('categoryTreeComponent') categoryTreeComponent!: CategoryTreeComponent;

  @ViewChild('sidebarRef') sidebarRef!: Sidebar;
  Operations = Operations;
  tableDirective: TableDirective;
  contacts: ContactGrid[] = [];
  contactsFilterForm = this.fb.group({
    firstName: '',
    lastName: '',
    employedBy: [[]],
    types: [[]],
    locations: [[]],
    relatedTo: [[]],
    relatedCompanyInvestor: [[]],
    tags: [[]],
    categories: [[]],
    investorContacts: false,
    readOnly: false,
    entityId: null,
    revisionId: null,
    jobTitles: [[]],
    officesInCharge: [[]],
    linkedTo: [[]],
    otherJobTitle: '',
    mainContactsByCompanies: [],
    ruleId: -1,
    applyAccessRights: true,
  });
  tagParam: TagParameters = new TagParameters();
  jobTitlesValue: any[] = [];
  defaultType: string;
  contactconverter: ContactConverter;
  tableMode: boolean = true;
  types: SelectItem[];
  investorType: any;
  prospectType: any;
  portfolioCompaniesType: any;
  identifiedType: any;
  exitedType: any;
  isCrmContact: boolean;
  investor: Investor;
  deal: Deal;
  company: any;
  isByDeal: boolean;
  tableUtil = new TableUtil(
    this.contactService.loadContacts,
    this.contactService.getContactsTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  contactsFilter: FilterContact;
  uploadOn: boolean = false;
  currentPage: number = 1;
  totalRecords: number;
  relatedToParam: RelatedToParameters;
  displaySearch: boolean;
  destroyed$: Subject<{}> = new Subject();

  componentName: any;
  title: string = '';

  categories: any[] = [];
  isOtherJob: boolean = false;
  isAddKeyContact: boolean = false;
  items: any;
  contactTemplates: TableColumn[] = [];
  translatePipe: TranslatePipe = new TranslatePipe(this.translateService, this.cdr);
  selectedNodes: any;
  categorySubCategory: DynamicCategory[] = [];
  translateItems: any;
  categoryOptions: any[] = [];
  categs: any[] = [];
  selectedOptions: any[] = [];
  officesInCharge: any[] = [];
  maxCategoryId: number = 0;
  waitingForExport = false;
  searchEntitiesForLinkedTo: SearchableEntityEnum[] = [SearchableEntityEnum.FUND];
  cache: Map<number, SafeUrl> = new Map<number, SafeUrl>();
  profilePictureObservables = new Map<number, Observable<SafeUrl>>();
  filterFormUpdaterSubject: Subject<boolean> = new Subject();
  pageLoaderSubject: Subject<boolean> = new Subject();
  totalOfFilteredElements = 0;
  currentSavedSearchName = '';
  linkedToModel = [];

  formControlProperties: formControlProperty[] = [
    { name: 'firstName', isPresent: false, value: 'First Name', content: [], field: null },
    { name: 'lastName', isPresent: false, value: 'Last Name', content: [], field: null },
    { name: 'employedBy', isPresent: false, value: 'Employed By', content: [], field: 'name' },
    { name: 'linkedTo', isPresent: false, value: 'Linked To', content: [], field: 'value' },
    { name: 'otherJobTitle', isPresent: false, value: 'Other Job Title', content: [], field: null },
    { name: 'tags', isPresent: false, value: 'Tags', content: [], field: 'name' },
    { name: 'categories', isPresent: false, value: 'Categories', content: [], field: 'value' },
    { name: 'officesInCharge', isPresent: false, value: 'Offices In Charge', content: [], field: 'officeName' },
    { name: 'types', isPresent: false, value: 'Types', content: [], field: 'value' },
    { name: 'jobTitles', isPresent: false, value: 'Job Titles', content: [], field: 'value' },
    { name: 'locations', isPresent: false, value: 'Locations', content: [], field: 'name' },
    { name: 'relatedTo', isPresent: false, value: 'Related To', content: [], field: 'name' },
  ];
  protected readonly ContentUtil = ContentUtil;

  constructor(
    private primengConfig: PrimeNGConfig,
    private entityComponentBuilderService: EntityComponentBuilderService,
    private savedSearchService: SavedSearchService,
    private companyService: CompanyService,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private exportBackendService: ExportBackendService,
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    private fb: UntypedFormBuilder,
    private componentFactoryResolver: ComponentFactoryResolver,
    private sanitizer: DomSanitizer,
    private contactService: ContactService,
    private windowService: WindowService,
    public searchService: SearchService,
    private uploadService: UploadService,
    private permissionService: PermissionService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private moduleLoadService: ModuleLoadService,
    public globalDeleteService: GlobalDeleteService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private filterService: FilterService,
    public featureToggleService: FeatureToggleService,
    protected parameterStorageService: ParameterStorageService,
    private globalMessageService: GlobalMessageService,
    private destroyer: CurrentSubscriptionServiceDestroyer,
    private cdr: ChangeDetectorRef,
    private clickableColumnsFormPickerService: ClickableColumnsFormPickerService,
    private parameterService: ParametersService,
    private imgUtilsService: ImgUtilsService,
    private filterCalculatorService: FilterCalculatorService,
    private accessRightService: AccessRightsService,
    private scrollUpService: ScrollUpService,
  ) {
    super(sharedService);
    this.contactconverter = new ContactConverter();
    this.relatedToParam = new RelatedToParameters();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  convertNodeToContactCategory(categorySubCategory) {
    let categoriesToFilterWith = [];
    if (categorySubCategory)
      categorySubCategory.forEach((node) => {
        if (node && !node.parent) {
          if (!this.isParentCategoryExist(categoriesToFilterWith, node.value)) {
            let category: DynamicCategory = new DynamicCategory();
            category.category = node.value;
            categoriesToFilterWith.push(category);
          }
        } else if (node && node.parent) {
          this.addOrUpdateSubCategory(categoriesToFilterWith, node.parent.value, node.value);
        }
      });
    return categoriesToFilterWith;
  }

  isParentCategoryExist(categorySubCategory, parentLabel) {
    return categorySubCategory.some((category) => category.category === parentLabel);
  }

  addOrUpdateSubCategory(categorySubCategory, parentLabel, subLabel) {
    let existingCategory: DynamicCategory = categorySubCategory.find((category) => category.category === parentLabel);
    if (existingCategory) {
      // If subcategory already exists, don't add it again
      if (!existingCategory.subCategory.includes(subLabel)) {
        existingCategory.subCategory.push(subLabel);
      }
    } else {
      // If parent category doesn't exist, create new and add subcategory
      let newCategory = new DynamicCategory();
      newCategory.category = parentLabel;
      newCategory.subCategory = [subLabel];
      categorySubCategory.push(newCategory);
    }
  }

  isDuplicate(newCategory) {
    return this.categorySubCategory.some(
      (category) =>
        category.category === newCategory.category &&
        (category.subCategory === newCategory.subCategory || (!newCategory.subCategory && !category.subCategory)),
    );
  }

  ngOnInit() {
    this.contactsFilterForm.valueChanges.subscribe((res) => {
      console.log(this.contactsFilterForm);
    });
    this.contactTemplates = TableConfig.getContactsTableColumns(this.featureToggleService);
    this.initButtons().then();
    this.contactService.readOnly = this.data.readOnly;
    this.contactService.revisionId = this.data.revisionId;
    this.contactService.entityId = this.data.isDealRBAC ? this.data.deal.company.id : this.data.id;
    this.initializeRelatedToParam();
    this.initializeFilter();
    this.contactsFilter = new FilterContact(this.contactsFilterForm.value);
    this.contactService.filter.next(this.contactsFilter);
    this.primengConfig.ripple = true;

    this.contactService.getContactParameters().subscribe((res) => {
      this.jobTitlesValue = res['jobTitles'];
      this.officesInCharge = res['offices'];
    });
    this.onPageReload();
    this.onFilterFormUpdate();

    this.types = this.parameterStorageService.contactFilterParameters['types'];
    this.types.map((type) => {
      if (type['value'] == 'Investor') this.investorType = type;
      else if (type['value'] == 'PIPELINE') this.prospectType = type;
      else if (type['value'] == 'IN_PORTFOLIO') this.portfolioCompaniesType = type;
      else if (type['value'] == 'IDENTIFIED') this.identifiedType = type;
      else if (type['value'] == 'EXITED') this.exitedType = type;
    });

    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.getPage(this.tableDirective.currentPage).subscribe();
      });

    const links = Object.keys(ContactLinkType).filter((v) => isNaN(Number(v)));
    links.forEach((key) => {
      let linkType: string = this.getConcernedLinkType(key);
      if (linkType != null && linkType != undefined) this.categories.push({ contactLinkType: key, label: linkType });
    });

    this.initCategoriesOptions();
  }

  reloadTable() {
    this.pageLoaderSubject.next(true);
  }

  initCategoriesOptions() {
    this.translateService
      .get(['ESG', 'FUND', 'LINKS', 'TABLE', 'CONTACTS', 'FUND_ITEMS', 'DEAL', 'DETAIL'])
      .subscribe((res) => {
        this.translateItems = res;
      });
    this.categoryOptions = [
      {
        id: 1,
        value: 'Company Governance',
        label: 'Company Governance',
        checkable: true,
        type: 'COMMITTEE_MEMBER',
        children: [],
        isParameter: true,
      },
      {
        id: 2,
        value: 'DEAL.STAKEHOLDER',
        label: this.translateItems.DEAL.STAKEHOLDER,
        checkable: true,
        type: 'DEAL_STAKEHOLDER_ROLE',
        children: [],
        isParameter: true,
      },
      {
        id: 3,
        value: 'DEAL.DEAL_ITEMS.SHAREHOLDERS',
        label: this.translateItems.DEAL.DEAL_ITEMS.SHAREHOLDERS,
        checkable: true,
        type: 'SHAREHOLDER',
        children: [],
        isParameter: false,
      },
      {
        id: 4,
        value: 'Company key contact',
        label: 'Company key contact',
        checkable: true,
        type: 'COMPANY_KEY_CONTACT',
        children: [],
        isParameter: false,
      },
      {
        id: 5,
        value: 'Fund Governance',
        label: 'Fund Governance',
        checkable: true,
        type: 'FUND_GOVERNANCE',
        children: [],
        isParameter: false,
      },
      {
        id: 6,
        value: 'Fundraising Agent',
        label: 'Fundraising Agent',
        checkable: true,
        type: 'FUNDRAISING_AGENT',
        children: [],
        isParameter: false,
      },
      {
        id: 7,
        value: 'ESG ',
        label: 'ESG ',
        checkable: true,
        type: 'ESG',
        children: [],
        isParameter: false,
      },
      {
        id: 8,
        value: 'Investor Key Contact',
        label: 'Investor Key Contact',
        checkable: true,
        type: 'INVESTOR_KEY_CONTACT',
        children: [],
        isParameter: false,
      },
      {
        id: 9,
        value: 'Investor',
        label: 'Investor',
        checkable: true,
        type: 'INVESTOR',
        children: [],
        isParameter: false,
      },
    ];
    this.loadAllSubCategories();
    // this.categoryOptions.forEach(category=>this.getSubCategories(category))
  }

  getMaxId(items: Item[]): number | undefined {
    return items.reduce((maxId, item) => Math.max(maxId, item.id), items[0]?.id);
  }

  loadAllSubCategories() {
    this.maxCategoryId = this.getMaxId(this.categoryOptions);
    // Collect unique category types that are parameters
    const types = this.categoryOptions
      .filter((category) => category.isParameter)
      .map((category) => category.type)
      .filter((value, index, self) => self.indexOf(value) === index);

    if (types.length > 0) {
      this.parameterService.getContactFilterParametersByTypes(types).subscribe((responses) => {
        this.categoryOptions.forEach((category) => {
          if (category.isParameter) {
            const paramsForCategory = responses.filter((response) => response.type === category.type);
            if (paramsForCategory) {
              this.processSubCategories(paramsForCategory, category);
            }
          } else {
            this.getHardcodedSubCategories(category);
          }
        });
        this.categs = this.toTreeCategory();
      });
    }
  }

  processSubCategories(param, category) {
    const children = param.map((param) => ({
      id: ++this.maxCategoryId,
      value: param.value,
      label: param.value,
      checkable: true,
    }));
    category.children = children;
    if (category.type === 'DEAL_STAKEHOLDER_ROLE') {
      category.children.unshift(
        {
          id: ++this.maxCategoryId,
          value: 'LINKS.DEAL_SOURCE',
          label: this.translateItems.LINKS.DEAL_SOURCE,
          checkable: true,
        },
        {
          id: ++this.maxCategoryId,
          value: 'FUND.AUDITOR',
          label: this.translateItems.FUND.AUDITOR,
          checkable: true,
        },
      );
    }
  }

  getHardcodedSubCategories(optionCategory) {
    switch (optionCategory.type) {
      case 'COMPANY_KEY_CONTACT':
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'CONTACTS.OPERATIONAL_CONTACTS',
          label: this.translateItems.CONTACTS.OPERATIONAL_CONTACTS,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'LINKS.COMPANY_MAIN_CONTACT',
          label: this.translateItems.LINKS.COMPANY_MAIN_CONTACT,
          checkable: true,
        });
        break;
      case 'FUND_GOVERNANCE':
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'FUND.KEY_PERSONS',
          label: this.translateItems.FUND.KEY_PERSONS,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'LINKS.FUND_LEGAL_REPRESENTATIVE',
          label: this.translateItems.LINKS.FUND_LEGAL_REPRESENTATIVE,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'LINKS.FUND_PLACEMENT_AGENT',
          label: this.translateItems.LINKS.FUND_PLACEMENT_AGENT,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'TABLE.SIGNATORY',
          label: this.translateItems.TABLE.SIGNATORY,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'TABLE.MONITORING',
          label: this.translateItems.TABLE.MONITORING,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'Administration',
          label: 'Administration',
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'TABLE.CAPITAL_CALLS',
          label: this.translateItems.TABLE.CAPITAL_CALLS,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'TABLE.LEGAL',
          label: this.translateItems.TABLE.LEGAL,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'FUND.FUND_ITEMS.FUNDRAISING',
          label: this.translateItems.FUND.FUND_ITEMS.FUNDRAISING,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'TABLE.PROXY_AC_MEMBER',
          label: this.translateItems.TABLE.PROXY_AC_MEMBER,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'TABLE.AC_MEMBER',
          label: this.translateItems.TABLE.AC_MEMBER,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'AC Composition',
          label: 'AC Composition',
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'IC Composition',
          label: 'IC Composition',
          checkable: true,
        });
        break;
      case 'FUNDRAISING_AGENT':
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'Fundraising Lead Contact',
          label: 'Fundraising Lead Contact',
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'Fundraising Placement Agent',
          label: 'Fundraising Placement Agent',
          checkable: true,
        });
        break;
      case 'ESG':
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'ESG.HSE_DIRECTOR',
          label: this.translateItems.ESG.HSE_DIRECTOR,
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'ESG Action Responsible',
          label: 'ESG Action Responsible',
          checkable: true,
        });
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'Value Creation Action Responsible',
          label: 'Value Creation Action Responsible',
          checkable: true,
        });
        break;
      case 'INVESTOR_KEY_CONTACT':
        optionCategory.children.push({
          id: ++this.maxCategoryId,
          value: 'LINKS.INVESTOR_PLACEMENT_AGENT',
          label: this.translateItems.LINKS.INVESTOR_PLACEMENT_AGENT,
          checkable: true,
        });
        break;
      case 'SHAREHOLDER': {
        optionCategory.children = [];
        break;
      }
      default: {
        optionCategory.children = [];
      }
    }
  }

  toTreeCategory() {
    let categories: any[] = [];
    this.categoryOptions.map((categ) => {
      let parent: any = { label: '' };
      if (categ.children.length == 0) {
        parent.id = categ.id;
        parent.label = categ.label;
        parent.data = '';
        parent.value = categ.value;
        parent.checkable = true;
      } else {
        parent = this.getChildFolders(categ);
        parent.id = categ.id;
        parent.label = categ.label;
        parent.data = '';
        parent.value = categ.value;
        parent.checkable = true;
      }
      categories.push(parent);
    });
    return categories;
  }

  getChildFolders(categ) {
    let parent: any = { label: '' };
    parent.children = [];
    categ.children.map((child) => {
      let childF: any = { label: '' };

      childF.id = child.id;
      childF.label = child.label;
      childF.data = '';
      childF.checkable = true;
      childF.value = child.value;
      parent.children.push(childF);
    });
    return parent;
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.IMPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.isCrmContact && this.hasPermission('importContactsFromExcel'),
        icon: 'fa fa-cloud-upload',
        command: () => {
          this.openFileImportWindow();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.EXPORT').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.isCrmContact && this.hasPermission('exportContactsToExcel'),
        icon: 'fa fa-cloud-download',
        command: () => {
          this.exportContacts();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.GRID').toPromise(),
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fa fa-th-large',
        command: () => {
          this.showGridOrMiniature('miniature');
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.TABLE').toPromise(),
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fa fa-table',
        command: () => {
          this.showGridOrMiniature('table');
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('Mass Mailing').toPromise(),
          tooltipPosition: 'top',
        },
        visible: this.isCrmContact,
        icon: 'fas fa-mail-bulk',
        command: () => {
          this.openMassMailingWindow();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: 'column modifier',
          tooltipPosition: 'top',
        },
        visible: true,
        icon: 'fas fa-glasses',
        command: () =>
          this.tableColumnVisibilityModifier
            .openTableColumnEditor(this.tableDirective, ComponentIdentifierForVisibilityEnum.CONTACT)
            .subscribe(),
      },
    ];
    this.items = this.items.filter((item) => item.visible);
  }

  initializeRelatedToParam() {
    if (!isNil(this.data.relatedComponent)) {
      this.relatedToParam.relatedTo = this.data.relatedComponent;
      this.relatedToParam.id = this.data.id;
    } else {
      this.isCrmContact = true;
    }
  }

  selectContactJob(event) {
    if (event.value == 'Other') this.isOtherJob = true;
  }

  unSelectContactJob(event) {
    if (event.value == 'Other') {
      this.isOtherJob = false;
      this.contactsFilterForm.patchValue({ otherJobTitle: '' });
    }
  }

  initializeFilter() {
    if (!isNil(this.data.ruleId)) {
      this.contactsFilterForm.patchValue({ ruleId: this.data.ruleId });
    }

    if (!isNil(this.data.applyAccessRights)) {
      this.contactsFilterForm.patchValue({ applyAccessRights: this.data.applyAccessRights });
    }

    if (this.data.contactType == ContactTypesEnum.INVESTORS) {
      this.contactsFilterForm.patchValue({ types: [{ id: -1, value: 'INVESTOR', active: true }] });
      this.defaultType = 'INVESTOR';
    }

    if (this.data.contactType == ContactTypesEnum.IDENTIFIED) {
      this.contactsFilterForm.patchValue({ types: [{ id: -2, value: 'IDENTIFIED', active: true }] });
      this.defaultType = 'IDENTIFIED';
    }

    if (this.data.contactType == ContactTypesEnum.PROSPECTS) {
      this.contactsFilterForm.patchValue({ types: [{ id: -3, value: 'PIPELINE', active: true }] });
      this.defaultType = 'PIPELINE';
    }

    if (this.data.contactType == ContactTypesEnum.PORTFOLIO_COMPANIES) {
      this.contactsFilterForm.patchValue({ types: [{ id: -4, value: 'IN_PORTFOLIO', active: true }] });
      this.defaultType = 'IN_PORTFOLIO';
    }

    if (this.data.contactType == ContactTypesEnum.EXITED) {
      this.contactsFilterForm.patchValue({ types: [{ id: -5, value: 'EXITED', active: true }] });
      this.defaultType = 'EXITED';
    }

    if (!isNil(this.data.employedByFilter)) {
      this.contactsFilterForm.patchValue({ employedBy: [this.data.employedByFilter] });
    }

    if (!isNil(this.data.mainContactsByCompaniesFilter)) {
      this.contactsFilterForm.patchValue({ mainContactsByCompanies: [this.data.mainContactsByCompaniesFilter] });
    }

    if (this.data.relatedComponent == 'investor')
      this.contactsFilterForm.patchValue({ employedBy: [{ id: this.data.investorEntity.id }] });
    else this.contactsFilterForm.patchValue({ investorContacts: false });
  }

  getPage(): Observable<any> {
    if (!this.tableMode) {
      return this.contactService.loadContacts(new PageQuery(this.currentPage, 20, this.currentPage));
    }
    return this.tableDirective.getPage(this.tableDirective.initialPage);
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  windowParameters(): any {
    let options: any = {};
    (options.width = 300), (options.height = 700);
    return options;
  }

  addContact() {
    if (this.isCrmContact) {
      this.addCrmContact();
    } else if (this.isAddKeyContact) {
      this.addKeyContact();
    } else {
      this.addSummarizedContact();
    }
  }

  addCrmContact() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addContact;
    this.windowService
      .openWindowDeprecated(
        ContactDetailsComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.NEW_CONTACT),
      )
      .then((addContactWindow) => {
        addContactWindow.onDataChange.subscribe((contact) => {
          this.editContact(contact);
          this.refresh();
        });
      });
  }

  addKeyContact() {
    let windowConf: WindowConfig = {
      width: 300,
      title: '',
      centered: true,
    };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.manageContact;
    let data: any = {};
    data.keyContactType = this.data.keyContactType;

    if (this.data.relatedComponent == 'investor') {
      data.companyId = this.data.investorEntity.id;
      data.investor = true;
    } else {
      data.companyId = this.data.entity.id;
    }

    this.windowService
      .openWindowDeprecated(
        AddKeyContactComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_CONTACT),
      )
      .then((summarizedContactWindow) => {
        summarizedContactWindow.onDataChange.subscribe((contact) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.CONTACT,
          );
          this.tableDirective.reloadTable();
        });
      });
  }

  addSummarizedContact() {
    let windowConf = { ...SUMMARIZED_CONTACT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addSummarizedContact;
    let data: any = {};
    data.employedBy = this.data.entity;
    data.disableAddCompany = true;
    this.windowService
      .openWindowDeprecated(
        AddSummarizedContactComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_CONTACT),
      )
      .then((summarizedContactWindow) => {
        summarizedContactWindow.onDataChange.subscribe((contact) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.CONTACT,
          );
          this.tableDirective.reloadTable();
          contact.firstLetters = contact.firstName[0] + contact.lastName[0];
          this.contacts.push(this.contactconverter.toContactGrid(contact));
          this.tableDirective.reloadTable();
        });
      });
  }

  async editContact(contact) {
    await this.setContactAccessRightsPermissions(contact);
    if (contact.permissionLevel > 1) {
      this.openContactDetailsWindow(contact);
    } else {
      this.confirmationDialogService.displayAlertModal(this.translateItems.DETAIL.NO_PERMISSION_VIEW_DETAILS);
    }
  }

  async setContactAccessRightsPermissions(contact) {
    if (!contact.permissionLevel || contact.permissionLevel == 0) {
      await this.getPrivilegeSets(contact.id)
        .toPromise()
        .then((res) => {
          contact.permissionLevel = res.level;
          contact.viewSet = res.viewSet;
          contact.editSet = res.editSet;
        });
    }
  }

  openContactDetailsWindow(contact) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.editContact;
    this.windowService
      .openWindowDeprecated(
        ContactDetailsComponent,
        contact,
        this.windowConfigService.createConfig(
          windowConf,
          `${this.componentName.EDIT_CONTACT} ${contact.firstName} ${contact.lastName}`,
        ),
      )
      .then((window) => {
        window.onDataChange.subscribe(() => {
          this.refresh();
        });
        window.onClose.subscribe(() => {
          this.refresh();
        });
      });
  }

  remove(contactId: number) {
    this.refresh();
  }

  showGridOrMiniature(mode) {
    if (mode == 'table') this.tableMode = true;
    else this.tableMode = false;
    this.refresh();
  }

  resetFilter() {
    this.updateSavedSearchInfoName('');
    this.closeFilterSideBar();
    this.cleanForm();
    this.reloadTable();
    this.updateFilterCounter();
  }

  cleanForm() {
    this.categoryTreeComponent.categoriesTreeDirective.resetContactSelectedCatgoriesTree();
    this.contactsFilterForm.patchValue({
      firstName: '',
      lastName: '',
      employedBy: [],
      locations: [],
      officesInCharge: [],
      jobTitles: [],
      linkedTo: [],
      otherJobTitle: '',
      relatedTo: [],
      categories: [],
      tags: [],
    });
    this.isOtherJob = false;
    this.linkedToModel = [];
    this.contactsFilterForm.get('linkedTo')?.setValue([]);
    if (this.data.contactType == ContactTypesEnum.CONTACTS) this.contactsFilterForm.patchValue({ types: [] });
    this.contactService.filter.next(this.contactsFilter);
  }

  exportContacts() {
    this.waitingForExport = true;
    this.exportBackendService
      .exportEntity(
        this.tableDirective.searchTerm,
        'contacts',
        this.contactService.filter.getValue(),
        this.tableDirective.tableColumns.filter((col) => col.header != ''),
        'Contact.csv',
      )
      .subscribe((_) => {
        this.waitingForExport = false;
      });
  }

  refresh(contact?) {
    if (this.isCrmContact) {
      this.refreshCrmContact();
    } else if (this.relatedToParam.relatedTo == 'investor') {
      this.tableDirective.reloadTable();
      //this.refreshInvestorContact();
    } else {
      let index = this.contacts.findIndex((c) => c.id == contact.id);
      this.contacts[index] = contact;
    }
  }

  refreshCrmContact() {
    if (!this.tableMode) {
      this.contactService.loadContacts(new PageQuery(this.currentPage, 20, this.currentPage)).subscribe((res) => {
        this.totalRecords = res['count'];
        this.contacts = res['results'];
        this.contacts
          .filter((entry) => !isNil(entry.businessCard))
          .map((contact) => {
            this.getImageFromService(contact);
          });
      });
    }
    if (this.tableMode) {
      this.tableDirective.totalRecords = 0;
      this.tableDirective.currentPage.pageNumber = this.tableDirective.table.first / 20 + 1;
      this.tableDirective.getPage(this.tableDirective.currentPage).subscribe((res) => {
        this.tableDirective.totalRecords = res['count'];
      });
    }
  }

  addActivity() {
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addActivity;
    this.windowService
      .openWindowDeprecated(
        AddActivityComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_ACTIVITY),
      )
      .then((activityWindow) => {
        activityWindow.onDataChange.subscribe((res) => {
          this.tableDirective.reloadTable();
        });
      });
  }

  addCompany() {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    this.moduleLoadService.originModule = 'UtilsModule';
    this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        {
          category: {
            category: 'OTHER',
            value: 'Other',
          },
          isQuickAddOtherCompany: true,
        },
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_OTHER_COMPANY),
      )
      .then((companyWindow) => {
        companyWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.COMPANY,
          );
          this.tableDirective.reloadTable();
        });
      });
  }

  paginate(event) {
    this.currentPage = event.page + 1;
    this.contactService.loadContacts(new PageQuery(event.page + 1, 20, this.currentPage)).subscribe((res) => {
      this.contacts = [];
      res['results'].map((contact) => {
        contact.firstLetters = contact.firstName[0] + contact.lastName[0];
        this.contacts.push(contact);
        !isNil(contact.businessCard) ? this.getImageFromService(contact) : noop();
      });
    });
  }

  manageFollowers(contact: ContactGrid) {
    this.contactService.manageContactFollowers(contact.id, !contact.followed).subscribe(() => {
      contact.followed = !contact.followed;
    });
  }

  getImageFromService(contact: ContactGrid) {
    this.uploadService.downloadFile(contact.businessCard.id).subscribe(
      (data) => {
        return this.createImageFromBlob(data, contact);
      },
      (error) => {},
    );
  }

  createImageFromBlob(image: Blob, contact: ContactGrid) {
    let reader = new FileReader();
    reader.addEventListener(
      'load',
      () => {
        contact.card = reader.result;
      },
      false,
    );

    if (image) {
      reader.readAsDataURL(image);
    }
  }

  flip(event, contact: ContactGrid) {
    const element = event.currentTarget;
    if (element.className === 'card' && !isNil(contact.card)) {
      if (element.style.transform == 'rotateY(180deg)') {
        element.style.transform = 'rotateY(0deg)';
      } else {
        element.style.transform = 'rotateY(180deg)';
      }
    }
  }

  getDeleteWS() {
    return this.isCrmContact || this.relatedToParam.relatedTo == 'investor'
      ? this.contactService.removeContact
      : this.contactService.removeCompanyContact;
  }

  getCompanyId() {
    return this.isCrmContact || this.relatedToParam.relatedTo == 'investor' ? null : this.data.entity.id;
  }

  hasUpdateAccessOperation(): boolean {
    return ['investor', 'company', 'deal'].includes(this.data.relatedComponent)
      ? !isNil(this.data.hasUpdateAccess) && this.data.hasUpdateAccess
      : true;
  }

  searchTags(event) {
    let aux: any[] = [];
    this.searchService.foundTags(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      this.tagParam.filteredTag = [...aux];
    });
    this.tagParam.newTag = event.query;
  }

  getConcernedLinkType(linkTypeEnum: string): string {
    switch (linkTypeEnum) {
      case ContactLinkType[ContactLinkType.IS_CONTACT_OWNER]: {
        return 'Contact owner';
      }
      case ContactLinkType[ContactLinkType.EMPLOYEE]: {
        return 'Employee';
      }

      case ContactLinkType[ContactLinkType.INTRODUCER]: {
        return 'Introducer';
      }
      case ContactLinkType[ContactLinkType.COMPANY_MAIN_CONTACT]: {
        return 'Company main contact';
      }
      case ContactLinkType[ContactLinkType.COMPANY_SHAREHOLDER]: {
        return 'Company shareholder';
      }
      case ContactLinkType[ContactLinkType.INVESTOR_PLACEMENT_AGENT]: {
        return 'Investor placement agent';
      }
      case ContactLinkType[ContactLinkType.FUND_LEGAL_REPRESENTATIVE]: {
        return 'Fund legal representative';
      }
      case ContactLinkType[ContactLinkType.FUND_PLACEMENT_AGENT]: {
        return 'Fund placement agent';
      }
      case ContactLinkType[ContactLinkType.DEAL_STAKEHOLDER]: {
        return 'Deal stakeholder';
      }
      case ContactLinkType[ContactLinkType.SPV_AUTHORIZED_SIGNATORY]: {
        return 'Spv authorized signatory';
      }
      case ContactLinkType[ContactLinkType.SPV_DIRECTOR]: {
        return 'Spv director';
      }
      case ContactLinkType[ContactLinkType.SPV_SHAREHOLDER]: {
        return 'Spv shareholder';
      }
    }
  }

  openFileImportWindow() {
    let data = new ImportFileData('CONTACT', true, 'contacts');
    let windowConf = { ...IMPORT_WINDOW };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.importData;
    this.windowService
      .openWindow(
        ImportFileWindowComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Import ${data.importName} File`),
      )
      .then((window) => {
        window.onDataChange.subscribe((close) => {
          this.refresh();
        });
      });
  }

  openMassMailingWindow() {
    let data: any = {};
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.contactMailingList;
    data.contactType = ContactTypesEnum.CONTACTS;
    this.windowService.openWindow(
      MassMailingWizardComponent,
      data,
      this.windowConfigService.createConfig(windowConf, 'Mass Mailing'),
    );
    this.closeEvent.emit();
  }

  viewContactHistory(contact: any) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    const title = 'Contact History';
    var data = { user: contact, entityName: EntityAuditEnum.CONTACT };
    this.windowService
      .openWindow(ContactHistoryComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  setFormValueOnSavedSearchChange(savedForm: { formPatcher: any; name: string }) {
    this.cleanForm();
    this.contactsFilterForm.patchValue(savedForm.formPatcher);
    this.categoryTreeComponent.categoriesTreeDirective.selectNodeOfSavedSearch(
      this.selectedOptions.map((elem) => elem?.id),
    );
    this.updateSavedSearchInfoName(savedForm.name);
  }

  closeFilterSideBar() {
    this.displaySearch = false;
  }

  async showPanel(event, overlaypanel: OverlayPanel, contact) {
    await this.setContactAccessRightsPermissions(contact);
    overlaypanel.toggle(event);
  }

  onCompanyClick(companyId: number) {
    this.entityComponentBuilderService.openCompanyWindowDetails(companyId).then();
  }

  onJobTitleClick(jobTitleName: any) {
    this.displaySearch = true;
    this.clickableColumnsFormPickerService.patchFormList(
      this.jobTitlesValue,
      jobTitleName,
      'jobTitles',
      'value',
      this.contactsFilterForm,
    );
  }

  onUnselectLinkedTo(event?: any) {
    let linkedTo = this.contactsFilterForm.get('linkedTo')?.value || [];
    linkedTo = linkedTo.filter((item: any) => item.id !== event.id);
    this.contactsFilterForm.patchValue({ linkedTo });
  }

  onSelectLinktedTo(event?: any) {
    var linkedTo = this.contactsFilterForm.get('linkedTo')?.value || [];
    linkedTo = [...event];
    this.contactsFilterForm.patchValue({ linkedTo });
  }

  isContactDeletable(contact: Contact): boolean {
    return contact.permissionLevel === 4;
  }

  onContactTypeClick(type: string) {
    this.displaySearch = true;
    let patch = this.clickableColumnsFormPickerService.patchFormList(
      this.parameterStorageService.contactFilterParameters.types,
      type,
      'types',
      'value',
      this.contactsFilterForm,
    );
    this.onTypePatched(patch);
  }

  getContactProfilePicture(imageId: number): Observable<SafeUrl> {
    if (this.profilePictureObservables.has(imageId)) {
      return this.profilePictureObservables.get(imageId);
    }
    const observable = this.imgUtilsService.loadImageAndCache(imageId, this.cache).pipe(
      shareReplay(1), // Ensures the Observable is shared and cached
    );
    this.profilePictureObservables.set(imageId, observable);
    return observable;
  }

  onSavedSearchFilterClick(savedForm: { formPatcher: any; name: string }) {
    this.setFormValueOnSavedSearchChange(savedForm);
    this.countryTreeComponent.setCountriesFromSavedSearch(savedForm.formPatcher.locations);
    this.categoryTreeComponent.setCategoriesFromSavedSearch(savedForm.formPatcher.categories);
    this.contactTypeComponent.setCountriesFromSavedSearch(savedForm.formPatcher);
    this.scrollUpService.scrollSidebarTop(this.sidebarRef);
  }

  onSavedSearchInfoCancel() {
    this.cleanForm();
    this.updateSavedSearchInfoName('');
    this.updateFilterCounter();
    this.PatchFormValues();
    this.reloadTable();
  }

  onFilterClick() {
    this.PatchFormValues();
    this.reloadTable();
    this.updateFilterCounter();
    this.closeFilterSideBar();
  }

  ngOnDestroy(): void {
    this.destroyer.cleanSubscription();
  }

  getPrivilegeSets(id: number): Observable<any> {
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('contact', id);
  }

  private onFilterFormUpdate() {
    this.filterFormUpdaterSubject.asObservable().subscribe((_) => {
      this.updateQTableFilter();
    });
  }

  private updateQTableFilter() {
    let filter = this.contactsFilterForm.value;
    filter.categories = this.convertNodeToContactCategory(this.selectedOptions);
    let contactFilter = new FilterContact(filter);
    this.contactService.filter.next(contactFilter);
  }

  private onPageReload() {
    this.pageLoaderSubject
      .asObservable()
      .pipe(switchMap((_) => this.getPage()))
      .subscribe((res) => {
        this.tableDirective.table.first = 0;
        this.tableDirective.currentPage = new PageQuery(1, 20, 0);
        if (!this.tableMode) {
          this.totalRecords = res['count'];
          this.contacts = res['results'];
        }
      });
  }

  private updateFilterCounter() {
    this.totalOfFilteredElements = this.filterCalculatorService.getTotalAndUpdateFormControlPropertiesState(
      this.contactsFilterForm,
      this.formControlProperties,
    );
    this.calculateTotalForNonUsualForms();
  }

  private onTypePatched($event: any) {
    this.contactTypeComponent.setCountriesFromSavedSearch({ types: [$event] });
  }

  private calculateTotalForNonUsualForms() {
    let categoryElement = this.formControlProperties.filter((element) => element.name === 'categories')[0];
    if (this.selectedOptions.length !== 0) {
      categoryElement.content = this.selectedOptions.map((elem) => elem['name']);
      categoryElement.isPresent = true;
      this.totalOfFilteredElements++;
    } else {
      categoryElement.isPresent = false;
    }
  }

  private updateSavedSearchInfoName(name: string) {
    this.currentSavedSearchName = name;
  }

  private PatchFormValues() {
    this.filterFormUpdaterSubject.next(true);
  }
}

export class RelatedToParameters {
  relatedTo: any;
  id: number;
}
