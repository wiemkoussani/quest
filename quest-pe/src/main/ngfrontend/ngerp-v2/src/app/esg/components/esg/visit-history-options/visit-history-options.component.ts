import { Component, OnInit, Input, Output, EventEmitter, Renderer2, ElementRef } from '@angular/core';
//import { VisitHistory } from 'src/app/portfolio/models/visit-history';
import { Util } from 'window-lib';
import { VisitHistory } from '../../../models/visit-history';
import { AfricinvestEntity } from '../../../models/africinvest-entity';
import { EsgService } from '../../../services/esg.service';
import { isNil } from 'lodash';
import { SearchService } from '../../../../utils/services/search.service';
import { AddSummarizedContactComponent } from 'src/app/utils/components/add-summarized-contact/add-summarized-contact.component';
import { SUMMARIZED_CONTACT_CONFIG } from 'src/app/utils/components/add-summarized-contact/summarized-contact.config';
import { WindowService } from 'window-lib';
import { WindowConfigService } from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent, SearchableEntityEnum } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { INTRO_CONFIG_CONTACT } from 'window-lib';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-visit-history-options',
  templateUrl: './visit-history-options.component.html',
  styleUrls: ['./visit-history-options.component.css'],
})
export class VisitHistoryOptionsComponent extends AuditComponent implements OnInit {
  visitHistory: VisitHistory;
  filteredContacts: Array<AfricinvestEntity>;
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter<VisitHistory>();
  @Output() closeEvent = new EventEmitter();
  date: Date;
  submitted: boolean;
  title: string = '';

  constructor(
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
    public searchService: SearchService,
    private esgService: EsgService,
    private windowService: WindowService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedAuditService: SharedAuditService,
    private windowConfigService: WindowConfigService,
  ) {
    super(sharedAuditService);
    this.visitHistory = new VisitHistory();
  }

  ngOnInit() {
    if (this.data && this.data.visitHistory) {
      this.visitHistory = Util.copy(this.data.visitHistory);
    }
  }

  validSave(): boolean {
    return !isNil(this.visitHistory.date) && !isNil(this.visitHistory.dueDilMon) && !isNil(this.visitHistory.visitQues);
  }
  addVisitHistory() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    this.dataChangeEvent.emit(this.visitHistory);
    this.closeEvent.emit();
  }
  isInvalidModel(model): boolean {
    return isNil(model);
  }

  cancel() {
    this.closeEvent.emit();
  }

  addContact() {
    let windowConf = { ...SUMMARIZED_CONTACT_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_CONTACT.addSummarizedContact;
    let title: string;
    this.translateService.get('COMPONENT_NAME').subscribe((translation) => {
      title = translation.ADD_CONTACT;
    });
    this.windowService
      .openWindowDeprecated(
        AddSummarizedContactComponent,
        null,
        this.windowConfigService.createConfig(windowConf, title),
      )
      .then((window) => {
        window.onDataChange.subscribe((contact) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Contact has been saved successfully',
            'Success',
          );
          let entry: any = {};
          entry = { id: contact.id, name: `${contact.firstName} ${contact.lastName}`, type: 'CONTACT' };
          this.visitHistory.madeBy.push(entry);
        });
      });
  }
}
