import { Component, EventEmitter, OnDestroy, OnInit, Output } from '@angular/core';
import { SearchService } from 'src/app/utils/services/search.service';
import { Window } from 'window-lib';
import { TreeNode } from 'primeng/api';
import { SubSink } from 'subsink';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { isNil } from 'lodash';
import { InvestorsService } from 'src/app/investors/services/investors.service';
import { AfricinvestEntity } from 'models-lib';

@Component({
  selector: 'app-investor-contact-dislay-window',
  templateUrl: './investor-contact-dislay-window.component.html',
  styleUrls: ['./investor-contact-dislay-window.component.css'],
})
export class InvestorContactDislayWindowComponent extends Window implements OnInit, OnDestroy {
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  otherContacts: any[] = [];
  ivestorContactTree: TreeNode[] = [];
  subs = new SubSink();
  investorsIds: number[] = [];
  selectedContacts: any[] = [];
  acComposition: any[] = [];
  inputContact: any[] = [];
  contactRelateToInvestor = [];
  contactsIds: any[] = [];
  investorsContacts = [];
  investorsToAdd = [];
  isFREvent: boolean;
  // contactsByInvestorIdMap:Map<String,any[]> =new Map<string,null>();

  constructor(
    private investorsService: InvestorsService,
    private contactService: ContactService,
    public searchService: SearchService,
  ) {
    super();
  }

  ngOnInit() {
    this.isFREvent = !isNil(this.data.isFREvent) ? this.data.isFREvent : false;
    this.getAllInvestorsDetails();
  }

  getAllInvestorsDetails() {
    this.data.contactInvestors.map((res) => {
      if (res.type == 'INVESTOR') this.investorsIds.push(res.id);
      else this.selectedContacts.push(res.id.toString());
      this.inputContact = this.data.contactInvestors.filter((res) => res.type == 'CONTACT');
      this.selectedContacts = this.selectedContacts.filter(
        (contact, index) => this.selectedContacts.indexOf(contact) === index,
      );
    });
    this.subs.sink = this.contactService
      .getContactsEmployedByInvestors(this.data.contactInvestors)
      .subscribe((res: Map<number, any[]>) => {
        Object.keys(res).map((key) => {
          if (this.investorsIds.indexOf(parseInt(key)) < 0) this.investorsToAdd.push(parseInt(key));
        });
        this.getAllInvestorsByIds(this.investorsToAdd, res);
      });
  }
  getAllInvestorsByIds(ids: number[], map: Map<number, any[]>) {
    this.subs.sink = this.investorsService.getInvestorsByIds(ids).subscribe((res) => {
      res.map((investor) => this.data.contactInvestors.push(investor));
      this.constructTree(map);
      this.getAllOtherContacts();
    });
  }
  constructTree(map: Map<number, any[]>) {
    Object.keys(map).map((key) => {
      let data: TreeNode = {};
      let investor: any = this.data.contactInvestors.find((res) => res.type == 'INVESTOR' && res.id == parseInt(key));

      data.data = investor;
      data.expanded = true;
      data.children = [];
      let contactIds = [];
      map[key].map((contact) => {
        this.contactRelateToInvestor.push(contact.id);
        contact.name = `${contact.firstName} ${contact.lastName}`;
        contact.type = 'CONTACT';
        let child: TreeNode = {};
        child.data = contact;
        data.children.push(child);
        contactIds.push(contact.id);
        let newContact: any = {};
        AfricinvestEntity;
        newContact.name = `${contact.name}(${contact.employedBy})`;
        newContact.id = contact.id;
        newContact.type = 'CONTACT';
        newContact.subType = null;
        newContact.employedBy = contact.employedBy;
        this.investorsContacts.push(newContact);
      });
      // this.contactsByInvestorIdMap.set(investor.id.toString(),contactIds);
      this.ivestorContactTree.push(data);
    });
    this.ivestorContactTree = [...this.ivestorContactTree];
    this.selectedContacts = [...this.selectedContacts];
    console.log('inv contact tree=>', this.ivestorContactTree);
    console.log('selectedContacts=>', this.selectedContacts);
  }

  getAllOtherContacts() {
    let contactsIds = this.selectedContacts.filter((id) => this.contactRelateToInvestor.indexOf(parseInt(id)) < 0);
    if (contactsIds.length != 0)
      this.subs.sink = this.contactService.getContactsById(contactsIds).subscribe((res) => {
        this.otherContacts = [...res];
        this.otherContacts.map((contact) => {
          contact.name = `${contact.firstName} ${contact.lastName}(${contact.employedBy})`;
          contact.type = 'CONTACT';
          this.acComposition.push(contact);
        });
      });
  }

  save() {
    let acComposition = [];
    console.log('selectedContacts==>', this.selectedContacts);
    this.selectedContacts.map((id) => {
      let newContact = this.acComposition.find((cont) => cont.id == parseInt(id));
      if (!isNil(newContact) && acComposition.indexOf(newContact) < 0) acComposition.push(newContact);
      newContact = null;
      newContact = this.investorsContacts.find((cont) => cont.id == parseInt(id));
      if (!isNil(newContact) && acComposition.indexOf(newContact) < 0) {
        acComposition.push(newContact);
      }
    });
    let investors = this.data.contactInvestors.filter(
      (res) => res.type == 'INVESTOR' && this.investorsIds.indexOf(res.id) >= 0,
    );
    investors.map((inv) => acComposition.push(inv));
    //console.log("map===>",this.contactsByInvestorIdMap)
    this.dataChangeEvent.emit(acComposition);
    //this.dataChangeEvent.emit({'result':acComposition,'contactByInvestorIdMap':this.contactsByInvestorIdMap});
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }
  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }
}
