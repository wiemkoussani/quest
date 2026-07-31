import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { EconomicPerformance } from 'src/app/grant-management/models/EconomicPerformance';
import { EconomicPerformanceService } from 'src/app/grant-management/services/economic-performance.service';
import { GrantManagementService } from '../../../services/grant-management.service';

@Component({
  selector: 'app-economic-performance-info',
  templateUrl: './economic-performance-info.component.html',
  styleUrls: ['./economic-performance-info.component.css'],
})
export class EconomicPerformanceInfoComponent implements OnInit {
  @Input() grant: EconomicPerformance;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  grantTypes: any[] = [];
  submitted: boolean = false;
  categories: any[];
  subCategories: any[] = [];
  types: any[];
  doesCalculatedAmountExceedGrantAmount: any;
  constructor(
    private economicPerformanceService: EconomicPerformanceService,
    private grantManagementService: GrantManagementService,
  ) {}

  ngOnInit(): void {
    this.getEconomicPerformanceById();
    this.getParameters();
  }
  getEconomicPerformanceById() {
    this.economicPerformanceService.getEconomicPerformanceById(this.grant.id).subscribe((data) => {
      this.grant = data;
      this.doesCalculatedAmountExceedGrantAmount =
        Math.abs(this.grant.project.grantAmount - this.grant.premiumToBeVerified) / this.grant.project.grantAmount >
        0.001;
    });
  }
  getParameters() {
    this.grantManagementService.getGrantsParameters().subscribe((data) => {
      this.types = data.economicPerformanceGrantTypes;
      this.categories = data.economicPerformanceGrantCategories;
    });
  }
}
