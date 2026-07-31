import {
  Component,
  OnInit,
  ComponentFactoryResolver,
  ViewContainerRef,
  ViewChild,
  Output,
  EventEmitter,
  Input,
  ɵConsole,
  ElementRef,
  Renderer2,
} from '@angular/core';
import { FundRaisingEvent } from 'src/app/events/models/fund-raising-event';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

import { isNil } from 'lodash';
import { EventsService } from 'src/app/events/services/events.service';
import { SearchService } from '../../../utils/services/search.service';
import { InvestorContactDislayWindowComponent } from 'src/app/fund/components/fund-profile/investor-contact-dislay-window/investor-contact-dislay-window.component';
import { ADD_FUND_MEETING_CONFIG } from 'src/app/fund-meeting/fund-Meeting.config';
import { WindowService, WindowConfigService } from 'window-lib';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { AuditComponent, SearchableEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { TranslateService } from '@ngx-translate/core';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-events-dialog',
  templateUrl: './events-dialog.component.html',
  styleUrls: ['./events-dialog.component.css'],
  providers: [ContactService],
})
export class EventsDialogComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  eventTypes: any[];
  fundRaisingEvent: FundRaisingEvent = new FundRaisingEvent();
  submitted: boolean = false;

  contactsByinvestorId: Map<string, any[]> = new Map<string, any[]>();
  details: any;
  componentName: any;

  constructor(
    private eventsService: EventsService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    public contactService: ContactService,
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.translateService.get('DETAIL').subscribe((res) => {
      this.details = res;
    });
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    if (this.data.isEditMode || this.data.readOnly) {
      this.fundRaisingEvent = this.data.fundRaisingEvent;
    }
    this.eventsService.getParameters().subscribe((res) => {
      this.eventTypes = res['eventTypes'];
      this.selectDefaultValues();
    });
    console.log(this.fundRaisingEvent.eventLocations);
    this.contactService.getAllContactsEmployedByInvestors().subscribe((res) => {
      console.log(res);
      this.contactsByinvestorId = new Map(Object.entries(res));
      console.log(this.contactsByinvestorId);
    });
    if (this.data.fund) {
      this.fundRaisingEvent.funds.push(this.data.fund);
    }
  }

  onClear(field: string) {
    switch (field) {
      case 'EventType': {
        this.fundRaisingEvent.eventType = null;
        break;
      }
    }
  }

  selectDefaultValues() {
    if (isNil(this.data.fundRaisingEvent)) {
      this.eventTypes.forEach((type: any) => {
        if (type.defaultValue) {
          this.fundRaisingEvent.eventType = type;
        }
      });
    }
  }

  validSave(): boolean {
    let validEventName: boolean = !isNil(this.fundRaisingEvent.eventName)
      ? this.fundRaisingEvent.eventName.length != 0
      : false;
    return (
      !isNil(this.fundRaisingEvent.eventType) &&
      validEventName &&
      !isNil(this.fundRaisingEvent.startDate) &&
      !isNil(this.fundRaisingEvent.endDate)
    );
  }

  save(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        this.details.SOME_FIELDS_CONTAIN_CODE_INJECTION,
        'Code Injection',
      );
      return;
    }
    this.eventsService.saveFundRaisingEvent(this.fundRaisingEvent).subscribe((res) => {
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  displayInvestorsContactsTable() {
    let data: any = {};
    this.fundRaisingEvent.targetInvestors.length == 0
      ? (data.contactInvestors = [])
      : (data.contactInvestors = this.fundRaisingEvent.targetInvestors);
    data.isFREvent = true;
    this.windowService
      .openWindowDeprecated(
        InvestorContactDislayWindowComponent,
        data,
        this.windowConfigService.createConfig(ADD_FUND_MEETING_CONFIG, this.componentName.INVESTORS_CONTACTS_LIST),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.fundRaisingEvent.targetInvestors = [...res];
        });
      });
  }
  deleteTargetInv(event) {
    if (event.type == 'INVESTOR') {
      let cpt = 0;
      let indexList = [];
      let contacts = this.contactsByinvestorId.get(event.id.toString());
      this.fundRaisingEvent.targetInvestors.map((contact) => {
        if (contacts.filter((cont) => cont.id == contact.id).length > 0) {
          let index = this.fundRaisingEvent.targetInvestors.findIndex((t) => {
            return t.id === contact.id;
          });
          indexList.push(index);
        }
      });
      indexList.map((index) => {
        this.fundRaisingEvent.targetInvestors.splice(index - cpt, 1);
        cpt++;
      });
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  checkEndDate() {
    if (this.fundRaisingEvent.startDate > this.fundRaisingEvent.endDate) {
      this.fundRaisingEvent.endDate = null;
    }
  }
  groupUsers(serchResults) {
    let selectedItemGroups: SelectItemGroup[] = [];
    let itemGroup: SelectItemGroup = {
      label: SearchableEntityEnum.USER,
      items: [],
    };
    for (let entity of serchResults) {
      itemGroup.items.push(entity);
    }
    selectedItemGroups.push(itemGroup);
    return selectedItemGroups;
  }
  groupInvestors(serchResults) {
    let selectedItemGroups: SelectItemGroup[] = [];
    let itemGroup: SelectItemGroup = {
      label: SearchableEntityEnum.INVESTOR,
      items: [],
    };
    for (let entity of serchResults) {
      itemGroup.items.push(entity);
    }
    selectedItemGroups.push(itemGroup);
    return selectedItemGroups;
  }

  uploadFinishedEvent($event) {
    this.fundRaisingEvent.documents.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}
