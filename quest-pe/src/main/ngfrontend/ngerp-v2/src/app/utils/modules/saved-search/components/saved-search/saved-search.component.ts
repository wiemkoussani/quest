import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { SavedSearchService } from '../../services/saved-search.service';
import { ConfirmationDialogService } from 'window-lib';
import { GlobalMessageService } from '../../../../services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';
import { SavedSearchDto } from '../../models/SavedSearchDto';
import { FormGroup } from '@angular/forms';

@Component({
  selector: 'app-saved-search',
  templateUrl: './saved-search.component.html',
  styleUrls: ['./saved-search.component.css'],
})
export class SavedSearchComponent implements OnInit {
  /**
   * will be replaced with enums
   */
  @Input() savedSearchType: string;
  @Input() savedSearchClass = '';

  @Input() formGroup: FormGroup;
  /**
   * the form to  save is always unknown
   */
  @Input() formToSaveAsString: any;
  /**
   * every parent component should provide its type
   */
  /**
   * when selecting the formToSaveAsString
   */
  @Output() selectedSavedSearch: EventEmitter<any> = new EventEmitter();
  /**
   * the savedSearch that will be appear in the list
   */
  savedSearchList: Partial<SavedSearchDto>[] = [];

  selectedSearch: any;
  /**
   * the updating change when clicking on edit button
   */
  updating: boolean = false;
  /**
   * search model provided for the search model component
   * it will be updated when the clicking on edit button
   */
  protected currentSearchModel: savedSearchModel = {
    name: '',
    description: '',
  };
  /**
   * a shallow copy for the current edited saved search
   */
  currentEditingSearch: Partial<SavedSearchDto> = {};
  @Output() saveNewSearch = new EventEmitter();
  saving: boolean = false;

  constructor(
    private savedSearchService: SavedSearchService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit(): void {
    this.refreshSavedSearchList();
    console.log(this.formGroup);
  }

  protected emitSavedSearchOnSelect(savedSearchElement: Partial<SavedSearchDto>) {
    this.selectedSavedSearch.emit({
      formPatcher: JSON.parse(savedSearchElement.savedSearchContent),
      name: savedSearchElement.savedSearchName,
    });
  }

  public refreshSavedSearchList() {
    this.savedSearchService
      .getAllSavedSearchOfType(this.savedSearchType)
      .toPromise()
      .then((savedSearchList) => {
        this.savedSearchList = [];
        savedSearchList.forEach((savedSearch) => {
          this.savedSearchList.push(savedSearch);
        });
      });
    console.log(this.formGroup.value);
  }

  protected onDeleteSearch(currentSavedSearch: Partial<SavedSearchDto>) {
    this.confirmationDialogService
      .displayConfirmModal('Are you sure you want to delete this search ?')
      .subscribe(() => {
        this.savedSearchService.deleteSavedSearchById(currentSavedSearch.id).subscribe((res) => {
          this.refreshSavedSearchList();
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'search deleted",',
            'Success',
          );
        });
      });
  }

  protected toggleSavedSearchModel(element: Partial<SavedSearchDto>) {
    this.openSavedSearchModel();
    this.currentEditingSearch = { ...element };
    this.currentSearchModel.name = element.savedSearchName;
    this.currentSearchModel.description = element.description;
  }

  protected onModelCheckClick() {
    if (this.updating) {
      this.savedSearchService
        .updateSavedSearchById(
          this.currentEditingSearch.id,
          this.currentSearchModel.name,
          this.currentSearchModel.description,
        )
        .subscribe((res) => {
          this.refreshSavedSearchList();
          this.closeModel();
        });
    }
    if (this.saving) {
      console.log(this.formToSaveAsString);
      this.savedSearchService
        .saveSearchOfSpecificType(
          this.currentSearchModel.name,
          this.formGroup.value,
          this.savedSearchType,
          this.currentSearchModel.description,
        )
        .subscribe((_) => {
          this.refreshSavedSearchList();
          this.closeModel();
        });
    }
  }
  protected closeModel() {
    this.updating = false;
    this.saving = false;
  }

  private openSavedSearchModel() {
    this.updating = true;
  }

  onSaveNewSearch() {
    this.currentSearchModel = {
      name: '',
      description: '',
    };
    this.saving = true;
    this.saveNewSearch.emit();
  }
}

export interface savedSearchModel {
  name: string;
  description: string;
}
