import { Component, Input, OnInit } from '@angular/core';
import { ComplianceAlert } from 'src/app/compliance-alert/models/compliance-alert';
import { ComplianceEntity, ComplianceEntityField } from 'models-lib';
import { RuleService } from 'src/app/custom-rule/services/rule.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { UploadService } from 'src/app/utils/services/upload.service';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-alert-notification-rule',
  templateUrl: './alert-notification-rule.component.html',
  styleUrls: ['./alert-notification-rule.component.css'],
})
export class AlertNotificationRuleComponent implements OnInit {
  constructor(
    public searchService: SearchService,
    private ruleService: RuleService,
    private uploadService: UploadService,
  ) {}

  @Input() alert: ComplianceAlert;
  @Input() scope: ComplianceEntity;
  @Input() data;
  startTime: Date;
  endTime: Date;
  alertRoles: ComplianceEntityField[];
  alertRolesSuggestions: ComplianceEntityField[];
  unfilledAssigneesOrRolesMsg: boolean = false;
  validFrequency: boolean = true;
  validReminderFrequency: boolean = true;

  validNotificationChannels: boolean = true;
  validTargets: boolean = true;

  timeRange = [];
  notificationChannels = [];

  timeUnit: String;
  timeUnitList = [
    { label: 'Minute(s)', value: 'MINUTE' },
    { label: 'Hour(s)', value: 'HOUR' },
    { label: 'Day(s)', value: 'DAY' },
    { label: 'Week(s)', value: 'WEEK' },
    { label: 'Month(s)', value: 'MONTH' },
  ];
  checkPeriod: number;
  submitted = false;

  imageEntry: { [key: string]: any } = {};
  countryEntry: { [key: string]: any } = {};
  autocompleteEntries: { [key: string]: any } = {};
  ngOnInit(): void {
    this.startTime = new Date(this.alert.notificationStartTime);
    this.endTime = new Date(this.alert.notificationEndTime);
    this.ruleService.getAlertRoleFieldWithScopeId(this.scope.id).subscribe(
      (res) => {
        this.alertRoles = res;
        this.alertRolesSuggestions = res;
        console.log(this.alertRoles);
      },
      (error) => console.log(error),
    );
  }
  searchAlertRoles(searchTerm: string) {
    this.alertRolesSuggestions = [
      ...this.alertRoles.filter((field) => field.fieldName.toLowerCase().includes(searchTerm.toLowerCase())),
    ];
  }

  isMinimumFrequency(): boolean {
    let isMinimumFrequency = true;
    if (this.validFrequency && this.alert.checkFrequencyUnit && this.alert.checkFrequencyUnit === 'MINUTE') {
      isMinimumFrequency = this.alert.checkFrequency >= 5;
    }
    if (
      this.validReminderFrequency &&
      this.alert.reminderFrequencyUnit &&
      this.alert.reminderFrequencyUnit === 'MINUTE'
    ) {
      isMinimumFrequency = isMinimumFrequency && this.alert.reminderFrequency >= 5;
    }
    return isMinimumFrequency;
  }

  validateData(): boolean {
    const filledAssignees = this.alert.assignees && this.alert.assignees.length > 0;
    const filledAlertRoles = this.alert.alertRoles && this.alert.alertRoles.length > 0;
    this.validTargets = filledAssignees || filledAlertRoles;
    this.validFrequency = this.alert.checkFrequency && this.alert.checkFrequency > 0;
    this.validReminderFrequency = this.alert.reminderFrequency && this.alert.reminderFrequency > 0;

    this.validNotificationChannels = this.alert.notificationChannels && this.alert.notificationChannels.length > 0;

    this.unfilledAssigneesOrRolesMsg = !filledAssignees && !filledAlertRoles;

    return (
      this.validTargets &&
      this.validFrequency &&
      this.validReminderFrequency &&
      this.isMinimumFrequency() &&
      this.validNotificationChannels
    );
  }

  showUnfilledAssigneesOrRolesMsg(event) {
    const unfilledAssignees: boolean = event.assignees && event.assignees.length > 0;
    const unfilledAlertRoles: boolean = event.alertRoles && event.alertRoles.length > 0;
    this.unfilledAssigneesOrRolesMsg = unfilledAssignees || unfilledAlertRoles;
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
