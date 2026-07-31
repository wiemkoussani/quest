import {
  AfterViewChecked,
  ChangeDetectorRef,
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  Input,
  NgZone,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild,
  ViewContainerRef,
  OnDestroy,
} from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';
import { DocumentLinkedToEnum, NotificationStatusEnum } from 'models-lib';
import { TranslateService } from '@ngx-translate/core';
import { DocumentsFilter } from '../../../documents/models/documentsFilter';
import { DocumentsService } from '../../../documents/services/documents.service';
import { classModeEnum, DocumentPreviewComponent, TableDirective } from 'utils-lib';
import { UntypedFormBuilder } from '@angular/forms';
import {
  entityBuilderTypeEnum,
  EntityComponentBuilderService,
  getValueWithKeyEqual,
} from 'src/app/utils/services/entity-component-builder.service';
import { EntityRelatedDto } from 'src/app/bidirectional-relations/models/EntityRelatedDto';
import { TableUtil } from '../../../utils/models/table-util';
import { TableConfig } from '../../../documents/quest-documents-list.config';
import { RelatedToParameters } from '../../../documents/components/quest-documents/quest-documents.component';
import { SearchService } from '../../../utils/services/search.service';
import { AIConversation } from '../../../../../../ngerp-libraries/projects/models-lib/src/lib/chatbot/ai-conversation';
import { Subscription } from 'rxjs';
import { MessageService } from 'primeng/api';
import { AiConversationService } from '../../services/ai-conversation.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { MessageDto } from '../../models/MessageDto';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { ConversationMode } from '../../../../../../ngerp-libraries/projects/models-lib/src/lib/chatbot/conversation-mode';

@Component({
  selector: 'app-chat-section',
  templateUrl: './chat-section.component.html',
  styleUrl: './chat-section.component.css',
})
export class ChatSectionComponent implements OnInit, AfterViewChecked, OnChanges, OnDestroy {
  /** Document references from upload; empty means quest mode */

  conversationMode: ConversationMode = ConversationMode.ALL;
  isLoadingDocuments: boolean = false;
  translatedData: any;

  @Input() conversationId: number;
  conversation: AIConversation;
  documentId: number;

  messages: MessageDto[] = [];

  userInput: string = '';

  @ViewChild('categories') categoriesTreeDirective;
  documentFilterForm: any = this.formBuilder.group({
    funds: [[]],
    years: [[]],
    relatedToList: [[]],
    categories: [[]],
  });
  tableDirective: TableDirective;
  // module selection
  selectedModules: any[] = [];
  ModulesData: any;
  documentLinkedToEnums: DocumentLinkedToEnum[] = [DocumentLinkedToEnum.CONTACT];
  documentsFilter: DocumentsFilter;
  // display documents
  tableUtil: any;

  documents = [];
  documentSources: any[] = [];
  @Output() onPageStartLoad: EventEmitter<any> = new EventEmitter<any>();
  @Output() onPageEndLoad: EventEmitter<any> = new EventEmitter<any>();
  isOtherOptionsDisabled: boolean = false;
  //sideBar
  openedSideBar: boolean = false;
  relatedToParam: RelatedToParameters = new RelatedToParameters();
  leftButtonVisible: boolean = false;
  rightButtonVisible: boolean = true;
  startYearFilter: number = new Date().getFullYear();
  numberYearFilter: number = 10;
  yearsFilter: number[] = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
  isResponding: boolean = false;
  @Input() getConversationsCall!: () => void;
  editedName: string;
  /******************document display ***********************/
  @ViewChild('Container', { read: ViewContainerRef }) container: ViewContainerRef;
  protected readonly classModeEnum = classModeEnum;
  private messageSubscription?: Subscription;
  @ViewChild('chatHistory') private chatHistoryContainer!: ElementRef;
  maxSelection: number = 3;
  //contains the id of selected documents
  selectedDocumentIds: Set<number> = new Set();
  selectedDocuments = [];

