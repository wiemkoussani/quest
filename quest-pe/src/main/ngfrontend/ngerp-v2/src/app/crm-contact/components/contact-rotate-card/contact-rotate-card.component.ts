import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { ContactGrid } from '../../models/ContactGrid';
import { isNil } from 'lodash';
import { GlobalDeleteService } from '../../../utils/services/global-delete.service';
import { catchError, map, takeUntil } from 'rxjs/operators';
import { Observable, Subject } from 'rxjs';
import { UploadService } from '../../../utils/services/upload.service';
import { DomSanitizer } from '@angular/platform-browser';
import { ContactService } from '../../services/contact.service';
import { ImgUtilsService } from 'utils-lib';
import { AccessRightsService } from 'src/app/access-rights/services/access-rights.service';
import { ConfirmationDialogService } from 'window-lib';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-contact-rotate-card',
  templateUrl: './contact-rotate-card.component.html',
  styleUrls: ['./contact-rotate-card.component.css'],
})
export class ContactRotateCardComponent implements OnInit {
  @Input() contact: ContactGrid;
  @Input() companyId: number;
  @Input() deleteWS: any;
  @Input() permissions: { removeContact: boolean; addContact: boolean; viewHistory: boolean } = {
    removeContact: false,
    addContact: false,
    viewHistory: false,
  };

  @Output() onRemove = new EventEmitter<number>();
  @Output() onEdit = new EventEmitter<ContactGrid>();
  @Output() onViewHistory = new EventEmitter<ContactGrid>();
  translateItems: any;
  constructor(
    public globalDeleteService: GlobalDeleteService,
    private contactService: ContactService,
    private imgUtilsService: ImgUtilsService,
    private accessRightService: AccessRightsService,
    private confirmationDialogService: ConfirmationDialogService,
    private translateService: TranslateService,
  ) {
    this.translateService
      .get(['ESG', 'FUND', 'LINKS', 'TABLE', 'CONTACTS', 'FUND_ITEMS', 'DEAL', 'DETAIL'])
      .subscribe((res) => {
        this.translateItems = res;
      });
  }
  destroyed$: Subject<{}> = new Subject();

  ngOnInit(): void {
    this.setContactProfilePicture(this.contact);
    this.globalDeleteService
      .getUpdateNotification()
      .pipe(takeUntil(this.destroyed$))
      .subscribe((entityId) => {
        this.onRemove.emit(entityId);
      });
  }

  flip(event, contact: ContactGrid) {
    const element = event.currentTarget;
    if (element.className === 'card' && !isNil(contact.card)) {
      if (element.style.transform == 'rotateY(180deg)') {
        element.style.transform = 'rotateY(0deg)';
      } else {
        element.style.transform = 'rotateY(180deg)';
      }
    }
  }

  setContactProfilePicture(contact: ContactGrid) {
    if (contact?.profilePicture?.id != null) {
      contact.profilePicture = this.imgUtilsService.getSideImageFromService(contact?.profilePicture?.id);
    }
  }

  editHandler(contact: ContactGrid) {
    this.onEdit.emit(contact);
  }

  viewHistory(contact: ContactGrid) {
    this.onViewHistory.emit(contact);
  }

  isContactDeletable(contact): boolean {
    return contact?.permissionLevel === 4;
  }

  async deleteContact(globalDeleteDirective, contactService, deleteWS, contact) {
    await this.setContactAccessRightsPermissions(contact);
    if (this.isContactDeletable(contact)) {
      this.removeContact(globalDeleteDirective, contactService, deleteWS);
    } else {
      this.confirmationDialogService.displayAlertModal(this.translateItems.DETAIL.NO_PERMISSION_DELETE_OPERATION);
    }
  }

  async setContactAccessRightsPermissions(contact) {
    if (!contact.permissionLevel || contact.permissionLevel == 0) {
      await this.getPrivilegeSets(contact.id)
        .toPromise()
        .then((res) => {
          contact.permissionLevel = res.level;
          contact.viewSet = res.viewSet;
          contact.editSet = res.editSet;
        });
    }
  }
  getPrivilegeSets(id: number): Observable<any> {
    return this.accessRightService.getPrivilegeSetByModuleNameAndId('contact', id);
  }

  removeContact(globalDeleteDirective, contactService, deleteWS) {
    globalDeleteDirective.remove(contactService.checkJointsOnDelete, deleteWS);
  }
}
