import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { EconomicSectors } from 'src/app/grant-management/models/EconomicSectors';
import { EconomicSectorsService } from 'src/app/grant-management/services/economic-sectors.service';
import { GrantManagementService } from '../../../services/grant-management.service';

@Component({
  selector: 'app-economic-sectors-info',
  templateUrl: './economic-sectors-info.component.html',
  styleUrls: ['./economic-sectors-info.component.css'],
})
export class EconomicSectorsInfoComponent implements OnInit {
  @Input() grant: EconomicSectors;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  groups: any[] = [];
  submitted: boolean = false;
  grantCategories: any[] = [];
  categories: any[] = [];
  doesCalculatedAmountExceedGrantAmount: any = false;
  constructor(
    private economicSectorsService: EconomicSectorsService,
    private grantManagementService: GrantManagementService,
  ) {}

  ngOnInit(): void {
    this.getEconomicSectorsById();
    this.getParameters();
  }
  getEconomicSectorsById() {
    this.economicSectorsService.getEconomicSectorsById(this.grant.id).subscribe((data) => {
      this.grant = data;
      this.doesCalculatedAmountExceedGrantAmount =
        Math.abs(this.grant.project.grantAmount - this.grant.premiumToBeVerified) / this.grant.project.grantAmount >
        0.001;
    });
  }
  getParameters() {
    this.grantManagementService.getGrantsParameters().subscribe((data) => {
      this.grantCategories = data.economicSectorsGrantCategories;
      this.categories = data.economicSectorsGrantCategories;
    });
  }
}
