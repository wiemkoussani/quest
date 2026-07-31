import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { UntypedFormBuilder } from '@angular/forms';
import { TranslateService } from '@ngx-translate/core';
import {
  DocumentPreviewComponent,
  ADD_DOCUMENT_CONFIG,
  ADD_DOCUMENT_CONFIG_GED,
  AddDocumentComponent,
  classModeEnum,
  ContentUtil,
  CustomSearchEntityEnum,
  TableDirective,
} from 'utils-lib';
import {
  ComponentIdentifierForVisibilityEnum,
  Document,
  DocumentLinkedToEnum,
  EntityAuditEnum,
  NotificationStatusEnum,
} from 'models-lib';
import { OverlayPanel } from 'primeng/overlaypanel';
import saveAs from 'save-as';
import { TableUtil } from 'src/app/utils/models/table-util';
import { GlobalDeleteService } from 'src/app/utils/services/global-delete.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { SearchService } from 'src/app/utils/services/search.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_DOCUMENT,
  INTRO_CONFIG_FUNDRAISING,
  Window,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { EntityRelatedDto } from '../../../bidirectional-relations/models/EntityRelatedDto';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { TableColumn } from '../../../utils/models/table-column';
import { SavedSearchComponent } from '../../../utils/modules/saved-search/components/saved-search/saved-search.component';
import {
  entityBuilderTypeEnum,
  EntityComponentBuilderService,
  getValueWithKeyEqual,
} from '../../../utils/services/entity-component-builder.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { TableColumnVisibilityModifier } from '../../../utils/services/table/table-column-visibility-modifier.service';
import { DocumentViewVersionsComponent } from '../../document-view-versions/document-view-versions.component';
import { DocumentsFilter } from '../../models/documentsFilter';
import { TableConfig } from '../../quest-documents-list.config';
import { DocumentsService } from '../../services/documents.service';
import { VIEW_DOCUMENT_VERSIONS } from '../../view-document-versions.config';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { isNil } from 'lodash';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AuditsService } from '../../../utils/services/audits.service';
import { GlobalDeleteDirective } from 'src/app/utils/directives/global-delete.directive';
@Component({
  selector: 'app-quest-documents',
  templateUrl: './quest-documents.component.html',
  styleUrls: ['./quest-documents.component.css'],
})
export class QuestDocumentsComponent extends Window implements OnInit {
  public DocumentLinkedToEnum = DocumentLinkedToEnum;
  @ViewChild('savedSearchComponent') savedSearch: SavedSearchComponent;
  @ViewChild('categories') categoriesTreeDirective;
  @Input() africinvestEntity: any;
  @Input() data: any;
  @Input() dataVal: any;
  @Input() validation: any;
  @Input() hasUpdateAccess: boolean = true;
  @Input() hideTable: boolean;
  @Input() documentLinkedToEnums: DocumentLinkedToEnum[] = [];
  @Input() addMode: boolean = false;
  @Output() isCurrentViewGrid: EventEmitter<any> = new EventEmitter();
  @Output() emitModule: EventEmitter<any> = new EventEmitter();
  @Output() onPageStartLoad: EventEmitter<any> = new EventEmitter<any>();
  @Output() onPageEndLoad: EventEmitter<any> = new EventEmitter<any>();
  documentSources: any[] = [];
  documents: any[] = [];
  isSubmitted: boolean = false;
  dealId: number;
  destroyed$: Subject<{}> = new Subject();
  readOnly: boolean = false;
  componentName: any;
  revisionId: any;
  items: any[] = [];
  viewMode: boolean = false;
  tableDirective: TableDirective;
  filter: DocumentsFilter;
  documentFilterForm: any = this.fb.group({
    funds: [[]],
    years: [[]],
    relatedToList: [[]],
    categories: [[]],
  });
  tableUtil: any;
  filterElement: boolean = false;
  startYearFilter: number = new Date().getFullYear();
  numberYearFilter: number = 10;
  yearsFilter: number[] = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
  leftButtonVisible: boolean = false;
  rightButtonVisible: boolean = true;
  relatedToParam: RelatedToParameters;
  isListView: boolean = true;
  isGridView: boolean = false;
  savedSearchDocumentFilter: DocumentsFilter = new DocumentsFilter();
  selectedDocument: any = null;
  lastViewDocuments: any[][] = [];
  groupTypes: any[] = [];
  selectedGroupType: any = [];
  allCategories: any[] = [];
  documentTemplates: TableColumn[] = [];
  tableType: ComponentIdentifierForVisibilityEnum = ComponentIdentifierForVisibilityEnum.DOCUMENT;
  savedSearchType = 'DOCUMENTS';
  translatedData: any;
  isOtherOptionsDisabled: boolean = false;
  protected readonly ContentUtil = ContentUtil;
  protected readonly classModeEnum = classModeEnum;
  isEditingDocument = false;
  isShowMoreOptionsDocument = false;
  editingDocumentId: number;
  constructor(
    private fb: UntypedFormBuilder,
    private translateService: TranslateService,
    private sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private tableColumnVisibilityModifier: TableColumnVisibilityModifier,
    private entityComponentBuilderService: EntityComponentBuilderService,
    public documentsService: DocumentsService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    public globalDeleteService: GlobalDeleteService,
    public featureToggleService: FeatureToggleService,
    private parameterStorageService: ParameterStorageService,
    public auditsService: AuditsService,
    public searchService: SearchService,
  ) {
    super();
    this.relatedToParam = new RelatedToParameters();
    this.getTranslation();
  }

