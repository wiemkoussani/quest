import { Component, OnInit, EventEmitter, Output } from '@angular/core';
import { GoogleContact, GoogleContactService } from '../google-contact.service';
import { OutlookConfigurationSetupComponent } from '../outlook-configuration-setup/outlook-configuration-setup.component';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { OutlookContact, OutlookContactService } from '../outlook-contact.service';
import { MEDIUM } from 'utils-lib';
import { EventAPIProvider, Investor } from 'models-lib';
import { NotificationStatusEnum } from 'src/app/utils/models/NotificationStatusEnum';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ExternalCalendanrsService } from 'src/app/external-calendars/services/external-calendanrs.service';
@Component({
  selector: 'app-outlook-contact-import',
  templateUrl: './outlook-contact-import.component.html',
  styleUrls: ['./outlook-contact-import.component.css'],
})
export class OutlookContactImportComponent implements OnInit {
  rowsPerPage = 10;
  currentPage = 0;
  paginatedContacts: any[] = [];
  data: any;
  contacts: OutlookContact[] = [];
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
  microsoftAPIProvider: EventAPIProvider = EventAPIProvider.MICROSOFT;
  imgPath: string;
  googleAuthUrl: string | null = null;
  contactConfiguration: any = null;
  constructor(
    private globalMessageService: GlobalMessageService,
    private outlookContactService: OutlookContactService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private externalCaldendarsService: ExternalCalendanrsService,
    private confirmationDialogService?: ConfirmationDialogService,
  ) {}
  ngOnInit(): void {
    this.getRelatedProviderConfigurations();
  }
  ngOnChanges() {
    this.paginateContacts();
  }
  fetchContacts(): void {
    this.outlookContactService.getOutlookContacts(this.contactConfiguration).subscribe(
      (data: OutlookContact[]) => {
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
    this.outlookContactService.checkContactsDuplicateNames(this.selectedContacts).subscribe((res) => {
      if (res) {
        this.displayAlertPopUp('Selected values contains duplicate contacts First Name, Last Name');
        return;
      }
      this.outlookContactService.saveContacts(this.selectedContacts, this.contactConfiguration.id).subscribe(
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
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Import failed',
            'Error',
          );
          console.error('Erreur lors de la sauvegarde des contacts', error);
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
        OutlookConfigurationSetupComponent,
        data,
        this.windowConfigService.createConfig(MEDIUM, 'Outlook Contact Configuration'),
      )
      .then((importContactConfigWindow) => {
        importContactConfigWindow.onDataChange.subscribe((dataChnaged) => {
          this.fetchContacts();
        });
      });
  }

  selectContact(contact) {
    this.selectedContacts.push(contact);
  }
  unSelectContact(contact) {
    this.selectedContacts.splice(contact);
  }

  initializeImgPath() {
    const matchingProvider = this.onlineMeetingTools.find((tool) => tool.value === this.microsoftAPIProvider);
    this.imgPath = matchingProvider ? matchingProvider.img : null;
  }

  getRelatedProviderConfigurations() {
    this.externalCaldendarsService.getConfigurationsListPerProvider(this.microsoftAPIProvider).subscribe((res) => {
      this.configurationsOptions = res;
      if (this.configurationsOptions.length == 1) {
        this.contactConfiguration = this.configurationsOptions[0];
        this.fetchContacts();
      }
    });
  }
  chooseCalendarConfiguration(event) {
    this.contactConfiguration = event.value;
    this.fetchContacts();
  }
}
