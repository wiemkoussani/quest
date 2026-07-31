import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { SearchService } from '../../../../../../utils/services/search.service';
import { WindowDisplayConfiguration, AfricinvestEntity } from 'models-lib';
import { ContactService } from '../../../../../../crm-contact/services/contact.service';
import { TranslateService } from '@ngx-translate/core';
import { CustomSearchEntityEnum } from 'utils-lib';

@Component({
  selector: 'app-add-key-contact',
  templateUrl: './add-key-contact.component.html',
  styleUrls: ['./add-key-contact.component.css'],
})
export class AddKeyContactComponent implements OnInit {
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();

  data: any;
  keyContactType: KeyContactType = KeyContactType.MAIN_CONTACT;
  keyContactOptions: any[] = [];
  entityId: any;
  mainContacts: AfricinvestEntity[] = [];
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  submitted: boolean = false;
  tooltipMessage: string = '';
  searchContactEntity: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT];

  constructor(
    public searchService: SearchService,
    private contactService: ContactService,
    private translateService: TranslateService,
  ) {}

  ngOnInit(): void {
    this.keyContactType = this.data.keyContactType;
    this.entityId = this.data.companyId;

    this.translateService.get('CONTACTS').subscribe((res) => {
      this.tooltipMessage = res.KEY_CONTACT_CATEGORY_TOOLTIP;
      if (!this.data.investor) {
        this.keyContactOptions.push({ value: KeyContactType.MAIN_CONTACT, label: res.MAIN_CONTACTS });
      }
      this.keyContactOptions.push({ value: KeyContactType.EMPLOYED_BY, label: res.OPERATIONAL_CONTACTS });
    });
  }

  onSubmit() {
    if (this.keyContactType === KeyContactType.MAIN_CONTACT) {
      this.contactService.saveContactToEntityMainContacts(this.mainContacts, this.entityId).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
    } else if (this.keyContactType === KeyContactType.EMPLOYED_BY) {
      this.contactService.setContactsEmployer(this.mainContacts, this.entityId).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
    }
  }
}
export enum KeyContactType {
  MAIN_CONTACT = 'MAIN_CONTACT',
  EMPLOYED_BY = 'EMPLOYED_BY',
}