  ngOnInit() {
    this.initData();

    this.initButtons();
    this.loadTable();
    if (!isNil(this.data) && !isNil(this.data?.viewMode)) {
      this.viewMode = this.data.viewMode;
    }
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe(() => {
        this.tableDirective.reloadPage();
      });
  }

  initData() {
    this.data = this.data || {};
    this.documentLinkedToEnums = Array.from(
      new Set([...(this.data.documentLinkedToEnums || []), ...(this.documentLinkedToEnums || [])]),
    );
  }

  getTranslation() {
    this.translateService.get('DOCUMENT').subscribe((res) => {
      this.translatedData = res;
    });
  }

  loadTable() {
    this.initDocumentServiceFilter();

    this.tableUtil = new TableUtil(
      this.documentsService.getQuestDocuments,
      this.documentsService.getDocumentsTableColumns,
      TableConfig.convertor,
      TableConfig.getFieldMapping(),
    );

    this.documentTemplates = TableConfig.getDocumentsTableColumns(this.featureToggleService);

    this.setGroupOptions();
  }

  initDocumentServiceFilter() {
    this.filter = new DocumentsFilter();

    if (this.documentLinkedToEnums && this.documentLinkedToEnums.length > 0) {
      this.filter.linkedToEnums = this.documentLinkedToEnums;
    }
    if (this.documentSources && this.documentSources.length > 0) {
      this.filter.documentSources = this.documentSources;
    }

    this.documentsService.filter.next(this.filter);
  }

