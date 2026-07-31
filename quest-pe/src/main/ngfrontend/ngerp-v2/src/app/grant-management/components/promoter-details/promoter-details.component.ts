import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { Contact } from 'models-lib';
import { ContactService } from '../../../crm-contact/services/contact.service';

@Component({
  selector: 'app-promoter-details',
  templateUrl: './promoter-details.component.html',
  styleUrls: ['./promoter-details.component.css'],
})
export class PromoterDetailsComponent implements OnInit {
  @Input() promoter: Contact;

  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  promoterFullName: string;
  submitted = false;
  nationalities: any[] = [];

  constructor(private contactService: ContactService) {}

  ngOnInit(): void {
    this.setFullName();
    this.contactService.getContactParameters().subscribe((res) => {
      this.nationalities = res['nationalities'];
    });
  }

  setFullName() {
    this.promoterFullName = `${this.promoter.firstName} ${this.promoter.lastName}`;
  }
  getPromoter(): Contact {
    return this.promoter;
  }
}