  allAccessibleIds: number[] = [];
  allIdsLoading: boolean = true;
  // This will track checkbox states
  documentSelectionMap: { [key: string]: boolean } = {};

  constructor(
    private sanitizer: DomSanitizer,
    private translateService: TranslateService,
    private documentsService: DocumentsService,
    private formBuilder: UntypedFormBuilder,
    private entityComponentBuilderService: EntityComponentBuilderService,
    private searchService: SearchService,
    private messageService: MessageService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private conversationService: AiConversationService,
    public featureToggleService: FeatureToggleService,
    public globalMessageService: GlobalMessageService,
    private cd: ChangeDetectorRef,
    private ngZone: NgZone,
  ) {}

  ngOnInit(): void {
    this.startProgress();
    this.documentsService.getAccessibleDocumentIds().subscribe({
      next: (ids: number[]) => {
        this.allAccessibleIds = ids;
        this.allIdsLoading = false;
        console.log(`Fetched ${ids.length} accessible document IDs`);
        this.completeProgress();
      },
      error: (err) => {
        console.error('Failed to fetch accessible IDs', err);
        this.allIdsLoading = false;
        this.completeProgress();
      },
    });
    console.log('conversation id passed by parent :', this.conversationId);
    this.getTranslation();
    if (this.conversationId) {
      this.getConversation(this.conversationId);
    }
  }

  // Retrieve translated labels for the UI and store them
  getTranslation() {
    this.translateService.get('DOCUMENT').subscribe((res) => {
      this.translatedData = res;
    });
  }

  private startProgress(): void {
    this.ngZone.runOutsideAngular(() => {
      this.interval = setInterval(() => {
        this.ngZone.run(() => {
          // Stop if already completed
          if (this.value === 100) {
            clearInterval(this.interval);
            return;
          }

          this.value += 20;

          if (this.value >= 90) {
            this.value = 90;
            clearInterval(this.interval); // stop fake loading
          }
        });
      }, 2000);
    });
  }

  private completeProgress(): void {
    // Stop interval if still running
    if (this.interval) {
      clearInterval(this.interval);
    }

    // Force 100 inside Angular zone
    this.ngZone.run(() => {
      this.value = 100;
    });
  }

  ngOnDestroy(): void {
    if (this.interval) {
      clearInterval(this.interval);
    }
  }

