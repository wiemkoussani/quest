import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { SelectItem, PrimeNGConfig, SelectItemGroup } from 'primeng/api';
import { ActivityService } from 'src/app/crm-activity/services/activity.service';
import {
  Activity,
  Parameter,
  WindowDisplayConfiguration,
  AfricinvestEntity,
  EventAPIProvider,
  ExternalEvent,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
} from 'models-lib';
import { SearchService } from '../../../utils/services/search.service';
import { isNil } from 'lodash';
import { AutoComplete } from 'primeng/autocomplete';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ParametersService } from 'src/app/parameters/services/parameters.service';
import { AuditComponent, ImgUtilsService, SearchableEntityEnum, SMALL } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { UsersService } from 'src/app/user-management/services/users.services';
import { DatePipe } from '@angular/common';
import { GoogleCalendarService } from '../../../external-event/services/google-calendar.service';
import { CommonCalendar } from '../../../external-event/models/CommonCalendar';
import { TeamsCalendarService } from '../../../external-event/services/teams-calendar.service';
import { GlobalMessageService } from '../../../utils/services/global-message.service';

import { PermissionService } from 'src/app/utils/services/permission.service';
import { SafeUrl } from '@angular/platform-browser';
import { Observable } from 'rxjs';
import { shareReplay } from 'rxjs/operators';
import { INTRO_CONFIG_CONTACT, INTRO_CONFIG_EXTERNAL_SERVICES, WindowConfigService, WindowService } from 'window-lib';
import { AddParticipantsComponent } from '../add-participants/add-participants.component';
import { ADD_ACTIVITY_CONFIG } from '../../crm-activity.config';
import { ExternalCalendanrsService } from 'src/app/external-calendars/services/external-calendanrs.service';
import { GenerateExternalLinkComponent } from '../generate-external-link/generate-external-link.component';
import { ApiConfigurationStepsService } from 'src/app/api-configuration-steps/services/api-configuration-steps.service';
import { UploadService } from 'src/app/utils/services/upload.service';

@Component({
  selector: 'app-add-activity',
  templateUrl: './add-activity.component.html',
  styleUrls: ['./add-activity.component.css'],
})
export class AddActivityComponent extends AuditComponent implements OnInit {
  @ViewChild('autoComplete', { static: true }) autoComplete: AutoComplete;
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @ViewChild('op', { static: true }) op: OverlayPanel;
  activeIndex = 0;
  onTabChange(event: any): void {
    this.activeIndex = event.index;
  }
  activity: Activity;
  originalActivity: any;

  isFundRaisingActivity: boolean;

  relatedToParam: RelatedToParameters;
  searchEntitiesForRelatedTo: SearchableEntityEnum[] = [
    SearchableEntityEnum.CONTACT,
    SearchableEntityEnum.COMPANY,
    SearchableEntityEnum.FUND,
    SearchableEntityEnum.INVESTOR,
    SearchableEntityEnum.TAG,
  ];
  activityTypes: SelectItem[];
  participantsEmailExists: boolean = false;
  submitted = false;
  isOnline = false;

  windowDisplayConfig: WindowDisplayConfiguration;
  addedTags: number;
  externalEvent: ExternalEvent;
  calendarAPIProvider: EventAPIProvider = EventAPIProvider.GOOGLE;
  onlineMeetingTools: any[] = [
    {
      label: 'Google meet',
      value: EventAPIProvider.GOOGLE,
      img: 'assets/img/third_party_logos/google_logo.png',
    },
    {
      label: 'Teams',
      value: EventAPIProvider.MICROSOFT,
      img: 'assets/img/third_party_logos/teams_logo.png',
    },
    {
      label: 'Zoom Meeting',
      value: EventAPIProvider.ZOOM,
      img: 'assets/img/third_party_logos/zoom_logo.png',
    },
  ];
  calendarOptions: any[] = [];
  displayCalendarOptions: boolean = false;
  calendarOptionsLoaded: boolean = false;
  isOnlineEventCreated: boolean = false;
  isCalendarMandatory: boolean = false;
  pickedCalendar: any;
  buttonColor: string = 'p-button-secondary';
  buttonLabel: string = 'OffLine';
  buttonIcon: string = 'users';
  isGoogleOptions = false;
  cache: Map<number, SafeUrl> = new Map<number, SafeUrl>();
  profilePictureObservables = new Map<number, Observable<SafeUrl>>();

