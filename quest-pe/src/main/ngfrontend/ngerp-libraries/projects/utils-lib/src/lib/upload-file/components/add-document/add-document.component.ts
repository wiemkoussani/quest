import {
  Component,
  ElementRef,
  EventEmitter,
  Inject,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
} from '@angular/core';
import {
  AfricinvestEntity,
  Document,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  DocumentLinkedToEnum,
} from 'models-lib';
import { ConfirmationDialogService, WindowConfigService, WindowService, INTRO_CONFIG_DOCUMENT } from 'window-lib';
import { DocumentExpiryDateComponent } from '../document-expiry-date/document-expiry-date.component';
import { isNil } from 'lodash';
import { MessageService, PrimeNGConfig } from 'primeng/api';
import { AutoComplete } from 'primeng/autocomplete';
import { SharedAuditServiceInterface } from '../../../audit/interfaces/shared-audit.service.interface';
import { SearchServiceInterface } from '../../../search-auto-complete/interfaces/search-service-interface';
import { DocumentsServiceInterface } from '../../interfaces/documents-service.interface';
import { DOCUMENT_EXPIRY_DATE } from '../../../config/document-expiry-date.config';
import { TasksServiceInterface } from '../../interfaces/tasks-service.interface';
import { globalMessageServiceInterface } from '../../interfaces/global-message-service.interface';
import { SearchAutoCompleteComponent } from '../../../search-auto-complete/components/search-auto-complete/search-auto-complete.component';
import { AuditComponent } from '../../../audit/components/audit/audit.component';
import { CustomSearchEntityEnum } from '../../../search-directive/models/SearchableEntityEnum';
import { DocumentManagementServiceInterface } from '../../interfaces/document-management.service.interface';

@Component({
  selector: 'app-add-document',
  templateUrl: './add-document.component.html',
  styleUrls: ['./add-document.component.css'],
})
export class AddDocumentComponent extends AuditComponent implements OnInit {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @ViewChild('autoComplete', { static: true }) autoComplete: AutoComplete;
  @ViewChild(SearchAutoCompleteComponent) searchAutocomplete: SearchAutoCompleteComponent;
  @Input() documentLinkedToEnums: DocumentLinkedToEnum[] = [];
  isFullDetailsGedMode: boolean = false;
  africinvestEntity: any;
  documentForm: Document;
  droppedFiles: any[] = [];
  selectedCategories: any[] = [];
  isEditDocumentMode: boolean = false;
  labelFileExtension: string;
  year: string;
  dealId: number;
  isSubmitted: boolean = false;
  documentDto: Document = new Document();
  isUpdateTaskDocument: boolean = false;
  isAddVersionMode: boolean = false;
  relatedToParam: RelatedToParameters;
  searchableEntities: CustomSearchEntityEnum[] = Object.values(CustomSearchEntityEnum);
  isDescriptionInvalid: boolean = false;
  subscription: any;

  constructor(
    private primengConfig: PrimeNGConfig,
    @Inject('DocumentsService') private documentsService: DocumentsServiceInterface,
    private windowService: WindowService,
    @Inject('MessageService') private messageService: MessageService,
    private windowConfigService: WindowConfigService,
    @Inject('SearchService') public searchService: SearchServiceInterface,
    @Inject('TasksService') private tasksService: TasksServiceInterface,
    @Inject('SharedAuditService') sharedService: SharedAuditServiceInterface,
    public renderer: Renderer2,
    public elementRef: ElementRef,
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    private confirmationDialogService?: ConfirmationDialogService,
    @Inject('DocumentManagementService') public documentService?: DocumentManagementServiceInterface,
  ) {
    super(sharedService);
    this.documentForm = new Document();
    this.relatedToParam = new RelatedToParameters();
  }

  ngOnInit() {
    this.initData();
    this.primengConfig.ripple = true;
    this.isFullDetailsGedMode = this.data?.isFullDetailsGedMode ?? false;
    this.data.noSave = this.data.noSave ?? false;
    this.data.alwaysSave = this.data.alwaysSave ?? false;
    console.log(this.data);
    if (this.data.isAddVersionMode) {
      this.isAddVersionMode = this.data.isAddVersionMode;
    }
    this.documentDto = this.data.document;
    this.africinvestEntity = this.data.relatedTo;
    this.dealId = this.data.dealId;
    if (this.data.document && this.data.document.categories) {
      this.documentDto.categories = this.data.document.categories;
      this.documentDto.summary = this.data.document.summary;
    }

    if (this.documentDto != null && this.isAddVersionMode == false) {
      this.isEditDocumentMode = true;
      this.setDocument();
    } else {
      this.documentDto = new Document();
    }
    if (!isNil(this.data.isUpdateTaskDocument)) {
      this.isUpdateTaskDocument = this.data.isUpdateTaskDocument;
    }
    this.getFileName();
  }

