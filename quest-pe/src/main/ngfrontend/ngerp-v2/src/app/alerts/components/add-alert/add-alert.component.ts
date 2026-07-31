import { Component, OnInit, Input, Output, EventEmitter, Renderer2, ElementRef } from '@angular/core';
import { Alert } from '../../models/alert';
import { isNil } from 'lodash';
import { AlertsService } from '../../services/alerts.service';
import { SearchService } from '../../../utils/services/search.service';
import { AlertParameters } from '../../models/alert-parameters';
import { AlertState } from '../../models/alert-state';
import { noop } from 'rxjs';
import { AuditComponent, SearchableEntityEnum } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';
import { AfricinvestEntity, NotificationStatusEnum, NotificationTypeEnum, EntityEnum } from 'models-lib';
import { SelectItemGroup } from 'primeng/api';
import { UploadService } from 'src/app/utils/services/upload.service';

@Component({
  selector: 'app-add-alert',
  templateUrl: './add-alert.component.html',
  styleUrls: ['./add-alert.component.css'],
})
export class AddAlertComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();

  alert: Alert;
  alertParameters: AlertParameters;
  alertState: AlertState;
  isStartDateBeforeEndDate = true;
  isEndDateAfterStartDate = true;
  imageEntry: { [key: string]: any } = {};
  countryEntry: { [key: string]: any } = {};
  autocompleteEntries: { [key: string]: any } = {};
  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedAuditService: SharedAuditService,
    private alertsService: AlertsService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private uploadService: UploadService,
  ) {
    super(sharedAuditService);
    this.alert = new Alert();
    this.alertParameters = new AlertParameters();
    this.alertState = new AlertState();
  }

  ngOnInit() {
    this.initializeAlert();
    this.getParameters();
  }

  initializeAlert() {
    this.alertState.isGlobal = this.data.isGlobal;
    if (!isNil(this.data.alert)) {
      this.alert = { ...this.data.alert };
    } else !isNil(this.data.relatedTo) ? this.alert.relatedTo.push(this.data.relatedTo) : noop();
    isNil(this.alert.id) && !isNil(this.data.parentInvestor)
      ? this.alert.relatedTo.push(this.convertDataToAE(this.data.parentInvestor))
      : noop();
  }

  getParameters() {
    this.alertsService.getAlertParameters().subscribe((res) => {
      this.alertParameters.types = [...res['types']];
      this.alertParameters.funds = [...res['funds']];
      this.selectDefaultAlertType();
    });
  }
  selectDefaultAlertType() {
    if (isNil(this.data.alert)) {
      this.alertParameters.types.forEach((type) => {
        if (type.defaultValue) {
          this.alert.type = type;
        }
      });
    }
  }

  validSave(invalidForm): boolean {
    let isValid: boolean;
    isValid =
      !isNil(this.alert['type']) &&
      this.alert.assignees.length > 0 &&
      this.alert.relatedTo.length > 0 &&
      this.alertState.isValidCombination &&
      !isNil(this.alert.startDate) &&
      this.isStartDateBeforeEndDate &&
      !isNil(this.alert.endDate) &&
      this.isEndDateAfterStartDate;

    if (isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Description may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }
    return isValid;
  }

  saveAlert(invalidForm: boolean) {
    this.alertState.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    if (!isNil(this.alert.id))
      this.alert.reminderDateChanged =
        this.alert.startDate != this.data.alert.startDate ||
        this.alert.endDate != this.data.alert.endDate ||
        this.alert.reminderBefore != this.data.alert.reminderBefore;
    this.alertsService.saveAlert(this.data, this.alert).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.ALERT,
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit('close');
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.ALERT,
        );
      },
    );
  }

  cancel() {
    this.closeEvent.emit('close');
  }

  onClear(field: string) {
    switch (field) {
      case 'Type': {
        this.alert['type'] = null;
        break;
      }
      case 'Fund': {
        this.alert.fund = null;
        break;
      }
      case 'Company': {
        this.alert.company = null;
        break;
      }
    }
  }

  convertDataToAE(data): AfricinvestEntity {
    let ae = new AfricinvestEntity();
    ae.id = data.id;
    ae.name = data.name;
    ae.type = 'INVESTOR';

    return ae;
  }

  extractSecondName = (entity: any) => {
    if (entity.name.includes('-')) {
      const parts = entity.name.split('-');
      entity.name = parts[1].trim();
    }
    return entity;
  };

  onStartDateSelect(selectedDate: Date) {
    this.isStartDateBeforeEndDate = true;
    this.isEndDateAfterStartDate = true;
    // Check if 'endDate' is set and compare it with 'startDate'
    if (this.alert.endDate) {
      if (selectedDate > this.alert.endDate) {
        this.isStartDateBeforeEndDate = false;
      }
    }
  }
  onEndDateSelect(selectedDate: Date) {
    this.isStartDateBeforeEndDate = true;
    this.isEndDateAfterStartDate = true;
    // Check if 'startDate' is set and compare it with 'endDate'
    if (this.alert.startDate) {
      if (selectedDate < this.alert.startDate) {
        this.isEndDateAfterStartDate = false;
      }
    }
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
    if (entry) {
      const { type, extraDetails, id } = entry;
      if (this.autocompleteEntries.hasOwnProperty(id)) {
        return;
      }
      this.autocompleteEntries[id] = entry;
      this.loadImages(id, extraDetails, type);
    }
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
}
