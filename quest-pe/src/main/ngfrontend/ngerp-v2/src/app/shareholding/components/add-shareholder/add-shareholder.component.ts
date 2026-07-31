import { Component, OnInit, Output, EventEmitter, ViewChild, Input, Renderer2, ElementRef } from '@angular/core';
import { MessageService, SelectItem } from 'primeng/api';
import { AddCompanyComponent } from 'src/app/utils/components/add-company/add-company.component';

import { AddSummarizedContactComponent } from 'src/app/utils/components/add-summarized-contact/add-summarized-contact.component';
import { Shareholder } from 'src/app/shareholding/models/shareholder';
import { CompanyShareholders } from 'src/app/shareholding/models/company-shareholders';
import { ShareholderService } from 'src/app/shareholding/services/shareholder.service';
import { Deal } from '../../../pipeline/models/Deal';
import { Spv } from '../../../portfolio/models/spv';
import { SearchService } from '../../../utils/services/search.service';
import { ConfirmationDialogService, WindowService, WindowConfigService } from 'window-lib';
import { isNil } from 'lodash';
import { SearchDirective, AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { ADD_COMPANY_CONFIG } from '../../../utils/components/add-company/company.config';
import { SUMMARIZED_CONTACT_CONFIG } from '../../../utils/components/add-summarized-contact/summarized-contact.config';
import { ShareholderState } from '../../models/shareholder-state';
import { OtherShareholder } from '../../models/other-shareholder';
import { NotificationStatusEnum, WindowDisplayConfiguration } from 'models-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-add-shareholder',
  templateUrl: './add-shareholder.component.html',
  styleUrls: ['./add-shareholder.component.css'],
  providers: [],
})
export class AddShareholderComponent extends AuditComponent implements OnInit {
  @ViewChild('searchDirective', { static: true }) schDirective: SearchDirective;

  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();

  @Input() data;
  shareholder: Shareholder;
  companyShareholder: CompanyShareholders;
  shareholderState: ShareholderState;

  shareholderTypes: SelectItem[];

  allShareholders: Shareholder[];
  history: Shareholder[] = [];
  deleted: any[] = [];
  searchableEntities: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.INVESTOR,
    CustomSearchEntityEnum.USER,
    CustomSearchEntityEnum.FUND,
    CustomSearchEntityEnum.SPV,
  ];
  windowDisplayConfig: WindowDisplayConfiguration;

  validCustomFields: boolean = true;
  hasDuplicateDate: boolean = false;
  translationData: any;
  constructor(
    public searchService: SearchService,
    private shareholderService: ShareholderService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    private translateService: TranslateService,
  ) {
    super(sharedAuditService);
    this.translateService.get('SHAREHOLDER').subscribe((res) => {
      this.translationData = res;
    });
    this.shareholder = new Shareholder();
    this.companyShareholder = new CompanyShareholders();
    this.shareholderState = new ShareholderState();
    this.allShareholders = [];
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit() {
    this.setData();
    this.getParameters();
    this.initializeShareholder();
    this.searchName({ query: ' ' });
  }
  getParameters() {
    this.shareholderService.getShareholderParameters().subscribe((res) => {
      this.shareholderTypes = res.types;
      this.selectDefaultShareholderType();
    });
    this.schDirective.searchResults.push(new OtherShareholder());
  }
  selectDefaultShareholderType() {
    if (isNil(this.shareholder.id)) {
      this.shareholderTypes.forEach((shareholderType: any) => {
        if (shareholderType.defaultValue) {
          this.shareholder.type = shareholderType;
        }
      });
    }
  }
  initializeShareholder() {
    if (!isNil(this.shareholder.id)) {
      this.shareholderState.editMode = true;
      if (isNil(this.shareholder.shareholder)) this.shareholder.shareholder = new OtherShareholder();
      this.allShareholders.map((data) => {
        if (data.shareholder == null) data.shareholder = new OtherShareholder();
        if (data.shareholder.name === this.shareholder.shareholder.name) this.history.push(data);
      });
    }
  }
  setData() {
    console.log(this.data);
    if (this.data.readOnly) {
      this.shareholder = this.data.entity;
    } else {
      this.shareholder = isNil(this.data.originalShareholder) ? new Shareholder() : this.data.originalShareholder;
      this.allShareholders = isNil(this.data.allShareholders) ? [] : this.data.allShareholders;
    }
  }
  saveShareholder(invalidForm: boolean) {
    this.shareholderState.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    this.companyShareholder.shareholder = this.shareholder;
    this.shareholderService.saveShareholder(this.data, this.companyShareholder).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  deleteShareholder(entity) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this Shareholder ?')
      .subscribe(() => {
        this.deleted[entity.id] = true;
        this.companyShareholder.shareholdersToDelete.push(entity.id);
      });
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
    if (!this.shareholder?.voteRightNumber) {
      this.shareholder.voteRightNumber = 0;
    }
  }

  searchName(event) {
    this.schDirective.asyncSearch(event, this.searchService.searchGlobalEntity, null);
  }

  clearItem(field: string) {
    switch (field) {
      case 'ShareholderType': {
        this.shareholder.type = null;
        break;
      }
      case 'Shareholder': {
        this.shareholder.shareholder = null;
        break;
      }
      default: {
        break;
      }
    }
  }

  validSave(invalidForm): boolean {
    let isValid: boolean;
    isValid =
      !isNil(this.shareholder.date) &&
      !isNil(this.shareholder.sharesCount) &&
      !isNil(this.shareholder.shareholder) &&
      !isNil(this.shareholder.type);
    if (isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }
    return isValid && this.validCustomFields;
  }

  cancel() {
    this.closeEvent.emit();
  }

  uploadFinishedEvent($event) {
    console.log('finsihed');
    this.shareholder.documents.forEach((file) => {
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        file.relatedTo = [];
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }

  checkNameExistance() {
    if (this.shareholderState.editMode == false) {
      this.hasDuplicateDate = this.allShareholders.some((shareholder) => {
        if (this.shareholder.shareholder.id && shareholder.shareholder.id === this.shareholder.shareholder.id) {
          return true;
        }
        return false;
      });
      if (this.hasDuplicateDate) {
        this.confirmationDialogService.displayAlertModal(this.translationData.DUPLICATE_DATE_ALERT);
      }
    }
  }
}
