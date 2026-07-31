import { Component, OnInit, EventEmitter, Output, ViewChild } from '@angular/core';
import { GoogleContact, GoogleContactService } from '../google-contact.service';

import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { GoogleConfiguraitonSetupComponent } from '../google-configuraiton-setup/google-configuraiton-setup.component';
import { EventAPIProvider, Investor } from 'models-lib';
import { MEDIUM } from 'utils-lib';
import { NotificationStatusEnum } from 'src/app/utils/models/NotificationStatusEnum';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ApiConfigurationStepsService } from 'src/app/api-configuration-steps/services/api-configuration-steps.service';
import { ExternalCalendanrsService } from 'src/app/external-calendars/services/external-calendanrs.service';
@Component({
  selector: 'app-google-contact-import',
  templateUrl: './google-contact-import.component.html',
  styleUrls: ['./google-contact-import.component.css'],
})
export class GoogleContactImportComponent implements OnInit {
  rowsPerPage = 10;
  currentPage = 0;
  paginatedContacts: any[] = [];
  data: any;
  contacts: GoogleContact[] = [];
  checkContactList: boolean[] = [];
  selectedContacts: any[] = [];
  closeEvent: EventEmitter<any> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() error: EventEmitter<any> = new EventEmitter();
  investor: Investor;
  contact: any;
  submitted = false;
  componentName: any;
  email: string;
  alreadyExists: boolean;
  @ViewChild(GoogleConfiguraitonSetupComponent) childComponent!: GoogleConfiguraitonSetupComponent;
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
  ];
  configurationsOptions: any[] = [];
  googleAPIProvider: EventAPIProvider = EventAPIProvider.GOOGLE;
  imgPath: string;
  googleAuthUrl: string | null = null;
  contactConfiguration: any = null;
  constructor(
    private globalMessageService: GlobalMessageService,
    private googleContactService: GoogleContactService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private apiConfigService: ApiConfigurationStepsService,
    private externalCaldendarsService: ExternalCalendanrsService,
    private confirmationDialogService?: ConfirmationDialogService,
  ) {}

  ngOnChanges() {
    this.paginateContacts();
  }
  ngOnInit(): void {
    this.getRelatedProviderConfigurations();
    this.initializeImgPath();
  }

  fetchContacts(): void {
    this.googleContactService.getGoogleContacts().subscribe(
      (data: GoogleContact[]) => {
        this.contacts = [...data];
        console.log(this.contacts);
      },
      (error) => {
        console.error('Erreur lors de la récupération des contacts :', error);
      },
    );
  }

  selectAll() {
    this.contacts.forEach((contact) => {
      contact.selected = true;
      if (!this.selectedContacts.includes(contact)) {
        this.selectedContacts.push(contact);
      }
    });
  }
  unselectAll() {
    this.contacts.forEach((contact) => {
      contact.selected = false;
    });
    this.selectedContacts = [];
  }
  allContactsSelected() {
    return this.contacts.every((contact) => contact.selected);
  }
  paginateContacts() {
    const startIndex = this.currentPage * this.rowsPerPage;
    this.paginatedContacts = this.contacts.slice(startIndex, startIndex + this.rowsPerPage);
  }
  closeWindow() {
    this.dataChangeEvent.emit(true);
    this.closeEvent.emit();
  }
  saveContact() {
    this.googleContactService.checkContactsDuplicateNames(this.selectedContacts).subscribe((res) => {
      if (res) {
        this.displayAlertPopUp('Selected values contains duplicate contacts First Name, Last Name');
        return;
      }
      this.googleContactService.saveContacts(this.selectedContacts).subscribe(
        (response) => {
          console.log('Contacts sauvegardés avec succès', response);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Import executed successfully',
            'Success',
          );
          this.closeWindow();
        },
        (error) => {
          console.error('Erreur lors de la sauvegarde des contacts', error);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Import failed',
            'Error',
          );
        },
      );
    });
  }
  displayAlertPopUp(message: string) {
    this.confirmationDialogService.displayAlertModal(message);
  }
  configuration() {
    let data: any = {};
    this.windowService
      .openWindow(
        GoogleConfiguraitonSetupComponent,
        data,
        this.windowConfigService.createConfig(MEDIUM, 'Google Configuration'),
      )
      .then((wind) => {
        wind.onDataChange.subscribe(() => {
          setTimeout(() => {
            this.fetchContacts();
          }, 2000);
        });
      });
  }
  selectContact(contact) {
    this.selectedContacts.push(contact);
  }
  unSelectContact(contact) {
    this.selectedContacts.splice(contact);
  }
  getRelatedProviderConfigurations() {
    this.externalCaldendarsService.getConfigurationsListPerProvider(this.googleAPIProvider).subscribe((res) => {
      this.configurationsOptions = res;
      if (this.configurationsOptions.length == 1) {
        this.contactConfiguration = this.configurationsOptions[0];
        if (this.contactConfiguration.provider == 'GOOGLE') {
          this.authorizeGoogleCalendar();
        }
      }
    });
  }
  chooseCalendarConfiguration(event) {
    this.contactConfiguration = event.value;
    this.authorizeGoogleCalendar();
  }

  authorizeGoogleCalendar() {
    this.apiConfigService.authorizeGoogleContact(this.contactConfiguration).subscribe({
      next: (res) => {
        this.googleAuthUrl = res.httpLink;
        const authWindow = this.openGoogleAuthWindow(this.googleAuthUrl);

        const checkWindowClosed = setInterval(() => {
          if (authWindow.closed) {
            clearInterval(checkWindowClosed);
            this.fetchContacts();
          }
        }, 1000);
      },
      error: (err) => {},
    });
  }
  openGoogleAuthWindow(url: string) {
    return window.open(url, '_blank', 'width=600,height=400');
  }
  initializeImgPath() {
    const matchingProvider = this.onlineMeetingTools.find((tool) => tool.value === this.googleAPIProvider);
    this.imgPath = matchingProvider ? matchingProvider.img : null;
  }
  onImageError(event: Event): void {
    const target = event.target as HTMLImageElement;
    target.src = 'assets/img/user1.png';
  }
}
