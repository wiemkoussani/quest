import { Component, Input, OnInit } from '@angular/core';
import { CompanyDetails } from 'models-lib';

@Component({
  selector: 'app-grant-company-details',
  templateUrl: './grant-company-details.component.html',
  styleUrls: ['./grant-company-details.component.css'],
})
export class GrantCompanyDetailsComponent implements OnInit {
  @Input() company: CompanyDetails;
  constructor() {}

  ngOnInit(): void {}
}