  activityTypeButtonLabel: string = 'Physical';
  buttonActivityTypeIcon: string = 'map';
  isPhysicalActivity: boolean = true;
  showAllParticipants = false;
  showAllInternalParticipants = false;

  introducedTime: Date;
  introducedTimeCalendarVisible: boolean = false;
  concludedTimeCalendarVisible: boolean = false;
  isOnlineEventAndPickedCalendarExists: boolean = true;
  googleAuthUrl;
  isCopied = false;
  imageEntry: { [key: string]: any } = {};
  countryEntry: { [key: string]: any } = {};
  autocompleteEntries: { [key: string]: any } = {};

  constructor(
    private globalMessageService: GlobalMessageService,
    private usersService: UsersService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    private activityService: ActivityService,
    public searchService: SearchService,
    private googleCalendarService: GoogleCalendarService,
    private teamsCalendarService: TeamsCalendarService,
    private userService: UsersService,
    private datePipe: DatePipe,
    private primengConfig: PrimeNGConfig,
    private permissionService: PermissionService,
    private parameterService: ParametersService,
    private imgUtilsService: ImgUtilsService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private externalCaldendarsService: ExternalCalendanrsService,
    private apiConfigService: ApiConfigurationStepsService,
    private uploadService: UploadService,
  ) {
    super(sharedAuditService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
    this.relatedToParam = new RelatedToParameters();
  }

  ngOnInit() {
    console.log(this.data);
    this.getParameters();
    this.initializeActivity();
    this.addedTags = this.activity.relatedTo.length;
    this.checkParticipantsEmails();
    this.getExternalCalendarsChoices();

    this.primengConfig.ripple = true;
  }
  logger(data) {
    console.log(data);
  }

  setExternalParticipant() {
    this.activity.externalParticipants.forEach((part) => (part.name = `${part.firstName} ${part.lastName}`));
  }

  initializeActivity() {
    if (isNil(this.data)) {
      this.activity = new Activity();
      this.initializeIntroducerAndInternalParticipants();
      this.setActivityIntroducedTime();
    } else {
      this.setRelatedToParameters();
      this.activity = isNil(this.data.activity) ? new Activity() : { ...this.data.activity };
      this.checkAndInitializeIntroducerAndInternalParticipants();
      this.checkActivityAndSetFields();
      this.originalActivity = this.activity;
      this.initializeFundRaisingAcitivty();
      this.setActivityIntroducedTime();
      this.initIsPhysicalOrVirtualActivity();
    }
  }

  checkActivityAndSetFields() {
    isNil(this.data.activity) ? this.setFields() : null;
  }

  checkAndInitializeIntroducerAndInternalParticipants() {
    if (isNil(this.data.activity)) {
      this.initializeIntroducerAndInternalParticipants();
    }
  }

  initializeIntroducerAndInternalParticipants() {
    this.usersService.getCurrentUserProfile().subscribe((res) => {
      this.activity.introducer = res;
      this.activity.internalParticipants = [res];
    });
  }

  initializeFundRaisingAcitivty() {
    this.isFundRaisingActivity = isNil(this.data.isFundRaisingActivity) ? false : this.data.isFundRaisingActivity;
    this.isFundRaisingActivity ? (this.activity.fundRaising = true) : null;
  }

  setActivityIntroducedTime() {
    this.activity.introducedTime = this.activity.introducedTime ? new Date(this.activity.introducedTime) : new Date();
  }

  toggleCalendar(timePickerCaledndar: string) {
    if (timePickerCaledndar == 'INTODUCED') this.introducedTimeCalendarVisible = !this.introducedTimeCalendarVisible;
    if (timePickerCaledndar == 'CONCLUDED') this.concludedTimeCalendarVisible = !this.concludedTimeCalendarVisible;
  }

  onCheckboxChange(isChecked: boolean) {
    if (isChecked) {
      this.activity.concludedDate = this.setDateOrDefault(this.activity.concludedDate, this.activity.introducedDate);

      this.activity.concludedTime = this.setDateOrDefault(this.activity.concludedTime, this.activity.introducedTime);
    } else {
      this.activity.concludedDate = null;
      this.activity.concludedTime = null;
    }
  }
  setDateOrDefault(currentDate: Date | null, fallbackDate: Date | null): Date {
    if (currentDate) {
      return new Date(currentDate);
    } else if (fallbackDate) {
      return this.addOneDay(fallbackDate);
    }
    return new Date();
  }

  addOneDay(date) {
    const newDate = new Date(date);
    newDate.setDate(newDate.getDate() + 1);
    return newDate;
  }

  getParameters() {
    this.activityService.getActivityType().subscribe((res) => {
      this.activityTypes = res;
      if (!isNil(this.data) && !isNil(this.data.defaultType)) {
        res.forEach((activityType) => {
          if (activityType.value == this.data.defaultType) this.activity.type = activityType;
        });
      } else if (isNil(this.data) || isNil(this.data.activity)) {
        res.forEach((activityType) => {
          if (activityType.defaultValue === true) this.activity.type = activityType;
        });
      }
    });
  }

  setRelatedToParameters() {
    if (!isNil(this.data.fundName)) {
      this.relatedToParam.relatedTo = this.data.fundName;
      this.relatedToParam.relatedTo.type = 'FUND';
    }
    if (!isNil(this.data.investorVehicle) && this.data.isInvestorVehicle) {
      this.relatedToParam.relatedTo = this.data.investorVehicle;
      this.relatedToParam.relatedTo.type = 'VEHICLE';
    } else if (!isNil(this.data.investor)) {
      this.relatedToParam.relatedTo = this.data.investor;
      this.relatedToParam.relatedTo.type = 'INVESTOR';
    }

    if (!isNil(this.data.contact) && this.data.contact.id != null) {
      this.relatedToParam.relatedTo = this.data.contact;
      this.relatedToParam.relatedTo.type = 'CONTACT';
    }
    if (!isNil(this.data.company)) {
      isNil(this.data.company.name) ? (this.data.company.name = this.data.company.shortName) : null;
      this.relatedToParam.relatedTo = this.data.company;
      this.relatedToParam.relatedTo.type = 'COMPANY';
    }
  }

  setFields() {
    if (!isNil(this.data.contact) && this.data.contact.id != null) {
      this.initializeExternalParticipant();
    } else {
      console.log(this.relatedToParam);
      !isNil(this.data.investor) && isNil(this.data.isInvestorVehicle)
        ? (this.data.investor['name'] = this.data.investor.investorEntity.name)
        : null;
      !isNil(this.data.company) && isNil(this.data.company.name)
        ? (this.data.company.name = this.data.company.shortName)
        : null;
      this.initializeRelatedTo();
    }
    this.getLimitedSelectedExternalParticipantItems();
    this.getRemainingExternalParticipantItemsCount();
  }
  initializeRelatedTo() {
    if (!isNil(this.relatedToParam.relatedTo)) {
      let relatedTo = this.relatedToParam.relatedTo;
      this.data.fundName ? this.activity.relatedTo.push(this.data.fundName) : null;
      this.data.investorVehicle ? this.activity.relatedTo.push(this.data.investorVehicle) : null;
      this.data.contact ? this.activity.relatedTo.push(this.data.contact) : null;
      this.data.investor && this.relatedToParam.relatedTo.type == 'INVESTOR'
        ? this.activity.relatedTo.push(this.data.investor)
        : null;
      this.data.company ? this.activity.relatedTo.push(this.data.company) : null;
      this.data.mission ? this.activity.relatedTo.push(this.data.mission) : null;
      // this.activity.relatedTo.push(relatedTo);
      if (!isNil(this.data.investorVehicle) && this.data.isInvestorVehicle)
        this.activity.relatedTo.push(relatedTo.parentInvestor);
      console.log(this.activity);
    }
  }

  initializeExternalParticipant() {
    let externalParticipant: any;
    externalParticipant = this.relatedToParam.relatedTo;
    this.activity.externalParticipants.push(externalParticipant);
  }

  unselectRelatedTo(event) {
    if (this.relatedToParam.relatedTo && event.id == this.relatedToParam.relatedTo.id) {
      let tbl: any[] = [];
      let relatedTo = this.relatedToParam.relatedTo;
      relatedTo.type = this.relatedToParam.relatedTo.type;
      tbl.push(relatedTo);
      this.activity.relatedTo.map((entry) => {
        tbl.push(entry);
      });
      this.activity.relatedTo = [];
      this.activity.relatedTo = [...tbl];
    }
  }

  checkParticipantsEmails() {
    for (let participant of this.activity.externalParticipants) {
      if (participant.mainMail) {
        this.participantsEmailExists = true;
        return;
      }
    }
    for (let participant of this.activity.internalParticipants) {
      if (participant.email) {
        this.participantsEmailExists = true;
        return;
      }
    }
    this.participantsEmailExists = false;
    this.activity.sendInvitation = false;
  }

  onClear(field: string) {
    switch (field) {
      case 'ActivityType': {
        this.activity.type = null;
        break;
      }
      case 'CreatedBy': {
        this.activity.introducer = null;
        break;
      }
      case 'CalendarId': {
        this.pickedCalendar = null;
        break;
      }
    }
  }

  search(event) {
    let aux: any[] = [];
    this.searchService.foundInvestorsVehiclesCompaniesOtherCompaniesContactsTagsFunds(event.query).subscribe((res) => {
      res.map((entry) => {
        if (this.data?.isInvestorRelated || this.data?.isInvestorVehicle) entry = this.extractSecondName(entry);
        aux.push(entry);
      });
      this.relatedToParam.filteredRelatedTo = this.searchService.groupResults([...aux]);
    });
    this.relatedToParam.newTag = event.query;
  }

  extractSecondName = (entity: any) => {
    if (entity.name.includes('-')) {
      const parts = entity.name.split('-');
      entity.name = parts[1].trim();
    }
    return entity;
  };
  transformTagTorelatedToObject(event) {
    if (this.relatedToParam.newTag) {
      if (
        this.relatedToParam.newTag.startsWith('#') &&
        !this.relatedToParam.filteredRelatedTo.find((el) => el.name == this.relatedToParam.newTag) &&
        !this.activity.relatedTo.find((el) => el.name == this.relatedToParam.newTag)
      ) {
        let item = new AfricinvestEntity();
        item.name = this.relatedToParam.newTag;
        item.type = 'TAG';
        this.activity.relatedTo.push(item);
        if (this.activity.relatedTo.length - this.addedTags > 1) this.activity.relatedTo.pop();
        this.addedTags = this.activity.relatedTo.length;

        this.relatedToParam.newTag = null;
        this.autoComplete.multiInputEl.nativeElement.value = '';
      }
    }
    // this.extractVehicleName(event);
  }

  convertToName(entity) {
    entity.name = `${entity.firstName} ${entity.lastName}`;
    return entity;
  }

  validSave(invalidForm: boolean): boolean {
    // if (this.isOnline && this.isCalendarMandatory && this.pickedCalendar == null) return false;

    let isValid = !isNil(this.activity.introducedDate) && !isNil(this.activity.type);

    if (isValid && invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      isValid = false;
    }

    return isValid;
  }

  save(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    this.setActivityType();
    this.activity.externalEvent = this.activity.relatedToExternalCalendar ? this.setActivityExternalEvent() : null;
    this.setRelatedMission();
    this.activityService.saveActivity(this.activity).subscribe(
      (res) => {
        if (this.isFundRaisingActivity) {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Fundraising activity has been saved successfully',
          );
        } else {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.ACTIVITY,
          );
        }
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.ACTIVITY,
        );
      },
    );
  }

  setActivityType() {
    this.activity.physicalActivity = this.isPhysicalActivity;
  }

  setActivityExternalEvent() {
    const eventDate = this.datePipe.transform(
      this.activity.introducedDate.toDateString(),
      'yyyy-MM-ddTHH:mm:ss',
      'Africa/Tunis',
    );
    const activityEvent: ExternalEvent = this.activity.externalEvent;
    let event: ExternalEvent = {
      eventAPIProvider: this.pickedCalendar.provider,
      id: activityEvent ? activityEvent.id : null,
      calendarId: null,
      thirdPartyId: activityEvent ? activityEvent.thirdPartyId : null,
      subject: this.activity.subject,
      location: null,
      eventAttendees:
        this.data && this.data.activity
          ? this.activity.internalParticipants.map((u) => u.email)
          : this.activity.internalParticipants.map((u) => u.extraDetails.email),
      onlineMeetingURL: null,
      startDateTime: eventDate,
      endDateTime: eventDate,
      externalCalendarId: this.pickedCalendar ? this.pickedCalendar.id : null,
    };

    return event;
  }

  setRelatedMission() {
    if (!isNil(this.data) && !isNil(this.data.mission)) this.activity.missionId = this.data.mission.id;
  }

  onTimeChange(event, timePickerCaledndar: string) {
    if (timePickerCaledndar == 'INTODUCED') this.activity.introducedTime = new Date(event);
    if (timePickerCaledndar == 'CONCLUDED') this.activity.concludedTime = new Date(event);
  }

  cancel() {
    this.closeEvent.emit();
  }

  initIsPhysicalOrVirtualActivity() {
    if (this.data.activity) {
      this.isPhysicalActivity = this.data.activity.physicalActivity;
      this.initActivityTypeLabelAndIcon();
    }
  }
  initExternalCalendar() {
    if (this.data.activity && this.data.activity.relatedToExternalCalendar) {
      const selectedCalendar = this.calendarOptions.find(
        (cal) => cal?.value.id === this.data.activity?.externalEvent?.externalCalendarId,
      );
      if (selectedCalendar) {
        this.chooseCalendar({ ...selectedCalendar });
      }
    }
  }
  initOnlineEvent() {
    if (this.data.activity && this.data.activity.externalEvent) {
      this.activity.typeRelatedLink = this.data.activity.typeRelatedLink;
      this.initActivityTypeLabelAndIcon();
    }
  }

  toggleActivityTypeBtn() {
    this.isPhysicalActivity = !this.isPhysicalActivity;
    this.initActivityTypeLabelAndIcon();
  }
  initActivityTypeLabelAndIcon() {
    if (this.isPhysicalActivity) {
      this.activityTypeButtonLabel = 'Physical';
      this.buttonActivityTypeIcon = 'map';
    } else {
      this.activityTypeButtonLabel = 'Virtual';
      this.buttonActivityTypeIcon = 'desktop';
    }
  }

  getExternalCalendarsChoices() {
    this.externalCaldendarsService.getExternalCalendarsChoices().subscribe((res) => {
      this.convertExternalCalendarsListOptionToDropdownItemsList(res);
      this.initOnlineEvent();
      this.initExternalCalendar();
    });
  }
  convertExternalCalendarsListOptionToDropdownItemsList(res) {
    this.calendarOptions = res.map((config) => {
      const tool = this.onlineMeetingTools.find((tool) => tool.value === config.provider);
      return {
        label: config.name,
        value: config,
        img: tool ? tool.img : null,
      };
    });
  }

  hasPermission(operation) {
    return this.permissionService.hasPermission(operation);
  }

  getContactProfilePicture(imageId: number): Observable<SafeUrl> {
    if (this.profilePictureObservables.has(imageId)) {
      return this.profilePictureObservables.get(imageId);
    }
    const observable = this.imgUtilsService.loadImageAndCache(imageId, this.cache).pipe(shareReplay(1));
    this.profilePictureObservables.set(imageId, observable);
    return observable;
  }

  addExternalParticipants() {
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.activityParticipants;
    this.windowService
      .openWindowDeprecated(
        AddParticipantsComponent,
        { activity: this.activity, data: this.data, isExternalParticipant: true },
        this.windowConfigService.createConfig(windowConf, 'Participants'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res: any) => {
          this.activity.externalParticipants = res?.activity?.externalParticipants || [];
          this.participantsEmailExists = res?.participantsEmailExists;
          this.activity.sendInvitation = res?.activity?.sendInvitation;
          this.getLimitedSelectedExternalParticipantItems();
          this.getRemainingExternalParticipantItemsCount();
        });
      });
  }

  addInternalParticipants() {
    let windowConf = { ...ADD_ACTIVITY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.activityParticipants;
    this.windowService
      .openWindowDeprecated(
        AddParticipantsComponent,
        { activity: this.activity, data: this.data, isExternalParticipant: false },
        this.windowConfigService.createConfig(windowConf, 'Participants'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res: any) => {
          this.activity.internalParticipants = res?.activity?.internalParticipants || [];
          this.participantsEmailExists = res?.participantsEmailExists;
          this.activity.sendInvitation = res?.activity?.sendInvitation;
          this.getLimitedSelectedInternalParticipantItems();
          this.getRemainingInternalParticipantItemsCount();
        });
      });
  }

  getLimitedSelectedExternalParticipantItems() {
    return this.activity.externalParticipants.slice(0, 5);
  }

  getRemainingExternalParticipantItemsCount() {
    return this.activity.externalParticipants.length > 5 ? this.activity.externalParticipants.length - 5 : 0;
  }

  getLimitedSelectedInternalParticipantItems() {
    return this.activity.internalParticipants.slice(0, 5);
  }

  getRemainingInternalParticipantItemsCount() {
    return this.activity.internalParticipants.length > 5 ? this.activity.internalParticipants.length - 5 : 0;
  }

  removeExternalParticipant(participant: any) {
    this.activity.externalParticipants = this.activity.externalParticipants.filter((p) => p !== participant);
  }
  removeInternalParticipant(participant: any) {
    this.activity.internalParticipants = this.activity.internalParticipants.filter((p) => p !== participant);
  }

  checkCalendarOptionExists(provider) {
    return this.calendarOptions.some((cal) => cal.provider === provider);
  }

  generateLink() {
    const windowConf = {
      width: ADD_ACTIVITY_CONFIG.width,
      title: 'Generate Link',
      tutoInfo: INTRO_CONFIG_EXTERNAL_SERVICES.generateExternalLink,
    };

    this.windowService
      .openWindowDeprecated(
        GenerateExternalLinkComponent,
        { activity: this.activity, data: this.data },
        this.windowConfigService.createConfig(windowConf, 'Generate Link'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res: any) => {
          this.activity.typeRelatedLink = res.generatedLink;
          this.pickedCalendar = res.pickedCalendar;
          this.calendarAPIProvider = res.calendarAPIProvider;
        });
      });
  }

  chooseCalendar(event) {
    this.pickedCalendar = event.value;
    if (this.pickedCalendar.provider == 'GOOGLE') {
      this.authorizeGoogleCalendar();
    }
  }
  openGoogleAuthWindow(url: string) {
    return window.open(url, '_blank', 'width=600,height=400');
  }
  authorizeGoogleCalendar() {
    this.apiConfigService.authorizeGoogle(this.pickedCalendar).subscribe({
      next: (res) => {
        this.googleAuthUrl = res.httpLink;
        const authWindow = this.openGoogleAuthWindow(this.googleAuthUrl);
        const checkWindowClosed = setInterval(() => {
          if (authWindow.closed) {
            clearInterval(checkWindowClosed);
          }
        }, 1000);
      },
      error: (err) => {},
    });
  }
  copyToClipboard() {
    navigator.clipboard.writeText(this.activity.typeRelatedLink).then(() => {
      this.isCopied = true;
      setTimeout(() => (this.isCopied = false), 2000); // Hide after 2 seconds
    });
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
  getDescriptionInvestor(id: any) {
    let description = '';
    const subType = this.autocompleteEntries[id].subType;

    if (subType == 'VEHICLE') {
      description += subType;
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
  uploadFinishedEvent($event) {
    this.activity.documents.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.activity.relatedTo)) {
        if (Array.isArray(this.activity.relatedTo)) {
          file.relatedTo = [...this.activity.relatedTo];
        } else {
          file.relatedTo.push(this.activity.relatedTo);
        }
      }
      if (this.data && this.data.relatedToEntity) {
        const itemsToAdd = Array.isArray(this.data.relatedToEntity)
          ? this.data.relatedToEntity
          : [this.data.relatedToEntity];

        itemsToAdd.forEach((item) => {
          const exists = file.relatedTo.some(
            (existingItem) => existingItem.id === item.id || JSON.stringify(existingItem) === JSON.stringify(item),
          );

          if (!exists) {
            file.relatedTo.push(item);
          }
        });
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}

export class RelatedToParameters {
  relatedTo: any;
  filteredRelatedTo: any[] = [];
  newTag: string;
}
