import { Component, ElementRef, EventEmitter, Inject, Input, OnInit, Optional, Output, ViewChild } from '@angular/core';

import { SearchAutoCompleteServiceInterface as SearchAutoCompleteService } from '../../interfaces/search-auto-complete-service-interface';
import { SearchServiceInterface as SearchService } from '../../interfaces/search-service-interface';
import { UploadServiceInterface as UploadService } from '../../interfaces/upload-service-interface';
import { AutoComplete } from 'primeng/autocomplete';
import { CustomSearchEntityEnum } from '../../../search-directive/models/SearchableEntityEnum';

@Component({
  selector: 'custom-search-auto-complete',
  templateUrl: './custom-search-auto-complete.component.html',
  styleUrl: './custom-search-auto-complete.component.css',
})
export class CustomSearchAutoCompleteComponent implements OnInit {
  @ViewChild('AutoCompleteInput', { static: true })
  autoCompleteInput: AutoComplete;

  @ViewChild('searchDirective', { static: true }) searchDirective;

  @ViewChild('mainDiv', { static: true })
  mainDiv: ElementRef;

  autocompleteEntries: { [key: string]: any } = {};
  imageEntry: { [key: string]: any } = {};
  countryEntry: { [key: string]: any } = {};
  translation: any;
  private _model: any[] = [];
  @Input() shouldForceSelection: boolean = true;
  @Input() isMultipleSelection: boolean = false;
  @Input() searchableEntities: CustomSearchEntityEnum[];
  @Input() searchMethod = this.searchService?.searchByWordAndEntities;
  @Input() coverter = null;
  @Input() transformer = null;
  @Input() isValid = true;
  @Input() isDisabled: boolean = false;
  @Input() submitted: boolean = false;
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
  get model(): any {
    return this._model;
  }

  @Output() clearEvent: EventEmitter<any> = new EventEmitter<any>();
  @Output() modelChange: EventEmitter<any[]> = new EventEmitter<any[]>();
  @Output() onSelect: EventEmitter<any> = new EventEmitter();
  @Output() onUnselect: EventEmitter<any> = new EventEmitter();
  @Output() keydownEnter: EventEmitter<any> = new EventEmitter<any>();
  constructor(
    @Optional() @Inject('SearchService') public searchService: SearchService,
    @Optional() @Inject('UploadService') private uploadService: UploadService,
    @Optional() @Inject('TranslateService') private translationService: any,
    @Optional() @Inject('SearchAutoCompleteService') public searchAutoCompleteService: SearchAutoCompleteService,
  ) {}
  ngOnInit(): void {
    this.getTranslation();
  }

  getTranslation() {
    this.translationService.get('SEARCH').subscribe((data) => {
      this.translation = data;
    });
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
  getDescriptionUser(id: any) {
    const details = this.autocompleteEntries[id].extraDetails;

    var description = '';
    if (details?.email) {
      description = details.email;
    }
    return description;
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

  onClearEvent() {
    this.clearEvent.emit();
  }
  onModelChange(event: any[] = []) {
    this.model = event;
    let model = this.model;
    this.model = this.removeDuplicates(model);
    this.adjustSelectedModels();
    this.emitModelChange();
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
  emitModelChange() {
    this.emitSelectedModels(this.modelChange);
  }
  private adjustSelectedModels() {
    if (!this.isMultipleSelection && this.model.length > 1) {
      this.model.splice(0, this.model.length - 1);
    }
  }
  private emitSelectedModels(emitter: EventEmitter<any>) {
    const selectedModel = this.isMultipleSelection ? this.model : this.model[0];
    emitter.emit(selectedModel);
  }

  emitSelectedModel() {
    this.emitSelectedModels(this.onSelect);
  }
  onAutoCompleteUnselect(event: any) {
    this.onUnselect.emit(event);
  }
  onAutoCompleteSelect(event: any) {
    this.emitSelectedModel();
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
  get isNoResultVisible() {
    return this.isSuggestionEmpty;
  }
  get isSuggestionEmpty(): boolean {
    const suggestions = this.autoCompleteInput.suggestions;
    let isEmpty = suggestions.every((item) => item?.items?.length === 0);

    return isEmpty;
  }
  keydownEnterEvent(event: any) {
    this.keydownEnter.emit(event);
  }
}
