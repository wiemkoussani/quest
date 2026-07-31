import { Component, OnInit, ViewChild, Output, EventEmitter } from '@angular/core';
import { AfricinvestEntity, NotificationStatusEnum } from 'models-lib';
import { ChatMessage } from '../../models/chat-msg';
import { AutoComplete } from 'primeng/autocomplete';
import { MessageService } from 'primeng/api';
import { SearchService } from 'src/app/utils/services/search.service';
import { isNil } from 'lodash';
import { ChatService } from '../../services/chat.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-message-dialog',
  templateUrl: './message-dialog.component.html',
  styleUrls: ['./message-dialog.component.css'],
})
export class MessageDialogComponent implements OnInit {
  @ViewChild('autoComplete', { static: true }) autoComplete: AutoComplete;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  relatedToParam: RelatedToParameters;
  message: ChatMessage = new ChatMessage();
  submitted: boolean;

  constructor(
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private chatService: ChatService,
  ) {
    this.relatedToParam = new RelatedToParameters();
  }

  ngOnInit() {}

  transformTagTorelatedToObject(event) {
    if (this.relatedToParam.newTag) {
      if (
        this.relatedToParam.newTag.startsWith('#') &&
        !this.relatedToParam.filteredRelatedTo.find((el) => el.name == this.relatedToParam.newTag) &&
        !this.message.relatedTo.find((el) => el.name == this.relatedToParam.newTag)
      ) {
        let item = new AfricinvestEntity();
        item.name = this.relatedToParam.newTag;
        item.type = '5';
        this.message.relatedTo.push(item);
        this.relatedToParam.newTag = null;
        this.autoComplete.multiInputEl.nativeElement.value = '';
      }
    }
  }
  unselectRelatedTo(event) {
    if (this.relatedToParam.relatedTo && event.id == this.relatedToParam.relatedTo.id) {
      let tbl: any[] = [];
      let relatedTo = this.relatedToParam.relatedTo;
      relatedTo.type = this.relatedToParam.relatedTo.type;
      tbl.push(relatedTo);
      this.message.relatedTo.map((entry) => {
        tbl.push(entry);
      });
      this.message.relatedTo = [];
      this.message.relatedTo = [...tbl];
    }
  }
  search(event) {
    let aux: any[] = [];
    this.searchService.foundInvestorsCompaniesOtherCompaniesContactsTagsFunds(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      this.relatedToParam.filteredRelatedTo = [...aux];
    });
    this.relatedToParam.newTag = event.query;
  }

  validSave(invalidForm: boolean): boolean {
    let isValid =
      !isNil(this.message.receivers) &&
      this.message.receivers.length > 0 &&
      !isNil(this.message.subject) &&
      !isNil(this.message.body);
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

    console.log('message to be saved===>', this.message);
    this.chatService.sendMessage(this.message).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Message had been sent successfully',
        'Success',
      );
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }
  cancel() {}
}

export class RelatedToParameters {
  relatedTo: any;
  filteredRelatedTo: any[] = [];
  newTag: string;
}
