import {
  AfterViewInit,
  Component,
  ElementRef,
  EventEmitter,
  Inject,
  Input,
  OnInit,
  Optional,
  Output,
  ViewChild,
} from '@angular/core';
import { AutoComplete } from 'primeng/autocomplete';
import { Subject } from 'rxjs';
import { delay, mergeMap } from 'rxjs/operators';
import { ConfirmationDialogService } from 'window-lib';
import { CustomSearchEntityEnum } from '../../../search-directive/models/SearchableEntityEnum';
import { WindowDisplayConfiguration } from '../../config/window-display-configuration';
import { PermissionServiceInterface as PermissionService } from '../../interfaces/permission-service-interface';
import { SearchAutoCompleteServiceInterface as SearchAutoCompleteService } from '../../interfaces/search-auto-complete-service-interface';
import { SearchServiceInterface as SearchService } from '../../interfaces/search-service-interface';
import { UploadServiceInterface as UploadService } from '../../interfaces/upload-service-interface';
import { FeatureToggleServiceInterface } from '../../../sectors-tree-directive/interfaces/feature-toggle-service.interface';

@Component({
  selector: 'app-search-auto-complete',
  templateUrl: './search-auto-complete.component.html',
  styleUrls: ['./search-auto-complete.component.css', './dark-search-auto-complete.css'],
})
export class SearchAutoCompleteComponent implements OnInit, AfterViewInit {
  dealId: number;
  windowDisplayConfig: WindowDisplayConfiguration;
  entries: any[] = [];
  autocompleteEntries: { [key: string]: any } = {};
  imageEntry: { [key: string]: any } = {};
  countryEntry: { [key: string]: any } = {};
  newEntity: any;
  translation: any;
  profilePicture: string | ArrayBuffer;
  contactEnum: CustomSearchEntityEnum = CustomSearchEntityEnum.CONTACT;
  companyEnum: CustomSearchEntityEnum = CustomSearchEntityEnum.COMPANY;
  shouldDisplayAllData = false;
  isSearchOnModeHistoryCanceled = false;
  lastFromHistoryMode = true;
  searchText: string = '';
  searchHistoryMode = true;

  private _model: any[] = [];
  get model(): any {
    return this._model;
  }

  searchClick = new Subject<boolean>();
  searchSelect = new Subject<Entity>();
  toggleSearchHistory = new Subject<boolean>();

  @Input()
  set model(value: any) {
    if (value === undefined || value === null) {
      this._model = [];
    } else if (!Array.isArray(value)) {
      this._model = [value];
    } else {
      this._model = value;
    }
  }

  @Input() searchableEntities: CustomSearchEntityEnum[];
  @Input() isMultipleSelection: boolean = false;
  @Input() isRequired: boolean = false;
  @Input() shouldForceSelection: boolean = true;
  @Input() shouldDisplayDeals: boolean = false;
  @Input() isFieldRequired: boolean = false;
  @Input() isDisabled: boolean = false;
  @Input() searchMethod = this.searchService?.searchByWordAndEntities;
  @Input() requireMessage: string = 'Field is required';
  @Input() shouldOpenWindow: boolean = false;
  @Input() isDisplayed: boolean = true;
  @Input() isCompanyInvestor: boolean = false;
  @Input() companyCategory: string = 'other';
  @Input() isSubmitted: boolean = false;
  @Input() appendTo: any = null;
  @Input() searchHistoryActive = false;
  @Input() isAddEntityActive: boolean = true;
  @Input() protectedItems: any[] = [];
  @Input() protectedItemKey: string = 'id';

  @Output() onAddNewEntity: EventEmitter<any[]> = new EventEmitter<any[]>();
  @Output() modelChange: EventEmitter<any[]> = new EventEmitter<any[]>();
  @Output() onSelect: EventEmitter<any> = new EventEmitter();
  @Output() onUnselect: EventEmitter<any> = new EventEmitter();
  @Output() enterKeyPressed: EventEmitter<string> = new EventEmitter<string>();
  @Output() keydownEnter: EventEmitter<any> = new EventEmitter<any>();

  @ViewChild('AutoCompleteInput', { static: true })
  autoCompleteInput: AutoComplete;

  @ViewChild('searchDirective', { static: true }) searchDirective;

  @ViewChild('mainDiv', { static: true })
  mainDiv: ElementRef;