  initData() {
    this.data = this.data || {};
    this.documentLinkedToEnums = Array.from(
      new Set([...(this.data.documentLinkedToEnums || []), ...(this.documentLinkedToEnums || [])]),
    );
  }

  setDocument() {
    this.labelFileExtension = AddDocumentComponent.getLabelFileExtension(this.documentDto.name);
    this.selectedCategories = [];
    if (!isNil(this.documentDto.categories)) {
      this.documentDto.categories.forEach((category) => {
        this.selectedCategories.push({
          id: category.id,
          label: category.name,
        });
      });
    }
  }

  static getLabelFileExtension(fullFilename: string): string {
    const arr = fullFilename.split('.');
    return arr[arr.length - 1];
  }

  validSave() {
    if (!this.isEditDocumentMode) {
      return this.droppedFiles.length != 0;
    }
    return this.documentDto.documentName;
  }

  async save(invalidForm: boolean, noSave: boolean) {
    console.log(this.data.isEditDocumentMode);
    this.isSubmitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.messageService.add({
        key: 'notificationKey',
        severity: 'error',
        detail: 'Some fields may contain code injection',
        summary: 'Code Injection',
      });
      return;
    }
    //Edit Document with no saving to entity
    if (noSave) {
      this.dataChangeEvent.emit(this.documentDto);
      this.closeEvent.emit();
      return;
    }
    //Add version
    if (!this.isEditDocumentMode && this.isAddVersionMode) {
      console.log('Add version');
      let documentUploaded: Document = this.droppedFiles[0];
      let documentToUpdate: Document = this.data.document;
      await this.documentsService.removeStagingTagFromDocument(documentUploaded.id).toPromise();
      this.documentsService.addVersionToDocument(documentToUpdate.id, documentUploaded.id).subscribe((res) => {
        this.showSaveEditPopUpAndClose(NotificationTypeEnum.Save);
      });
    }
    //New Document
    if (!this.isEditDocumentMode && !this.isAddVersionMode) {
      console.log('this.documentLinkedToEnums', this.documentLinkedToEnums);
      for (const element of this.droppedFiles) {
        // await this.documentsService.removeStagingTagFromDocument(element.id).toPromise();
        if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.CAP_TABLE)) {
          await this.updateDocumentGedModeAsync(element);
          this.documentsService.saveCapTableDocument(this.africinvestEntity.id, element.id).subscribe((res) => {
            this.showSaveEditPopUpAndClose(NotificationTypeEnum.Save);
          });
        } else if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.CONTACT)) {
          await this.updateDocumentGedModeAsync(element);
          console.log(this.africinvestEntity);

          this.documentsService.saveContactDocument(this.africinvestEntity.id, element.id).subscribe((res) => {
            this.showSaveEditPopUpAndClose(NotificationTypeEnum.Save);
          });
        } else if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.MISSION_REQUEST)) {
          await this.updateDocumentGedModeAsync(element);
          this.documentsService.saveMissionRequestDocument(this.africinvestEntity.id, element.id).subscribe((res) => {
            this.showSaveEditPopUpAndClose(NotificationTypeEnum.Save);
          });
        } else if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.MISSION)) {
          this.updateDocumentGedModeAsync(element);
          this.documentsService.saveMissionDocument(this.africinvestEntity.id, element.id).subscribe((res) => {
            this.showSaveEditPopUpAndClose(NotificationTypeEnum.Save);
          });
        } else if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.GRANT)) {
          await this.updateDocumentGedModeAsync(element);
          this.documentsService
            .saveGrantRequestDocument(this.africinvestEntity.id, element.id, this.data.relatedTo.status)
            .subscribe((res) => {
              this.showSaveEditPopUpAndClose(NotificationTypeEnum.Save);
            });
        } else if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.FUND)) {
          await this.updateDocumentGedModeAsync(element);
          this.documentsService.saveFundRelatedDocument(this.africinvestEntity.id, element.id).subscribe((res) => {
            this.showSaveEditPopUpAndClose(NotificationTypeEnum.Save);
          });
        } else {
          await this.documentsService.removeStagingTagFromDocument(element.id).toPromise();
          let document: Document = this.setDocumentData(element);
          this.updateDocument(document);
        }
      }
    }
    //Edit Document
    else if (this.data.alwaysSave || (this.isEditDocumentMode && !this.isAddVersionMode)) {
      this.documentDto.parentDocument = null;
      this.updateDocument(this.documentDto);
    }
  }

  //Deal and company
  updateDocument(document: Document) {
    if (this.documentLinkedToEnums.includes(DocumentLinkedToEnum.DEAL) && this.dealId) {
      this.documentsService
        .updateDealDocument(document, this.documentLinkedToEnums.includes(DocumentLinkedToEnum.ESG), this.dealId, true)
        .subscribe((res) => {
          this.showSaveEditPopUpAndClose(NotificationTypeEnum.Edit);
        });
    } else {
      this.documentsService
        .updateDocument(document, this.documentLinkedToEnums.includes(DocumentLinkedToEnum.ESG), this.data.isVersion)
        .subscribe((res) => {
          this.showSaveEditPopUpAndClose(NotificationTypeEnum.Edit);
          this.dataChangeEvent.emit(res);
        });
    }
  }

  //Temporary: save logic to be changed
  async updateDocumentGedModeAsync(document: Document) {
    if (this.isFullDetailsGedMode) {
      await this.documentsService.updateDocument(document, false, this.data.isVersion).toPromise();
    } else {
      await this.documentsService.removeStagingTagFromDocument(document.id).toPromise();
    }
  }

  setDocumentData(element: any, doc?: Document): Document {
    let document: Document = doc == null ? new Document() : { ...doc };
    document.id = element.id;
    document.name = element.name;
    document.documentName = element.documentName;
    document.description = element.description;
    document.summary = element.summary;
    if (this.africinvestEntity != null) {
      document.africInvestEntityDto = { id: this.africinvestEntity.id };
    }
    document.relatedTo = element.relatedTo;
    document.year = element.year;
    document.categories = element.categories;
    document.expireDate = element.expireDate;
    document.notifyMe = element.notifyMe;
    document.years = element.years;
    document.months = element.months;
    document.weeks = element.weeks;
    document.days = element.days;
    document.documentSource = element.documentSource;
    return document;
  }

  showSaveEditPopUpAndClose(notificationTypeEnum: NotificationTypeEnum): void {
    this.globalMessageService.NotificationPopupGenerator(
      NotificationStatusEnum.Success,
      notificationTypeEnum,
      EntityEnum.DOCUMENT,
    );
    this.dataChangeEvent.emit();
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }

  getFileName() {
    if (!this.documentDto.documentName) this.documentDto.documentName = this.documentDto.name;
  }

  updateDocumentName($event) {
    this.documentDto.documentName = $event;
  }

  handleCategoryChange() {
    this.selectedCategories.length != 0
      ? (this.documentDto.categories = this.selectedCategories)
      : (this.documentDto.categories = null);
  }

  transformTagTorelatedToObject(textInput) {
    if (textInput) {
      if (textInput.startsWith('#') && !this.documentDto.relatedTo.find((el) => el.name == textInput)) {
        let item = new AfricinvestEntity();
        item.name = textInput;
        item.type = 'TAG';
        if (this.documentDto.relatedTo == null) this.documentDto.relatedTo = [];
        this.documentDto.relatedTo.push(item);
        this.searchAutocomplete.hideMenu();
      }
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

  validate(task: any) {
    let updateTask = task.task;
    let taskId = updateTask.id;
    let documentUploaded: Document = this.droppedFiles[0];
    let documentToUpdate: Document = this.data.relatedDocument;

    this.documentsService.addVersionToDocument(documentToUpdate.id, documentUploaded.id).subscribe((res) => {
      this.tasksService.setUpdateTaskActive(taskId).subscribe((result) => {
        console.log(result);
      });
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  openDocumentExpireDate() {
    let windowConf = { ...DOCUMENT_EXPIRY_DATE };
    windowConf.tutoInfo = INTRO_CONFIG_DOCUMENT.expiryDate;
    let data: any;
    data = { doc: this.documentDto };
    this.windowService
      .openWindowDeprecated(
        DocumentExpiryDateComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Document Expiry Date'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.updateDocumentsExpiryDate(res);
        });
      });
  }

  updateDocumentsExpiryDate(doc: any) {
    this.documentDto.expireDate = doc.expireDate;
    this.documentDto.notifyMe = doc.notifyMe;
    this.documentDto.years = doc.years;
    this.documentDto.months = doc.months;
    this.documentDto.weeks = doc.weeks;
    this.documentDto.days = doc.days;
  }

  handleUploadFinished($event: number) {
    this.documentService.droppedFiles = this.droppedFiles;
    this.documentService.handleUploadFinished($event);
  }
  uploadFinishedEvent($event) {
    console.log('finsihed');

    this.droppedFiles.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }

  autoFillEdmFieldsUsingAi(id: number) {
    this.documentService.showProgressBar = true;

    this.documentsService.autoFillEdmFieldsUsingAi(id).subscribe({
      next: (res) => {
        this.documentDto.categories = res.categories;

        this.selectedCategories = [
          ...res.categories.map((category) => ({
            id: category.id,
            label: category.name,
          })),
        ];

        this.documentDto.year = res.year;
        this.documentDto.summary = res.summary;
        this.documentService.showProgressBar = false;
      },
      error: (err) => {
        console.error('Error while autofilling document fields:', err);
        this.documentService.showProgressBar = false;

        // Optional: show a user-friendly message
        this.messageService.add({
          key: 'notificationKey',
          severity: 'error',
          summary: 'Autofill Failed',
          detail: 'An error occurred while autofilling document data. Please try again.',
        });
      },
    });
  }
}

export class RelatedToParameters {
  relatedTo: any = [];
  filteredRelatedTo: any[] = [];
  newTag: string;
}
