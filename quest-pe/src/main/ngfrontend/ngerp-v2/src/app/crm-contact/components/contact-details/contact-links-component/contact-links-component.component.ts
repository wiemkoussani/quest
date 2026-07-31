import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2 } from '@angular/core';
import { ContactLinkType } from 'src/app/crm-contact/models/contactLinkType-enum';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { ContactLink } from 'src/app/utils/models/contact-link';
import { TranslateService } from '@ngx-translate/core';
import { AuditsService } from '../../../../utils/services/audits.service';
import { Observable } from 'rxjs';
import { isNil } from 'lodash';

/**
 * @deprecated
 */
@Component({
  selector: 'app-contact-links-component',
  templateUrl: './contact-links-component.component.html',
  styleUrls: ['./contact-links-component.component.css'],
})
export class ContactLinksComponentComponent implements OnInit {
  data: any;
  @Output() closeEvent = new EventEmitter();
  links: ContactLink[] = [];
  sortOrder: number = 1;
  sortField: string;
  initialEntityName: boolean = true;
  initialEntityType: boolean = true;
  initialLinkType: boolean = true;
  dateRowGroupMetadata: any;
  groupByField: string = null;
  cols: any = [];

  constructor(
    private contactService: ContactService,
    private auditsService: AuditsService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private translateService?: TranslateService,
  ) {}