  setGroupOptions() {
    this.groupTypes = [
      { name: this.translatedData?.GROUP?.TYPE ?? 'Group By Type', groupBy: 'type' },
      { name: this.translatedData?.GROUP?.YEAR ?? 'Group By Year', groupBy: 'year' },
      { name: this.translatedData?.GROUP?.CATEGORY ?? 'Group By Category', groupBy: 'category' },
    ];
    this.selectedGroupType = this.groupTypes[0];
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  AddDocuments() {
    this.editDocument();
  }

  async editDocument(item?: Document) {
    this.isEditingDocument = true;
    this.editingDocumentId = item.id;
    let windowConf = item != null ? { ...ADD_DOCUMENT_CONFIG } : { ...ADD_DOCUMENT_CONFIG_GED };
    windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.editdocument;
    let title = item != null ? this.translatedData.EDIT_DOCUMENT : this.translatedData.ADD_DOCUMENT;
    let data: any;
    let isReadOnlyAccessRights: boolean = await this.isReadOnlyAccessRightsByPermissionLevel(item);
    data = {
      document: item,
      relatedTo: this.africinvestEntity,
      dealId: this.dealId,
      isVersion: false,
      isFullDetailsGedMode: true,
      isReadOnlyAccessRights,
      documentLinkedToEnums: this.documentLinkedToEnums.includes(DocumentLinkedToEnum.FUND)
        ? [...this.documentLinkedToEnums, DocumentLinkedToEnum.DEAL]
        : this.documentLinkedToEnums,
    };
    this.windowService
      .openWindow(AddDocumentComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.tableDirective.reloadPage();
        });
      });
  }

  isDocumentBeingEdited(documentId: number): boolean {
    return this.isEditingDocument && this.editingDocumentId === documentId;
  }
  isDocumentShowMoreOption(documentId: number): boolean {
    return this.isShowMoreOptionsDocument && this.editingDocumentId === documentId;
  }
  async isReadOnlyAccessRightsByPermissionLevel(item: Document) {
    if (item == null) {
      return false;
    }
    let permissionLevel: any = 0;
    await this.documentsService
      .getDocumentPermissionLevel(item.id)
      .toPromise()
      .then((res) => {
        permissionLevel = res;
        this.isEditingDocument = false;
        this.editingDocumentId = null;
      });
    return permissionLevel < 3;
  }

  viewHistory(item?: Document) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    const data = { entity: item, entityName: EntityAuditEnum.QUESTDOCUMENT };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  showFilter() {
    this.filterElement = !this.filterElement;
  }

  generateYearsFilter(startYear: number, arrLength: number): number[] {
    let res: number[] = [];
    let y = startYear;
    for (let i = 0; i < arrLength; i++) {
      res.push(y);
      y--;
    }
    return res;
  }

  nextPageYearsFilter() {
    if (this.rightButtonVisible) {
      this.startYearFilter -= this.numberYearFilter;
      this.yearsFilter = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
      this.leftButtonVisible = true;
      if (this.yearsFilter.includes(1972)) this.rightButtonVisible = false;
    }
  }

  previousPageYearsFilter() {
    if (this.leftButtonVisible) {
      this.startYearFilter += this.numberYearFilter;
      this.yearsFilter = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
      if (this.startYearFilter == new Date().getFullYear()) this.leftButtonVisible = false;
      if (!this.rightButtonVisible) this.rightButtonVisible = true;
    }
  }

  search(event) {
    let aux: any[] = [];
    this.searchService.foundInvestorsCompaniesOtherCompaniesContactsTagsFunds(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      this.relatedToParam.filteredRelatedTo = [...aux];
    });
    this.relatedToParam.newTag = event.query;
  }

  selectRelatedTo(event) {
    this.filter.relatedToList = [];
    this.savedSearchDocumentFilter.relatedToList = [];
    this.documentFilterForm.relatedToList.forEach((element) => {
      this.savedSearchDocumentFilter.relatedToList.push(element);
      this.filter.relatedToList.push(element.id);
    });
  }

  addDateFilters(event) {
    this.savedSearchDocumentFilter.years = this.documentFilterForm.years;
    this.filter.years = this.documentFilterForm.years;
  }

  filterTable() {
    this.filter.categories = [];
    this.savedSearchDocumentFilter.categories = [];
    this.documentFilterForm.categories.forEach((element) => {
      this.savedSearchDocumentFilter.categories.push(element);
      this.filter.categories.push(element.id);
    });
  }

  filterAll() {
    console.log(this.documentFilterForm);
    this.documentsService.filter.next(this.filter);
    this.tableDirective.reloadPage();
  }

  handleDelete(item: any, globalDeleteDirective: GlobalDeleteDirective): void {
    if (!this.isDocumentDeletable(item)) {
      return this.confirmationDialogService.displayAlertModal(this.translatedData.NOTIFICATION?.NO_PERMISSION_DELETE);
    }

    if (!item.dealId) {
      globalDeleteDirective.remove(this.documentsService.checkJointsOnDelete, this.documentsService.removeDocumentById);

      this.globalDeleteService.getUpdateNotification().subscribe((res) => {
        this.tableDirective.reloadPage();
      });
    } else {
      globalDeleteDirective.remove(
        null,
        this.documentsService.generateDocumentDeleteTask,
        this.documentsService.removeDocumentById,
      );
    }
  }

  async deleteDocument(documentId: number) {
    this.isShowMoreOptionsDocument = true;
    this.editingDocumentId = documentId;
    let permissionLevel: any = 0;
    await this.documentsService
      .getDocumentPermissionLevel(documentId)
      .toPromise()
      .then((res) => {
        permissionLevel = res;
        this.isShowMoreOptionsDocument = false;
        this.editingDocumentId = null;
      });
    if (permissionLevel < 4) {
      return this.confirmationDialogService.displayAlertModal(this.translatedData.NOTIFICATION?.NO_PERMISSION_DELETE);
    }
    this.confirmationDialogService
      .displayConfirmModal(this.translatedData.NOTIFICATION?.DELETE_DOCUMENT_CONFIRMATION)
      .subscribe(() => {
        let document: any = this.documents.find((element) => element.id == documentId);
        if (document.dealId == null || document.dealId == undefined) {
          this.documentsService.removeDocumentById(documentId).subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              this.translatedData.NOTIFICATION?.DOCUMENT_SAVED_SUCCESFULLY,
              'Success',
            );
            this.tableDirective.reloadTable();
          });
        } else {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            this.translatedData.NOTIFICATION?.DOCUMENT_SAVED_SUCCESFULLY,
            'Success',
          );
        }
      });
  }

  showGridView() {
    this.selectedDocument = null;
    this.isListView = false;
    this.isGridView = true;
    this.selectedGroupType = this.groupTypes[0];
    this.setDocumentInGridModeByType();
    this.isCurrentViewGrid.emit(true);
  }

  showListView() {
    this.documentsService.filter.next(this.filter);
    this.documents = [];
    this.tableDirective.currentPage.pageSize = 20;
    this.tableDirective.totalRecords = 0;
    this.tableDirective.reloadPage();
    this.isListView = true;
    this.isGridView = false;
    this.isCurrentViewGrid.emit(false);
  }

  selectFile(col) {
    this.selectedDocument = col;
  }

  viewSetectedFile(document) {
    this.viewFile(document.id, document.name);
  }

  openFolder(col) {
    this.selectedDocument = null;
    this.lastViewDocuments.push([...this.documents]);

    if (['contact', 'deal', 'fund', 'company', 'investor', 'vehicle', 'committee', 'spv'].includes(col.id)) {
      this.showDocumentSourcesForModule(col.id);
      return;
    }
    if (typeof col.id === 'string' && !isNaN(Number(col.id))) {
      this.filter = new DocumentsFilter();
      this.filter.documentSources = [col.id];
      this.documentsService.filter.next(this.filter);
      this.tableDirective.currentPage.pageSize = 20;
      this.tableDirective.reloadPage();

      return;
    }
    if (col.id == 'contactDocument') {
      this.filter = new DocumentsFilter();
      this.filter.linkedToEnums.push(DocumentLinkedToEnum.CONTACT);
      this.emitModule.emit({ id: 'contactDocument' });
      this.documentsService.filter.next(this.filter);
      this.tableDirective.currentPage.pageSize = 20;
      this.tableDirective.reloadPage();
    }
    if (col.name == 'Activities') {
      this.filter = new DocumentsFilter();
      this.filter.linkedToEnums.push(DocumentLinkedToEnum.ACTIVITY);
      this.documentsService.filter.next(this.filter);
      this.tableDirective.currentPage.pageSize = 9999;
      this.tableDirective.reloadPage();
    }
    if (col.id == 'dealDocument') {
      this.filter = new DocumentsFilter();
      this.filter.linkedToEnums.push(DocumentLinkedToEnum.DEAL);
      this.emitModule.emit({ id: 'dealDocument' });
      this.documentsService.filter.next(this.filter);
      this.tableDirective.currentPage.pageSize = 9999;
      this.tableDirective.reloadPage();
    }
    if (col.id == 'companyDocument') {
      this.filter = new DocumentsFilter();
      this.filter.linkedToEnums.push(DocumentLinkedToEnum.COMPANY);
      this.emitModule.emit({ id: 'companyDocument' });
      this.documentsService.filter.next(this.filter);
      this.tableDirective.currentPage.pageSize = 9999;
      this.tableDirective.reloadPage();
    }
    if (col.id == 'fundDocument') {
      this.filter = new DocumentsFilter();
      this.filter.linkedToEnums.push(DocumentLinkedToEnum.FUND);
      this.emitModule.emit({ id: 'fundDocument' });
      this.documentsService.filter.next(this.filter);
      this.tableDirective.currentPage.pageSize = 9999;
      this.tableDirective.reloadPage();
    }
    if (col.name == 'Workflow') {
      this.filter = new DocumentsFilter();
      this.filter.linkedToEnums.push(DocumentLinkedToEnum.WORKFLOW);
      this.documentsService.filter.next(this.filter);
      this.tableDirective.currentPage.pageSize = 9999;
      this.tableDirective.reloadPage();
    }
    if (col.id == 'investorDocument') {
      this.filter = new DocumentsFilter();
      this.filter.linkedToEnums.push(DocumentLinkedToEnum.INVESTOR);
      this.emitModule.emit({ id: 'investorDocument' });
      this.documentsService.filter.next(this.filter);
      this.tableDirective.currentPage.pageSize = 20;
      this.tableDirective.reloadPage();
    }
    if (col.id == 'vehicleDocument') {
      this.filter = new DocumentsFilter();
      this.filter.linkedToEnums.push(DocumentLinkedToEnum.VEHICLE);
      this.emitModule.emit({ id: 'vehicleDocument' });
      this.documentsService.filter.next(this.filter);
      this.tableDirective.currentPage.pageSize = 20;
      this.tableDirective.reloadPage();
    }
    if (col.type == 'year') {
      this.filter = new DocumentsFilter();
      this.filter.years = [Number(col.name)];
      this.documentsService.filter.next(this.filter);
      this.tableDirective.reloadPage();
    }
    if (col.type == 'category') {
      this.filter = new DocumentsFilter();
      this.filter.categories.push(Number(col.id));
      this.documentsService.filter.next(this.filter);
      this.tableDirective.currentPage.pageSize = 9999;
      this.tableDirective.getPage(this.tableDirective.currentPage).subscribe(() => {
        this.getCategoryById(col.id, this.allCategories);
      });
    }
  }
  showDocumentSourcesForModule(folderId: string) {
    const moduleMap = {
      contact: 'CONTACT',
      deal: 'DEAL',
      fund: 'FUND',
      company: 'COMPANY',
      investor: 'INVESTOR',
      vehicle: 'VEHICLE',
      committee: 'COMMITTEE',
      spv: 'SPV',
    };

    const moduleName = moduleMap[folderId];
    if (!moduleName) return;

    this.documentsService.getAllDocumentsSources().subscribe((sources) => {
      const moduleDocuments = sources.filter((source) => source.moduleName === moduleName);

      let filteredDocuments = moduleDocuments;

      this.documents = filteredDocuments.map((source) => ({
        name: this.getDirectTranslation(source.sectionName) ?? source.sectionName,
        id: source.id.toString(),
        relatedTo: [],
        moduleType: moduleName,
      }));
    });
  }
  getDirectTranslation(key: string) {
    let string = null;
    this.translateService.get(key).subscribe((res) => {
      string = res;
    });
    return string;
  }
  getCategoryById(id, all): any {
    all.forEach((element) => {
      if (element.id == id) {
        if (element.folders) {
          let categories: any = [];
          element.folders.forEach((element) => {
            if (!this.documents.find((el) => el.id == element.id)) {
              categories.unshift({ name: element.name, type: 'category', relatedTo: [], id: element.id });
            }
          });
          categories.forEach((element) => {
            this.documents.unshift({ name: element.name, type: 'category', relatedTo: [], id: element.id });
          });
          return element;
        }
        return element;
      } else if (element.folders && element.folders.length > 0) {
        this.getCategoryById(id, element.folders);
      }
    });
  }

  back() {
    if (this.lastViewDocuments) {
      this.selectedDocument = null;
      this.documents = [...this.lastViewDocuments[this.lastViewDocuments.length - 1]];
      this.lastViewDocuments.pop();
    }
  }

  download(fileId, fileName) {
    this.documentsService.downloadFile(fileId).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, fileName);
    });
  }

  changeGroupType() {
    this.selectedDocument = null;
    if (this.selectedGroupType.groupBy == 'year') {
      this.setDocumentInGridModeByYear();
    }
    if (this.selectedGroupType.groupBy == 'type') {
      this.setDocumentInGridModeByType();
    }
    if (this.selectedGroupType.groupBy == 'category') {
      this.setDocumentInGridModeByCategroy();
    }
  }

  setDocumentInGridModeByYear() {
    let date = new Date();
    date.getFullYear();
    this.documents = [];
    for (let i = date.getFullYear(); i >= date.getFullYear() - 19; i--) {
      this.documents.push({ name: i.toString(), relatedTo: [], type: 'year' });
    }
  }

  setDocumentInGridModeByType() {
    this.documents = [
      {
        name: this.translatedData.FOLDER?.CONTACT ?? 'contact',
        id: 'contact',
        relatedTo: [],
        visibilityKey: 'HOME.SIDEBAR_CONTACTS',
      },
      {
        name: this.translatedData.FOLDER?.DEAL ?? 'Deal',
        id: 'deal',
        relatedTo: [],
        visibilityKey: 'HOME.SIDEBAR_PIPELINE',
      },
      {
        name: this.translatedData.FOLDER?.COMPANY ?? 'Companies',
        id: 'company',
        relatedTo: [],
        visibilityKey: 'HOME.SIDEBAR_COMPANIES',
      },
      {
        name: this.translatedData.FOLDER?.FUND ?? 'Fund',
        id: 'fund',
        relatedTo: [],
        visibilityKey: 'HOME.SIDEBAR_FUNDS',
      },
      {
        name: this.translatedData.FOLDER?.INVESTOR ?? 'Investor',
        id: 'investor',
        relatedTo: [],
        visibilityKey: 'HOME.SIDEBAR_INVESTORS',
      },
      {
        name: this.translatedData.FOLDER?.VEHICLE ?? 'Vehicle',
        id: 'vehicle',
        relatedTo: [],
        visibilityKey: 'HOME.SIDEBAR_INVESTORS',
      },
      {
        name: this.translatedData.FOLDER?.COMMITEE ?? 'Committee',
        id: 'committee',
        relatedTo: [],
        visibilityKey: 'HOME.SIDEBAR_COMMITTEE_LIST',
      },
      {
        name: this.translatedData.FOLDER?.SPV ?? 'SPV',
        id: 'spv',
        relatedTo: [],
        visibilityKey: 'HOME.SIDEBAR_PORTFOLIO_SPV',
      },
    ];
    this.documents = [...this.documents.filter((node) => this.featureToggleService.isVisible(node.visibilityKey))];
    if (!isNil(this.data) && !isNil(this.data.documentLinkedToEnums)) {
      if (this.isGlobalFundDocsList(this.data)) {
        this.documents = [...this.documents.filter((node) => node.id === 'fund')];
      }
    }
  }

  isGlobalFundDocsList(data) {
    return data.documentLinkedToEnums.length === 1 && data.documentLinkedToEnums[0] === DocumentLinkedToEnum.FUND;
  }

  setDocumentInGridModeByCategroy() {
    this.documents = [];
    this.parameterStorageService.edmCategories.forEach((element) => {
      this.documents.push({ name: element.name, type: 'category', relatedTo: [], id: element.id });
      this.allCategories.push(element);
    });
  }

  viewFile(id: number, name: string) {
    this.windowService
      .openWindowDeprecated(
        DocumentPreviewComponent,
        { id, name },
        this.windowConfigService.createConfig(
          {
            width: 1000,
            title: '',
          },
          `${name} Preview`,
        ),
      )
      .then((editWindow) => {});
  }

  getDocVersions(file: Document) {
    let data = { readOnly: true, file };
    let windowConf = { ...VIEW_DOCUMENT_VERSIONS };
    windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.documentVersions;
    this.windowService
      .openWindowDeprecated(
        DocumentViewVersionsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Document versions'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          res.parentDocument = file.parentDocument;
        });
      });
  }

  resetFilter() {
    this.savedSearch.selectedSearch = null;
    this.categoriesTreeDirective.resetTree();
    this.documentFilterForm.relatedToList = [];
    this.documentFilterForm.years = [];
    this.documentFilterForm.categories = [];
    this.documentFilterForm.funds = [];
    this.savedSearchDocumentFilter = new DocumentsFilter();
    this.filter.years = [];
    this.filter.categories = [];
    this.filter.funds = [];
    this.filter.relatedToList = [];
  }

  setFormValue(event: any) {
    this.documentFilterForm.years = event.years;
    this.documentFilterForm.relatedToList = event.relatedToList;
    this.documentFilterForm.funds = event.funds;
    this.documentFilterForm.categories = event.categories;
    this.initFilter(this.documentFilterForm);
  }

  initFilter(filterForm) {
    this.filter.categories = this.documentFilterForm.categories.map((element) => element.id);
    this.filter.relatedToList = this.documentFilterForm.relatedToList.map((element) => element.id);
    this.filter.funds = this.documentFilterForm.funds.map((element) => element.id);
    this.filter.years = this.documentFilterForm.years;
  }

  loadDocumentsByDocumentLinkedToEnum(documentLinkedToEnum: DocumentLinkedToEnum[]) {
    this.documentLinkedToEnums = documentLinkedToEnum;
    this.loadTable();
    this.filter.linkedToEnums = documentLinkedToEnum;
    this.documentsService.filter.next(this.filter);
    if (this.tableDirective) {
      this.tableDirective.currentPage.pageSize = 20;
      this.tableDirective.reloadPage();
    }
    this.hideTable = false;
  }
  loadDocumentsByDocumentSource(docSource: any[]) {
    this.documentSources = docSource;
    this.loadTable();
    this.filter.documentSources = docSource;
    this.documentsService.filter.next(this.filter);
    if (this.tableDirective) {
      this.tableDirective.currentPage.pageSize = 20;
      this.tableDirective.reloadPage();
    }
    this.hideTable = false;
  }

  /**
   * TODO: to be implemented after correcting strange behaviour
   * @param event
   */

  /* setValueForTree(event: any) {
       let listIds= event.categories.map(element=>element.id)
       this.categoriesTreeDirective.selectNodeOfSavedSearch(listIds)
     }*/

  onPageStartLoading(data: any) {
    this.onPageStartLoad.emit(data);
    this.isOtherOptionsDisabled = true;
  }

  onPageEndLoading(data: any) {
    this.onPageEndLoad.emit(data);
    this.isOtherOptionsDisabled = false;
  }

  async initButtons() {
    this.items = [
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.TABLE').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-table',
        command: () => {
          this.showListView();
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: await this.translateService.get('GENERAL_BUTTONS.GRID').toPromise(),
          tooltipPosition: 'top',
        },
        icon: 'fa fa-th-large',
        command: () => {
          this.showGridView();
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
          this.tableColumnVisibilityModifier.openTableColumnEditor(this.tableDirective, this.tableType).subscribe(),
      },
    ];
  }

  closeSideBar() {
    this.filterElement = false;
  }

  async showPanel(event, overlaypanel: OverlayPanel, document) {
    this.isShowMoreOptionsDocument = true;
    this.editingDocumentId = document.id;
    console.log(document);
    await this.documentsService
      .getDocumentPermissionLevel(document.id)
      .toPromise()
      .then((res) => {
        document.permissionLevel = res;
        this.isShowMoreOptionsDocument = false;
        this.editingDocumentId = null;
      });
    overlaypanel.toggle(event);
  }

  onRelatedToClick(entity: any) {
    let objectWithKeyType = getValueWithKeyEqual(entityBuilderTypeEnum, entity, 'type');
    if (objectWithKeyType) {
      let mappedEntity: EntityRelatedDto = {
        entityRelatedId: objectWithKeyType.id,
        entityRelatedType: objectWithKeyType.type,
      };
      this.entityComponentBuilderService.openEntityWindow(mappedEntity).then();
    }
  }

  isDocumentDeletable(document) {
    return document.permissionLevel == 4;
  }
}

export class RelatedToParameters {
  relatedTo: any;
  filteredRelatedTo: any[] = [];
  newTag: string;
}
