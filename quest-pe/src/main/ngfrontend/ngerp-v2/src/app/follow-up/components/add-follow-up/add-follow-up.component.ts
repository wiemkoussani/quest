import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { AfricinvestEntity, EntityEnum, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';
import { AuditComponent, RelatedToParameters, SearchableEntityEnum } from 'utils-lib';
import { FollowUp } from '../../models/follow-up';
import { AutoComplete } from 'primeng/autocomplete';
import { SearchService } from 'src/app/utils/services/search.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { FollowUpService } from '../../services/follow-up.service';
import { Window } from 'window-lib';
import { isArray } from 'jquery';
import { EsgService } from 'src/app/esg/services/esg.service';
import { isNil } from 'lodash';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-add-follow-up',
  templateUrl: './add-follow-up.component.html',
  styleUrls: ['./add-follow-up.component.css'],
})
export class AddFollowUpComponent extends AuditComponent implements OnInit {
  @ViewChild('autoComplete', { static: true }) autoComplete: AutoComplete;
  @Input() data;
  activeIndex = 0;
  relatedToParam: RelatedToParameters;
  submitted: boolean = false;
  searchEntitiesForRelatedTo: SearchableEntityEnum[] = [
    SearchableEntityEnum.CONTACT,
    SearchableEntityEnum.COMPANY,
    SearchableEntityEnum.FUND,
    SearchableEntityEnum.INVESTOR,
    SearchableEntityEnum.TAG,
  ];
  protectedRelatedToItems: AfricinvestEntity[] = [];
  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private followUpService: FollowUpService,
    private esgService: EsgService,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
    this.relatedToParam = new RelatedToParameters();
  }
  statusList = [];

  followUp: FollowUp = new FollowUp();
  ngOnInit(): void {
    console.log('data', this.data);
    if (this.data.activity != null) {
      this.followUp.activity = this.data.activity;
    }
    if (this.data.relatedTo != null) {
      this.followUp.relatedTo = isArray(this.data.relatedTo) ? [...this.data.relatedTo] : [this.data.relatedTo];
      this.protectedRelatedToItems = isArray(this.data.relatedTo) ? [...this.data.relatedTo] : [this.data.relatedTo];
    }
    if (this.data.followUp != null) {
      this.followUp = this.data.followUp;
    }
    this.esgService.getActionPlanParameter().subscribe((res) => {
      this.statusList = res.completionIndicatorList;
    });
  }

  transformTagTorelatedToObject(event) {
    if (this.relatedToParam.newTag) {
      if (
        this.relatedToParam.newTag.startsWith('#') &&
        !this.relatedToParam.filteredRelatedTo.find((el) => el.name == this.relatedToParam.newTag) &&
        !this.followUp.relatedTo.find((el) => el.name == this.relatedToParam.newTag)
      ) {
        let item = new AfricinvestEntity();
        item.name = this.relatedToParam.newTag;
        item.type = '5';
        this.followUp.relatedTo.push(item);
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
      this.followUp.relatedTo.map((entry) => {
        tbl.push(entry);
      });
      this.followUp.relatedTo = [];
      this.followUp.relatedTo = [...tbl];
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
  save() {
    this.submitted = true;
    if (!this.isValidSave()) {
      return;
    }
    this.followUpService.saveFollowUp(this.followUp).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.FOLLOW_UP,
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.FOLLOW_UP,
        );
      },
    );
  }
  cancel() {
    this.closeEvent.emit();
  }
  isValidSave() {
    return !isNil(this.followUp.name);
  }

  onNameInput(): void {
    if (this.followUp.name.trim() === '') {
      this.followUp.name = null;
    }
  }
  uploadFinishedEvent($event) {
    console.log('finsihed');

    this.followUp.documents.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}
