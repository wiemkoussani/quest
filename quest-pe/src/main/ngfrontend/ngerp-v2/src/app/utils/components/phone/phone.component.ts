import {
  Component,
  OnInit,
  EventEmitter,
  Input,
  Output,
  OnChanges,
  SimpleChanges,
  SimpleChange,
  NgModule,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { isNil, isUndefined } from 'lodash';
import { ContactInfo, NotificationStatusEnum } from 'models-lib';
import { noop } from 'rxjs';
import { ConfirmationDialogService } from 'window-lib';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { ButtonModule } from 'primeng/button';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../services/shared-audit.service';
import { GlobalMessageService } from '../../services/global-message.service';

@Component({
  selector: 'app-phone',
  templateUrl: './phone.component.html',
  styleUrls: ['./phone.component.css'],
})
export class PhoneComponent extends AuditComponent implements OnInit, OnChanges {
  @Input() data;
  @Input() phones: ContactInfo[];
  @Input() mainPhone: ContactInfo;
  @Input() infoDetails: any;
  @Output() phoneList = new EventEmitter<any>();

  myphones: ContactInfo[] = [];
  newPhone: string = '+216';
  phone_number: string;
  invalidNumber: boolean = false;
  editMode: boolean = false;
  editIndex: number = null;

  mainPhoneIndex: number = null;
  isFirstChange: boolean = true;
  hasPrivate: boolean;
  hasMain: boolean;
  firstMainCheck: boolean = false;
  contactId: number;
  originalPhones: ContactInfo[] = [];
  deletedPhones: number[] = [];

  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private confirmationDialogService: ConfirmationDialogService,
    private contactService: ContactService,
    private globalMessageService: GlobalMessageService,
  ) {
    super(sharedService);
  }

  ngOnChanges(changes: SimpleChanges) {
    if (this.isFirstChange) {
      if (!changes.phones.firstChange) {
        this.isFirstChange = false;
      }
      const phones: SimpleChange = changes.phones;
      this.phones = phones.currentValue;
      const infoDetails: SimpleChange = changes.infoDetails;
      console.log(infoDetails);
      if (!isUndefined(infoDetails?.currentValue)) {
        this.hasMain = infoDetails.currentValue.hasMain;
        this.hasPrivate = infoDetails.currentValue.hasPrivate;
        this.contactId = infoDetails.currentValue.contactId;
      }
      if (!isUndefined(this.phones) && this.phones.length > 0) this.myphones = [...this.phones];
      if (!isUndefined(this.myphones.find((phone) => phone.main == true))) {
        this.mainPhone = this.myphones.find((phone) => phone.main == true);
      }
      this.originalPhones = [...this.myphones];
    }
  }

  ngOnInit() {
    if (this.data?.readOnly) {
      this.myphones = this.data.newCompany.telephones;
    } else {
      if (this.phones.length > 0) this.myphones = [...this.phones];
    }
    if (!isUndefined(this.myphones.find((phone) => phone.main == true))) {
      this.mainPhone = this.myphones.find((phone) => phone.main == true);
    }
  }

  add(phone: string) {
    this.isFirstChange = false;
    if (!this.editMode) {
      if (!isNil(this.contactId)) {
        this.contactService.checkContactInfo(this.contactId, phone, 'PHONE').subscribe((res) => {
          console.log(res);
          if (res.alreadyExists == false) {
            let info: ContactInfo = new ContactInfo();
            info.value = phone;
            isNil(this.myphones.find((info) => info.value == phone)) ? this.myphones.push(info) : noop();
            info.main == true ? (this.mainPhoneIndex = 0) : noop();
            this.newPhone = '+216';
            this.sendOutputData();
          } else {
            console.log('exists');
            this.newPhone = '+216';
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Phone already exists',
              'Error',
            );
            this.sendOutputData();
          }
        });
      } else {
        let info: ContactInfo = new ContactInfo();
        info.value = phone;
        isNil(this.myphones.find((info) => info.value == phone)) ? this.myphones.push(info) : noop();
        info.main == true ? (this.mainPhoneIndex = 0) : noop();
        this.newPhone = '+216';
        this.sendOutputData();
      }
    } else {
      this.myphones[this.editIndex].value = phone;
      this.newPhone = '+216';
      this.editMode = false;
      this.sendOutputData();
    }
  }

  delete(index: number) {
    if (this.originalPhones.find((phone) => phone.id == this.myphones[index].id)) {
      this.deletedPhones.push(this.myphones[index].id);
    }
    if (this.myphones[index].main && this.myphones.length > 1) {
      if (index != 0) {
        this.myphones[0].main = true;
        this.mainPhoneIndex = 0;
      } else {
        this.myphones[1].main = true;
        this.mainPhoneIndex = 1;
      }
      this.mainPhone = null;
    }

    this.myphones.splice(index, 1);
    this.sendOutputData();
  }
  edit(oldPhone: string, index: number) {
    this.newPhone = oldPhone;
    this.editMode = true;
    this.editIndex = index;
  }

  changeMainPhone(index: number) {
    if (index != this.mainPhoneIndex) {
      if (this.myphones.some((phone) => phone.main == true)) {
        this.myphones[index].main = true;
        this.myphones.filter((value, ind) => ind != index).map((phone) => (phone.main = false));
        this.mainPhoneIndex = index;
        this.mainPhone = this.myphones[index];
        this.sendOutputData();
      } else {
        if (!this.firstMainCheck && this.hasMain) {
          this.confirmationDialogService
            .displayConfirmModal('A private main phone already exists, do you want to override it ?')
            .subscribe(() => {
              this.firstMainCheck = true;
              this.myphones[index].main = true;
              this.myphones.filter((value, ind) => ind != index).map((phone) => (phone.main = false));
              this.mainPhoneIndex = index;
              this.mainPhone = this.myphones[index];
              this.sendOutputData();
            });
        } else {
          this.myphones[index].main = true;
          this.myphones.filter((value, ind) => ind != index).map((phone) => (phone.main = false));
          this.mainPhoneIndex = index;
          this.mainPhone = this.myphones[index];
          this.sendOutputData();
        }
      }
    }
  }

  sendOutputData() {
    console.log(this.myphones);
    let dataToSend: any = { mainMail: '', phones: [] };
    this.myphones.map((p) => {
      if (p.main) {
        dataToSend.mainPhone = p.value;
      }
    });
    dataToSend.phones = [...this.myphones];
    dataToSend.deletedPhones = [...this.deletedPhones];
    this.phoneList.emit(dataToSend);
  }

}
@NgModule({
  declarations: [PhoneComponent],
  imports: [FormsModule, CommonModule, ButtonModule],
  exports: [PhoneComponent],
})
export class PhoneModule {}
