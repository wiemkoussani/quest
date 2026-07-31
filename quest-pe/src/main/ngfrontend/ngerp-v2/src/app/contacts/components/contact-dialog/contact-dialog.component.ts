import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { Contact } from 'src/app/contacts/models/contact';
import { NotificationStatusEnum, DealCheckDto } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ContactsService } from 'src/app/contacts/services/contacts.service';
import { isNil } from 'lodash';
import { SearchService } from '../../../utils/services/search.service';
import { WindowConfigService, WindowService } from 'window-lib';
import { AuditComponent, SearchableEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { InvestorsService } from '../../../investors/services/investors.service';
import { FundContactCheckDto } from '../../models/fund-contact-check-dto';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-contact-dialog',
  templateUrl: './contact-dialog.component.html',
  styleUrls: ['./contact-dialog.component.css'],
})
export class ContactDialogComponent extends AuditComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  fundRelated: boolean = false;
  investorRelated: boolean = false;
  investorVehicleRelated: boolean = false;
  contact: Contact;
  submitted: boolean = false;
  investorVehicles: any[] = [];
  fundContactCheckDto: FundContactCheckDto = new FundContactCheckDto();
  isDuplicatedFundContact: boolean = false;
  teamMembersGroups: any[] = [
    { label: 'FundRaising', teamMembers: [], type: 'Multiple', fieldName: 'fundRaising' },
    { label: 'AC Member', teamMembers: [], type: 'Multiple', fieldName: 'acMember' },
    { label: 'ProxyAC Member', teamMembers: [], type: 'Multiple', fieldName: 'proxyAcMember' },
    { label: 'Signatory', teamMembers: [], type: 'Multiple', fieldName: 'signatory' },
    { label: 'Monitoring', teamMembers: [], type: 'Multiple', fieldName: 'monitoring' },
    { label: 'Administration', teamMembers: [], type: 'Multiple', fieldName: 'administration' },
    { label: 'Capital calls', teamMembers: [], type: 'Multiple', fieldName: 'capitalCalls' },
    { label: 'Legal', teamMembers: [], type: 'Multiple', fieldName: 'legal' },
  ];
  imageEntry: { [key: string]: any } = {};
  countryEntry: { [key: string]: any } = {};
  autocompleteEntries: { [key: string]: any } = {};
  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    private contactsService: ContactsService,
    private globalMessageService: GlobalMessageService,
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private investorsService: InvestorsService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit() {
    console.log(this.data);
    this.investorRelated = this.data.investorRelated;
    this.investorVehicleRelated = this.data.isInvestorVehicle;

    this.contact = this.data.contact;
    this.setTeamsGroupsMembers();

    if (this.investorVehicleRelated) {
      this.contact.investorVehicle = this.data.investorVehicle;
      this.contact.investor = this.contact.investorVehicle.parentInvestor;
    } else {
      if (this.contact.investor != null)
        this.investorsService
          .getVehiclesParameters(this.contact.investor.id)
          .subscribe((res) => (this.investorVehicles = res));
    }
    this.fundRelated = this.data.fundRelated;
  }
  setTeamsGroupsMembers() {
    this.teamMembersGroups.forEach((teamMembersGroup) => {
      teamMembersGroup.teamMembers = !isNil(this.contact[teamMembersGroup.fieldName])
        ? this.contact[teamMembersGroup.fieldName]
        : [];
    });
  }
  setInvestorRelated() {
    this.investorRelated = true;
  }

  saveContact() {
    this.submitted = true;
    if (!this.validSave() || this.isDuplicatedFundContact) {
      return;
    }
    this.updateContactTeamsGroupsMembers();
    if (this.fundRelated) {
      this.contactsService.saveFundContact(this.contact).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
    }
    if (this.investorRelated || this.investorVehicleRelated) {
      this.contactsService.saveInvestorFundContact(this.contact.investor.id, this.contact).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
    }
  }

  onClear(field: string) {
    this.checkDuplicateFundContact();
    switch (field) {
      case 'Investor': {
        this.contact.investor = null;
        break;
      }
      case 'Fund': {
        this.contact.fund = null;
        break;
      }
    }
  }

  validSave(): boolean {
    if (this.fundRelated) {
      return !isNil(this.contact.investor);
    }
    if (this.investorRelated || this.investorVehicleRelated) {
      return !isNil(this.contact.fund);
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
  onInvestorChange(event) {
    if (this.fundRelated) {
      this.contact.investorVehicle = null;
      if (this.contact.investor != null)
        this.investorsService
          .getVehiclesParameters(this.contact.investor.id)
          .subscribe((res) => (this.investorVehicles = res));
    }
  }
  updateTeamMembersGroups(event) {
    this.teamMembersGroups = event;
  }
  updateContactTeamsGroupsMembers() {
    this.teamMembersGroups.forEach((teamMembersGroup) => {
      this.contact[teamMembersGroup.fieldName] = teamMembersGroup.teamMembers;
    });
  }

  checkDuplicateFundContact() {
    this.fundContactCheckDto = {
      fundId: this.contact?.fund?.id,
      investorId: this.contact?.investor?.id,
      investorVehicleId: this.contact?.investorVehicle?.id,
    };
    if (this.fundContactCheckDto.fundId != null && this.fundContactCheckDto.investorId) {
      this.contactsService.checkFundContactExistence(this.fundContactCheckDto).subscribe((res) => {
        this.isDuplicatedFundContact = res['result'];
      });
    }
  }
  getDescriptionInvestor(entity: any) {
    let description = '';
    const subType = entity.subType;

    if (subType == 'VEHICLE') {
      description += subType;
    }
    return description;
  }
  // onSelectionChange(value: any[]) {
  //   if (value && value.length > 1) {
  //     this.contact.investor = [value[value.length - 1]];
  //   } else {
  //     this.contact.investor = value || [];
  //   }
  // }
}