  /*********************************** external documents section **************************************/

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['conversationId'] && !changes['conversationId'].isFirstChange()) {
      if (this.messageSubscription) this.messageSubscription.unsubscribe();
      this.getConversation(this.conversationId);
    }
  }

  getConversation(conversationId: number) {
    this.isResponding = false;
    this.messages = [];
    this.documentSelectionMap = {};
    this.conversationService.getConversation(conversationId).subscribe((conversation: AIConversation) => {
      this.getConversationsCall();

      console.log('Attempting to get conversation :', conversation);
      this.conversation = conversation;
      console.log('Saved Conversation', this.conversation);
      this.editedName = conversation.name;

      this.messages = conversation.messages;

      this.cd.detectChanges();
      this.scrollToBottom();

      if (this.conversation.conversationMode == ConversationMode.UPLOAD && this.conversation.documentDto) {
        console.log('Found Document  : ', this.conversation.documentDto);

        this.conversationMode = this.conversation.conversationMode;
        this.displayDocumentById();

        console.log('Attempting to get reference document ');
        this.selectedDocumentIds.add(this.conversation.documentDto?.id);
        this.selectedDocuments.push(this.conversation.documentDto);
      } else if (this.conversation.conversationMode == ConversationMode.SELECT) {
        console.log('External Document Not Found');
        console.log('initialize internal document table');
        this.conversationMode = this.conversation.conversationMode;
        this.initializeInternalDocumentChat();
      } else if (this.conversation.conversationMode == ConversationMode.ALL) {
        console.log('attempting to create all mode conversation');
        this.conversationMode = this.conversation.conversationMode;
        if (!this.allIdsLoading) {
          // IDs are ready
          this.selectedDocumentIds = new Set(this.allAccessibleIds);
        } else {
          console.log('ALL mode: waiting for accessible IDs...');
          // Optionally subscribe to finish
          const sub = this.documentsService.getAccessibleDocumentIds().subscribe((ids: number[]) => {
            this.allAccessibleIds = ids;
            this.allIdsLoading = false;
            this.selectedDocumentIds = new Set(ids);
            sub.unsubscribe(); // clean up
          });
        }
      } else {
        console.log('old conversation with no conversation mode (=null)');
      }
      console.log('Attempting to refresh conversations');
    });
    console.log('change, history from database are : ', this.messages);
  }

  displayDocumentById() {
    console.log('Display Document ById', this.conversation);

    if (!this.container) {
      console.warn('No container available for this conversation');
      return;
    }

    this.container.clear();

    const profileFactory = this.componentFactoryResolver.resolveComponentFactory(DocumentPreviewComponent);
    const documentPreviewComponent = profileFactory.create(this.container.injector);

    documentPreviewComponent.instance.data = {
      id: this.conversation.documentDto.id,
      name: this.conversation.documentDto.documentName,
    };

    this.container.insert(documentPreviewComponent.hostView);
  }

  sendMessage() {
    if (!this.userInput.trim()) return;

    const userMessageDto: MessageDto = {
      content: this.userInput,
      conversationId: this.conversationId,
      sender: 'USER',
      timestamp: new Date().toISOString(),
      attachedFiles: this.getSelectedDocumentsInfo().map((doc) => ({ fileName: doc.name })),
    };
    if (this.selectedDocumentIds.size == 0) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Please select at least one document before sending a message.',
        'NO DOCUMENT SELECTED',
      );
      return;
    }
    this.messages.push(userMessageDto);

    this.userInput = '';
    this.isResponding = true;
    this.cd.detectChanges();
    this.scrollToBottom();

    this.conversationService
      .streamMessage(Array.from(this.selectedDocumentIds), userMessageDto, (chunk) => {
        // update last bot message or push a new one
        const lastMessage = this.messages[this.messages.length - 1];
        if (lastMessage?.sender === 'BOT') {
          lastMessage.content += chunk;
        } else {
          const botMessageDto: MessageDto = {
            content: chunk,
            conversationId: this.conversationId,
            sender: 'BOT',
            timestamp: lastMessage.timestamp,
          };

          this.messages.push(botMessageDto);
        }
        this.cd.detectChanges();
        this.scrollToBottom();
      })
      .then(() => {
        this.isResponding = false;
      })
      .catch((err) => {
        console.error(err);
        this.isResponding = false;

        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Error,
          'AI service is currently unavailable. Please try again later.',
          'SERVICE UNAVAILABLE',
        );
      });
  }

  getInputPlaceholder(): string {
    if (this.conversation?.conversationMode != ConversationMode.SELECT) {
      return 'Type your message...';
    }
    const count = this.selectedDocumentIds.size;
    return `Ask about ${count} selected document${count > 1 ? 's' : ''}...`;
  }

  /*********************************** quest documents section **************************************/

  // Reset all applied filters and form values to initial state
  resetFilter() {
    if (this.categoriesTreeDirective != null) {
      this.categoriesTreeDirective.resetTree();
    }
    //objects in front
    this.documentFilterForm.relatedToList = [];
    this.documentFilterForm.years = [];
    this.documentFilterForm.categories = [];
    this.documentFilterForm.funds = [];
    // contain ids of the previous objects
    this.documentsFilter.years = [];
    this.documentsFilter.categories = [];
    this.documentsFilter.funds = [];
    this.documentsFilter.relatedToList = [];
  }

  // Apply all filters and refresh the table with updated results
  filterAll() {
    console.log('document linked to enums :', this.documentLinkedToEnums);
    this.isLoadingDocuments = true;
    this.documentsService.filter.next(this.documentsFilter);
    this.cd.detectChanges();
    this.tableDirective.reloadPage();
    this.clearDocumentSelection();
  }

  getDirectTranslation(key: string) {
    let string = null;
    this.translateService.get(key).subscribe((res) => {
      string = res;
    });
    return string;
  }

  /***** filter by modules *****/

  // Initialize the tree structure with different document modules (Contact, Company, Deal, etc.)
  initTreeModules() {
    let parentNodes = [
      {
        label: this.translatedData.FOLDER?.CONTACT ?? 'Contact',
        expanded: true,
        id: 'CONTACT',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_CONTACTS',
        selectable: false,
        leaf: false,
      },
      {
        label: this.translatedData.FOLDER?.DEAL ?? 'Deal',
        expanded: false,
        id: 'DEAL',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_PIPELINE',
        selectable: false,
        leaf: false,
      },
      {
        label: this.translatedData.FOLDER?.COMPANY ?? 'Company',
        id: 'COMPANY',
        expanded: false,
        children: [],
        visibilityKey: 'HOME.SIDEBAR_COMPANIES',
        selectable: false,
        leaf: false,
      },
      {
        label: this.translatedData.FOLDER?.FUND ?? 'Fund',
        expanded: false,
        id: 'FUND',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_FUNDS',
        selectable: false,
        leaf: false,
      },
      {
        label: this.translatedData.FOLDER?.INVESTOR ?? 'Investor',
        expanded: false,
        id: 'INVESTOR',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_INVESTORS',
        selectable: false,
        leaf: false,
      },
      {
        label: this.translatedData.FOLDER?.VEHICLE ?? 'Vehicle',
        expanded: false,
        id: 'VEHICLE',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_INVESTORS',
        selectable: false,
        leaf: false,
      },
      {
        label: this.translatedData.FOLDER?.SPV ?? 'SPV',
        expanded: false,
        id: 'SPV',
        children: [],
        visibilityKey: 'HOME.SIDEBAR_PORTFOLIO_SPV',
        selectable: false,
        leaf: false,
      },
    ];
    this.documentsService.getAllDocumentsSources().subscribe((sources) => {
      sources.forEach((source) => {
        const parentNode = parentNodes.find((node) => node.id === source.moduleName);
        if (parentNode) {
          parentNode.children.push({
            label: this.getDirectTranslation(source.sectionName) ?? source.sectionName,
            id: source.id,
            expanded: true,
            selectable: true,
            leaf: true,
          });
        }
      });
      parentNodes = parentNodes.filter((node) => this.featureToggleService.isVisible(node.visibilityKey));
      this.ModulesData = parentNodes;

      this.cd.detectChanges(); // force DOM update
      this.setFirstModuleByDefault();
    });
  }

  // Handle selection of a tree node: allow only one node at a time and apply corresponding filter
  onModuleSelect(event: any) {
    const justSelected = event.node;
    this.selectedModules = [justSelected];
    this.setLinkedEnum(event.node.id);
    this.setDocumentSource(event.node.id);
    this.isOtherOptionsDisabled = true;
    this.isLoadingDocuments = true;

    this.resetFilter();
    this.filterAll();
    this.cd.detectChanges(); // force table to update
  }

  setFirstModuleByDefault() {
    const firstNode = this.ModulesData[0]?.children[0];
    if (firstNode) {
      this.selectedModules = [firstNode];
      this.setLinkedEnum(firstNode.id);
      this.setDocumentSource(firstNode.id);

      this.cd.detectChanges();
      this.resetFilter();
      this.filterAll();
    }
  }

  // Handle deselection of a tree modules: reselect 'Contact' if nothing is selected
  onModuleUnselect(event: any) {
    this.setFirstModuleByDefault();
    this.isOtherOptionsDisabled = true;
    this.isLoadingDocuments = true;
    this.cd.detectChanges();
  }

  // Map selected module ID to its corresponding enum and load filtered documents
  setLinkedEnum(id: string): void {
    const enumMap: { [key: string]: DocumentLinkedToEnum } = {
      CONTACT: DocumentLinkedToEnum.CONTACT,
      DEAL: DocumentLinkedToEnum.DEAL,
      FUND: DocumentLinkedToEnum.FUND,
      INVESTOR: DocumentLinkedToEnum.INVESTOR,
      VEHICLE: DocumentLinkedToEnum.VEHICLE,
      COMPANY: DocumentLinkedToEnum.COMPANY,
      SPV: DocumentLinkedToEnum.SPV,
    };

    this.documentLinkedToEnums = enumMap[id] ? [enumMap[id]] : [];
    this.documentsFilter.linkedToEnums = this.documentLinkedToEnums;
  }

  setDocumentSource(id: string): void {
    this.documentSources = [];
    this.documentSources.push(id);
    this.documentsFilter.documentSources = this.documentSources;
  }

  /***** diplay filtered documents *****/

  loadTable() {
    this.initDocumentServiceFilter(false); // pass flag: do not reload yet
    this.tableUtil = new TableUtil(
      this.documentsService.getQuestDocumentsByStatusNotError,
      this.documentsService.getConversationDocumentsTableColumns,
      TableConfig.convertor,
      TableConfig.getFieldMapping(),
    );
  }

  // modify initDocumentServiceFilter
  initDocumentServiceFilter(reload: boolean = true) {
    this.documentsFilter = new DocumentsFilter();

    if (this.documentLinkedToEnums?.length) {
      this.documentsFilter.linkedToEnums = [...this.documentLinkedToEnums];
    }

    if (this.documentSources?.length) {
      this.documentsFilter.documentSources = [...this.documentSources];
    }

    // Clear selection
    this.selectedDocumentIds.clear();
    this.selectedDocuments = [];

    if (reload) {
      this.documentsService.filter.next({ ...this.documentsFilter });
    }
  }

  // Emit event when document table begins loading and disable UI interactions
  onPageStartLoading(data: any) {
    this.onPageStartLoad.emit(data);
    this.isLoadingDocuments = true;
    this.isOtherOptionsDisabled = true;
  }

  // Emit event when document table finishes loading and re-enable UI interactions
  onPageEndLoading(data: any) {
    this.onPageEndLoad.emit(data);
    this.cd.detectChanges();
    this.isLoadingDocuments = false;
    this.isOtherOptionsDisabled = false;
  }

  // view related to entity
  onViewRelatedTo(entity: any) {
    let objectWithKeyType = getValueWithKeyEqual(entityBuilderTypeEnum, entity, 'type');
    if (objectWithKeyType) {
      let mappedEntity: EntityRelatedDto = {
        entityRelatedId: objectWithKeyType.id,
        entityRelatedType: objectWithKeyType.type,
      };
      this.entityComponentBuilderService.openEntityWindow(mappedEntity).then();
    }
  }

  /***** sidebar filter ******/

  openSideBar() {
    this.openedSideBar = true;
  }

  closeSideBar() {
    this.openedSideBar = false;
  }

  // Search across investors, companies, contacts, funds, and tags for related documents
  searchRelatedToField(event) {
    let aux: any[] = [];
    this.searchService.foundInvestorsCompaniesOtherCompaniesContactsTagsFunds(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      this.relatedToParam.filteredRelatedTo = [...aux];
    });
    this.relatedToParam.newTag = event.query;
  }

  // Set selected related entities into the filter model for document filtering
  addRelatedToFilter(event) {
    this.documentsFilter.relatedToList = [];
    this.documentFilterForm.relatedToList.forEach((element) => {
      this.documentsFilter.relatedToList.push(element.id);
    });
  }

  // Update filter with selected document categories for table filtering
  addCategoriesToFilter() {
    this.documentsFilter.categories = [];
    this.documentFilterForm.categories.forEach((element) => {
      this.documentsFilter.categories.push(element.id);
    });
  }

  // Navigate to previous years in the year filter (used for pagination of year ranges)
  nextPageYearsFilter() {
    if (this.rightButtonVisible) {
      this.startYearFilter -= this.numberYearFilter;
      this.yearsFilter = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
      this.leftButtonVisible = true;
      if (this.yearsFilter.includes(1972)) this.rightButtonVisible = false;
    }
  }

  // Navigate to next years in the year filter (used for pagination of year ranges)
  previousPageYearsFilter() {
    if (this.leftButtonVisible) {
      this.startYearFilter += this.numberYearFilter;
      this.yearsFilter = this.generateYearsFilter(this.startYearFilter, this.numberYearFilter);
      if (this.startYearFilter == new Date().getFullYear()) this.leftButtonVisible = false;
      if (!this.rightButtonVisible) this.rightButtonVisible = true;
    }
  }

  // Generate an array of consecutive years starting from a given year
  generateYearsFilter(startYear: number, arrLength: number): number[] {
    let res: number[] = [];
    let y = startYear;
    for (let i = 0; i < arrLength; i++) {
      res.push(y);
      y--;
    }
    return res;
  }

  // Apply selected year filters to the document filter
  addDatesToFilter(event) {
    this.documentsFilter.years = this.documentFilterForm.years;
  }

  ngAfterViewChecked(): void {}

  /********************************* chat section *************************************/
  editConversationName(conversationId: number, newName: string): void {
    this.conversationService.editConversationName(conversationId, newName).subscribe({
      next: (conversation) => {
        console.log('editName', conversation);
        this.getConversationsCall();

        this.editedName = conversation.name;
        this.conversation = conversation;
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Name changed successfully',
          'RENAME CONVERSATION',
        );
        console.log('Edit conversation:', conversation);
      },
    });
  }

  onEnterKey(): void {
    if (this.editedName && this.editedName.trim() && this.editedName !== this.conversation?.name) {
      this.editConversationName(this.conversation?.id, this.editedName);
    }
  }

  private initializeInternalDocumentChat() {
    this.loadTable();
    this.initTreeModules();
  }

  private scrollToBottom(): void {
    try {
      this.chatHistoryContainer.nativeElement.scrollTop = this.chatHistoryContainer.nativeElement.scrollHeight;
    } catch (err) {
      console.error('Scroll failed:', err);
    }
  }

  getSelectedDocumentsInfo(): Array<{ id: number; name: string }> {
    return this.documents
      .filter((doc) => this.isDocumentSelected(doc.id))
      .map((doc) => ({
        id: doc.id,
        name: doc.documentName ?? doc.name,
      }));
  }

  removeDocumentFromSelection(docId: number) {
    if (this.isDocumentSelected(docId)) {
      this.selectedDocumentIds.delete(docId);
      this.deleteFromDocumentSelected(docId);
      this.documentSelectionMap[docId] = false;
    }

    console.log('Selected docs ids after removal:', Array.from(this.selectedDocumentIds));
    console.log('Selected docs after removal:', Array.from(this.selectedDocuments));
  }

  // select or unselect a document in the table

  handleDocumentCheckboxChange(isChecked: boolean, document: any) {
    const id = document.id;

    if (isChecked) {
      if (this.selectedDocumentIds.size >= this.maxSelection) {
        // revert
        this.documentSelectionMap[id] = false;
        return;
      }
      this.selectedDocumentIds.add(id);
      this.selectedDocuments.push(document);
    } else {
      this.selectedDocumentIds.delete(id);
      this.deleteFromDocumentSelected(id);
    }

    this.documentSelectionMap[id] = isChecked;
  }

  // return true if the document selected
  isDocumentSelected(documentId: any): boolean {
    return this.selectedDocumentIds.has(documentId);
  }

  deleteFromDocumentSelected(docId: any): void {
    const index = this.selectedDocuments.findIndex((d) => d.id === docId);
    if (index !== -1) {
      this.selectedDocuments.splice(index, 1);
    }
  }

  // clear all selected documents
  clearDocumentSelection() {
    this.selectedDocumentIds.clear();
    this.selectedDocuments = [];
  }

  protected readonly ConversationMode = ConversationMode;
  protected value: number = 0;
  interval: any;
}