  ngOnInit(): void {
    let translateData;
    this.translateService.get('CONTACTS').subscribe((res) => {
      translateData = res;
    });
    this.getAllContactLinks(this.data.id, this.data.revisionId).subscribe((res) => {
      res.forEach((element) => {
        let contactLink: ContactLink = new ContactLink(element.entity, element.linkTypeEnum, element.dynamicLinkType);
        contactLink.linkType = this.getConcernedLinkType(contactLink);
        contactLink.entityType = this.getConcernedEntityType(element.entity.type);
        console.log(contactLink.entityType);

        this.links.push(contactLink);
      });
      this.cols = [
        { field: 'entityName', header: translateData.LINKS_ENTITY, initialValue: this.initialEntityName },
        { field: 'entityType', header: translateData.LINKS_ENTITY_TYPE, initialValue: this.initialEntityType },
        { field: 'linkType', header: translateData.LINK_TYPE, initialValue: this.initialLinkType },
      ];
      this.updateRowGroupMetaData();
    });
  }
  getAllContactLinks(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.contactService.getAllContactLinks(id);
    }
    return this.contactService.getAllContactLinksAtSpecificRevision(id, revisionId);
  }
  getConcernedLinkType(contactLink: any): string {
    switch (contactLink.linkTypeEnum) {
      case ContactLinkType[ContactLinkType.EMPLOYEE]: {
        return 'Employee';
      }
      case ContactLinkType[ContactLinkType.IS_CONTACT_OWNER]: {
        return 'Is contact owner';
      }
      case ContactLinkType[ContactLinkType.INTRODUCER]: {
        return 'Introducer';
      }
      case ContactLinkType[ContactLinkType.HAS_CONTACT_OWNER]: {
        return 'Has contact owner';
      }
      case ContactLinkType[ContactLinkType.INTRODUCED_BY]: {
        return 'Introduced by';
      }
      case ContactLinkType[ContactLinkType.COMPANY_MAIN_CONTACT]: {
        return 'Company main contact';
      }
      case ContactLinkType[ContactLinkType.COMPANY_SHAREHOLDER]: {
        return 'Company shareholder';
      }
      case ContactLinkType[ContactLinkType.INVESTOR_PLACEMENT_AGENT]: {
        return 'Investor placement agent';
      }
      case ContactLinkType[ContactLinkType.FUND_LEGAL_REPRESENTATIVE]: {
        return 'Fund legal representative';
      }
      case ContactLinkType[ContactLinkType.FUND_PLACEMENT_AGENT]: {
        return 'Fund placement agent';
      }
      case ContactLinkType[ContactLinkType.DEAL_STAKEHOLDER]: {
        return 'Deal stakeholder';
      }
      case ContactLinkType[ContactLinkType.SPV_AUTHORIZED_SIGNATORY]: {
        return 'Spv authorized signatory';
      }
      case ContactLinkType[ContactLinkType.SPV_DIRECTOR]: {
        return 'Spv director';
      }
      case ContactLinkType[ContactLinkType.SPV_SHAREHOLDER]: {
        return 'Spv shareholder';
      }
      case ContactLinkType[ContactLinkType.DEAL_SOURCE]: {
        return 'Deal source';
      }
      case ContactLinkType[ContactLinkType.COMMITTEE_MEMBER]: {
        return contactLink.dynamicLinkType;
      }
    }
  }

  getConcernedEntityType(linkTypeEnum: string): string {
    switch (linkTypeEnum) {
      case 'INVESTOR': {
        return 'Investor';
      }
      case 'COMPANY': {
        return 'Company';
      }
      case 'OTHER_COMPANY': {
        return 'Other company';
      }
      case 'CONTACT': {
        return 'Contact';
      }
      case 'USER': {
        return 'User';
      }
      case 'FUND': {
        return 'Fund';
      }
      case 'SPV': {
        return 'SPV';
      }
      case 'DEAL': {
        return 'Deal';
      }
    }
  }

  updateRowGroupMetaData() {
    this.dateRowGroupMetadata = {};
    if (this.links) {
      for (let i = 0; i < this.links.length; i++) {
        let rowData = this.links[i];
        let date = rowData.entityName;
        this.dateRowGroupMetadata[date] = { index: i, size: 1 };
      }
    }
  }

  customGroupBy(field: string) {
    if (field == 'entityName') {
      this.customSort(field);
      this.dateRowGroupMetadata = {};
      for (let i = 0; i < this.links.length; i++) {
        let rowData = this.links[i];
        let date = rowData.entityName;
        if (i == 0) {
          this.dateRowGroupMetadata[date] = { index: 0, size: 1 };
        } else {
          let previousRowData = this.links[i - 1];
          let previousRowGroup = previousRowData.entityName;
          if (date === previousRowGroup) this.dateRowGroupMetadata[date].size++;
          else this.dateRowGroupMetadata[date] = { index: i, size: 1 };
        }
      }
      this.initialEntityName = false;
      this.initialEntityType = true;
      this.initialLinkType = true;
      this.groupByField = 'entityName';
      this.cols = [
        { field: 'entityName', header: 'Entity', initialValue: this.initialEntityName },
        { field: 'entityType', header: 'Entity type', initialValue: this.initialEntityType },
        { field: 'linkType', header: 'Link type', initialValue: this.initialLinkType },
      ];
    }
    if (field == 'entityType') {
      this.customSort(field);
      this.dateRowGroupMetadata = {};
      for (let i = 0; i < this.links.length; i++) {
        let rowData = this.links[i];
        let fileName = rowData.entityType;
        if (i == 0) {
          this.dateRowGroupMetadata[fileName] = { index: 0, size: 1 };
        } else {
          let previousRowData = this.links[i - 1];
          let previousRowGroup = previousRowData.entityType;
          if (fileName === previousRowGroup) this.dateRowGroupMetadata[fileName].size++;
          else this.dateRowGroupMetadata[fileName] = { index: i, size: 1 };
        }
      }
      this.initialEntityName = true;
      this.initialEntityType = false;
      this.initialLinkType = true;
      this.groupByField = 'entityType';
      this.cols = [
        { field: 'entityType', header: 'Entity type', initialValue: this.initialEntityType },
        { field: 'entityName', header: 'Entity', initialValue: this.initialEntityName },
        { field: 'linkType', header: 'Link type', initialValue: this.initialLinkType },
      ];
    }
    if (field == 'linkType') {
      this.customSort(field);
      this.dateRowGroupMetadata = {};
      for (let i = 0; i < this.links.length; i++) {
        let rowData = this.links[i];
        let filePath = rowData.linkType;
        if (i == 0) {
          this.dateRowGroupMetadata[filePath] = { index: 0, size: 1 };
        } else {
          let previousRowData = this.links[i - 1];
          let previousRowGroup = previousRowData.linkType;
          if (filePath === previousRowGroup) this.dateRowGroupMetadata[filePath].size++;
          else this.dateRowGroupMetadata[filePath] = { index: i, size: 1 };
        }
      }
      this.initialEntityName = true;
      this.initialEntityType = true;
      this.initialLinkType = false;
      this.groupByField = 'linkType';
      this.cols = [
        { field: 'linkType', header: 'Link type', initialValue: this.initialLinkType },
        { field: 'entityType', header: 'Entity type', initialValue: this.initialEntityType },
        { field: 'entityName', header: 'Entity', initialValue: this.initialEntityName },
      ];
    }
  }

  customSort(field: string) {
    if (this.sortField == field) {
      this.sortOrder = -1 * this.sortOrder;
    } else {
      this.sortOrder = 1;
    }
    this.links.sort((data1, data2) => {
      let value1: String;
      let value2: String;
      let result = null;
      if (field == 'entityName') {
        value1 = data1.entityName;
        value2 = data2.entityName;
      }
      if (field == 'entityType') {
        value1 = data1.entityType;
        value2 = data2.entityType;
      }
      if (field == 'linkType') {
        value1 = data1.linkType;
        value2 = data2.linkType;
      }
      if (value1 == null && value2 != null) result = -1;
      else if (value1 != null && value2 == null) result = 1;
      else if (value1 == null && value2 == null) result = 0;
      else if (typeof value1 === 'string' && typeof value2 === 'string') result = value1.localeCompare(value2);
      else result = value1 < value2 ? -1 : value1 > value2 ? 1 : 0;
      return this.sortOrder * result;
    });
    this.sortField = field;
    this.resetGroupby();
    this.groupByField = null;
    this.cols.find((el) => el.field == 'entityName').initialValue = this.initialEntityName;
    this.cols.find((el) => el.field == 'entityType').initialValue = this.initialEntityType;
    this.cols.find((el) => el.field == 'linkType').initialValue = this.initialLinkType;
  }

  resetGroupby() {
    this.initialEntityName = true;
    this.initialEntityType = true;
    this.initialLinkType = true;
  }
}