  get suggessions() {
    if (this.searchHistoryActive && this.lastFromHistoryMode) {
      return this.searchDirective.searchResults
        .sort((a, b) => a.id - b.id)
        .map((elem) => {
          if (elem.entitySummary == null) {
            return elem.deal;
          }
          if (elem.entitySummary != null) {
            return elem.entitySummary;
          }
        })
        .reverse();
    }
    if (this.shouldDisplayAllData) {
      return this.searchDirective.groupedSearchResult;
    }
    return this.searchDirective.summaryGroupedSearchResult;
  }

  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    @Optional() @Inject('SearchService') public searchService: SearchService,
    @Optional() @Inject('UploadService') private uploadService: UploadService,
    @Optional() @Inject('TranslateService') private translationService: any,
    @Optional() @Inject('SearchAutoCompleteService') public searchAutoCompleteService: SearchAutoCompleteService,
    @Optional() @Inject('PermissionService') public permissionService: PermissionService,
    @Inject('FeatureToggleService') public featureToggleService: FeatureToggleServiceInterface,
  ) {
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngAfterViewInit(): void {
    /**
     * To Fix Bug related To Primeng
     * show empty message has a strange behaviour
     */
    if (this.searchHistoryActive) {
      this.fixPrimengBug();
    }
  }

  private fixPrimengBug() {
    this.searchClick.next(true);
  }

  ngOnInit(): void {
    this.getTranslation();
    this.handleHistorySearch();
  }

  getTranslation() {
    this.translationService.get('SEARCH').subscribe((data) => {
      this.translation = data;
    });
  }

  handleHistorySearch() {
    if (this.searchHistoryActive) {
      this.searchMethod = this.searchService.getSearchHistory;
      this.toggleSearchHistory.asObservable().subscribe((isHistoryOrNormal) => {
        this.searchHistoryMode = isHistoryOrNormal;
      });
      /**
       * cancel click event when selecting
       */
      this.searchSelect.asObservable().subscribe((res) => {
        this.isSearchOnModeHistoryCanceled = true;
      });

      /**
       * save the search on select click
       */
      this.searchSelect
        .asObservable()
        .pipe(
          mergeMap((currentSelectedEntity) =>
            this.searchService.saveNewSearch(currentSelectedEntity.id, currentSelectedEntity.type),
          ),
        )
        .subscribe((_) => {});

      /**
       * on switch mode
       * toggle the method of search
       * and search with " " to get all the last saved search
       */
      this.searchClick
        .asObservable()
        .pipe(delay(2))
        .subscribe((_) => {
          this.toggleSearchHistory.next(true);
          if (!this.isSearchOnModeHistoryCanceled) {
            this.autoCompleteInput.search(null, ' ', null);
          }
        });
      /**
       * refresh mechanism that should execute after canceling operation
       */
      this.searchClick
        .asObservable()
        .pipe(delay(3))
        .subscribe((_) => {
          this.isSearchOnModeHistoryCanceled = false;
          this.toggleSearchHistory.next(false);
        });
    }
  }

  addEntity() {
    if (this.newEntity) {
      if (!this.isMultipleSelection) this.model = [];
      this.model.push(this.newEntity);
      this.processAutoCompleteEntry(this.newEntity);
      this.onModelChange(this.model);
      this.emitSelectedModel();
      this.onAddNewEntity.emit(this.newEntity);
    }
  }

  private emitSelectedModels(emitter: EventEmitter<any>) {
    const selectedModel = this.isMultipleSelection ? this.model : this.model[0];
    emitter.emit(selectedModel);
  }

  emitSelectedModel() {
    this.emitSelectedModels(this.onSelect);
  }

  emitModelChange() {
    this.emitSelectedModels(this.modelChange);
  }

  containsSearchableEntity(entity: CustomSearchEntityEnum) {
    return this.searchableEntities?.includes(entity);
  }

  onModelChange(event: any[] = []) {
    // event?.stopImmediatePropagation();
    const finalModel = this.checkProtectedModels(event);

    this.model = finalModel;
    let model = this.model;
    this.model = this.removeDuplicates(model);
    this.adjustSelectedModels();
    this.emitModelChange();
  }

  checkProtectedModels(updatedItems: any[]): any[] {
    const currentModel = this.model || [];
    const updatedModel = [...updatedItems];
    const finalModel = [];

    currentModel.forEach((originalItem) => {
      const isProtected = this.protectedItems.some(
        (protectedItem) => protectedItem[this.protectedItemKey] === originalItem[this.protectedItemKey],
      );

      if (isProtected) {
        finalModel.push(originalItem);
      } else {
        const stillExists = updatedModel.some(
          (item) => item[this.protectedItemKey] === originalItem[this.protectedItemKey],
        );
        if (stillExists) {
          finalModel.push(originalItem);
        }
      }
    });

    updatedModel.forEach((newItem) => {
      const wasInOriginal = currentModel.some((item) => item[this.protectedItemKey] === newItem[this.protectedItemKey]);
      if (!wasInOriginal) {
        finalModel.push(newItem);
      }
    });

    return finalModel;
  }
  removeDuplicates(items: any[]): any[] {
    const seen = new Set<number>();
    return items.reduce((uniqueItems, item) => {
      if (!seen.has(item.id)) {
        seen.add(item.id);
        uniqueItems.push(item);
      }
      return uniqueItems;
    }, [] as any[]);
  }

  private adjustSelectedModels() {
    if (!this.isMultipleSelection && this.model.length > 1) {
      this.model.splice(0, this.model.length - 1);
    }
  }

  onEnterKeyPressed() {
    this.enterKeyPressed.emit(this.searchText);
  }

  setInputText(event) {
    this.searchText = event.target.value;
    /**
     * cancel search when clearing input
     */
    if (this.searchText === '') {
      this.autoCompleteInput.completeMethod.emit();
    }
  }

  hideMenu() {
    this.autoCompleteInput.hide();
  }

  processAutoCompleteEntry(entry: any) {
    const { type, extraDetails, id } = entry;
    if (this.autocompleteEntries.hasOwnProperty(id)) {
      return;
    }
    this.autocompleteEntries[id] = entry;
    this.loadImages(id, extraDetails, type);
    this.getCountries(id, extraDetails);
  }

  loadImages(id: any, data: any, type: any) {
    if (type === 'COMPANY') {
      this.getImage(id, data?.companyLogo);
    } else if (type === 'CONTACT') {
      this.getImage(id, data?.profilePicture || data?.businessCard);
    } else if (type === 'USER') {
      this.getImage(id, data?.image);
    }
  }

  getImageFromService(id: any, imgId: number) {
    if (imgId && id) {
      this.uploadService.downloadFile(imgId).subscribe(
        (data) => {
          this.createImageFromBlob(id, data);
        },
        (error) => {
          console.log(error);
        },
      );
    }
  }

  createImageFromBlob(id: string, image: Blob) {
    let reader = new FileReader();
    reader.addEventListener(
      'load',
      () => {
        this.imageEntry[id] = reader.result;
      },
      false,
    );

    if (image) {
      reader.readAsDataURL(image);
    }
  }

  getImage(id: any, logoId: any) {
    if (logoId) this.getImageFromService(id, logoId);
  }

  getCountries(id: any, extraDetails: any) {
    const countryName = extraDetails?.country?.replace(/\s+/g, '_');
    if (countryName) this.countryEntry[id] = `assets/img/countryFlag/${countryName}.png`;
  }

  getDescriptionCompany(id: any) {
    let description = '';
    const details = this.autocompleteEntries[id].extraDetails;
    const type = this.autocompleteEntries[id].category;
    if (type) {
      description += type;
    }
    if (details?.companySector) {
      description += `\t \u2022 \t${details.companySector}`;
    }
    return description;
  }

  getDescriptionInvestor(id: any) {
    let description = '';
    const subType = this.autocompleteEntries[id].subType;

    if (subType == 'VEHICLE') {
      description += subType;
    }
    return description;
  }

  getDescriptionContact(id: any) {
    var description = '';
    const details = this.autocompleteEntries[id]?.extraDetails;

    if (details?.jobTitle) {
      if (description != '') description += '\t\u2022\t';
      description += details.jobTitle;
    }

    if (details?.employedBy) {
      if (description != '') description += '\t\u2022\t';
      description += details.employedBy;
    }
    return description;
  }

  getDescriptionUser(id: any) {
    const details = this.autocompleteEntries[id].extraDetails;

    var description = '';
    if (details?.email) {
      description = details.email;
    }
    return description;
  }

  getDescriptionFund(id: any) {
    const details = this.autocompleteEntries[id].extraDetails;
    var description = '';

    if (details?.fundType) {
      if (description != '') description += '\t \u2022 \t';
      description += details.fundType;
    }
    if (details?.fundStatus) {
      if (description != '') description += '\t \u2022 \t';
      description += details.fundStatus;
    }
    if (details?.currency) {
      if (description != '') description += '\t \u2022 \t';
      description += details.currency;
    }

    return description;
  }

  getTooltipDescriptionForCompany(id: any) {
    const details = this.autocompleteEntries[id].extraDetails;
    var description = '';

    if (this.autocompleteEntries[id]?.type) {
      description += `${this.translation.CATEGORY}: ${this.autocompleteEntries[id]?.type}\n`;
    }
    if (details?.businessDescription) {
      description += `${this.translation.BUSINESS_DECRIPTION}: ${details.businessDescription}`;
    }

    return description;
  }

  getTooltipDescriptionForContact(id: any) {
    const details = this.autocompleteEntries[id].extraDetails;
    var description = '';

    if (details?.jobTitle) {
      description += `${this.translation.JOB_TITLE}: ${details.jobTitle}\n`;
    }

    if (details?.employedBy) {
      description += `${this.translation.EMPLOYED_BY}: ${details.employedBy}\n`;
    }

    if (details?.email) {
      description += `${this.translation.EMAIL}: ${details.email}`;
    }
    return description;
  }

  getTooltipDescriptionForUser(id: any) {
    const details = this.autocompleteEntries[id].extraDetails;
    var description = '';
    if (details?.position) {
      description += `Position: ${details.position}\n`;
    }

    if (details?.email) {
      description += `${this.translation.EMAIL}: ${details.email}\n`;
    }

    return description;
  }

  getTooltipDescriptionForFund(id: any) {
    const details = this.autocompleteEntries[id].extraDetails;
    var description = '';
    if (details?.fundType) {
      description += `${this.translation.FUND_TYPE}: ${details.fundType}\n`;
    }

    if (details?.fundStatus) {
      description += `${this.translation.FUND_STATUS}: ${details.fundStatus}\n`;
    }

    if (details?.currency) {
      description += `${this.translation.CURRENCY}: ${details.currency}\n`;
    }

    return description;
  }

  onAutoCompleteSelect(event: any) {
    this.searchSelect.next(event.value);
    if (this.shouldOpenWindow == true) {
      this.hasPermissionToOpenWindow(event.value)
        ? this.searchAutoCompleteService.openWindow(event.value)
        : this.confirmationDialogService.displayAlertModal(this.translation.ACCES_DENIED);
      this.hideAutocompleteDropdownMenu();
    } else {
      this.handleSelection();
    }
  }

  hideAutocompleteDropdownMenu() {
    this.model = [];
    this.onModelChange();
    this.autoCompleteInput.hide();
  }

  handleSelection() {
    this.emitSelectedModel();
  }

  onAutoCompleteUnselect(event: any) {
    this.onUnselect.emit(event);
  }

  showMore(event: Event, show: boolean = null) {
    event?.stopPropagation();
    if (show) {
      this.shouldDisplayAllData = true;
    } else if (show == null) {
      this.shouldDisplayAllData = !this.shouldDisplayAllData;
    }
    this.mainDiv.nativeElement.getElementsByTagName('input')[0].value = this.searchText;
  }

  get isSuggestionEmpty(): boolean {
    const suggestions = this.autoCompleteInput.suggestions;
    let isEmpty = suggestions.every((item) => item?.items?.length === 0);
    if (this.searchHistoryActive) {
      if (!this.lastFromHistoryMode) {
        return isEmpty;
      }
      return false;
    }
    return isEmpty;
  }

  resetText(event) {
    this.searchText = '';
    this.mainDiv.nativeElement.getElementsByTagName('input')[0].value = '';
  }

  hasPermission(operation) {
    return this.featureToggleService.isCompanyPortal() ? true : this.permissionService.hasPermission(operation);
  }

  hasPermissionToOpenWindow(entity): boolean {
    const permissionMap = {
      COMPANY: () => this.hasPermission('editCompany'),
      CONTACT: () => this.hasPermission('editContact'),
      USER: () => this.hasPermission('addUser'),
      FUND: () => this.hasPermission('editFund'),
      INVESTOR: () => (entity.subType === 'VEHICLE' ? true : this.hasPermission('editInvestor')),
      FUNDRAISING: () => this.hasPermission('editFundRaising'),
      DEAL: () =>
        entity.concreteStatus == 'Exited' || entity.concreteStatus == 'In Portfolio'
          ? this.hasPermission('editPortfolioCompanies')
          : this.hasPermission('editDeal'),
    };

    return permissionMap[entity.type]?.() ?? true;
  }

  onSearchClick() {
    if (this.searchText === '' || !this.searchText || this.searchText === ' ') {
      this.searchClick.next(true);
    }
  }

  search(searchDirective: any, $event: any) {
    if (this.searchHistoryActive) {
      this.lastFromHistoryMode = this.searchHistoryMode;
      if (this.shouldDisplayDeals && !this.searchHistoryMode) {
        searchDirective.asyncGroupedSearch(
          $event,
          this.searchService.searchByWordAndEntitiesAndDeal,
          this.searchableEntities,
        );
      } else {
        searchDirective.asyncSearch($event, this.searchMethod);
      }
    } else {
      searchDirective.asyncGroupedSearch(
        $event,
        this.shouldDisplayDeals ? this.searchService.searchByWordAndEntitiesAndDeal : this.searchMethod,
        this.searchableEntities,
      );
    }
  }

  get isShowMareVisible() {
    if (this.searchHistoryActive) {
      return !this.isSuggestionEmpty && !this.lastFromHistoryMode;
    }
    return !this.isSuggestionEmpty;
  }

  get isNoResultVisible() {
    if (this.searchHistoryActive) {
      return this.isSuggestionEmpty && !this.lastFromHistoryMode;
    }
    return this.isSuggestionEmpty;
  }
  keydownEnterEvent(event: any) {
    this.keydownEnter.emit(event);
  }
}

export interface Entity {
  id: number;
  type: string;
}
