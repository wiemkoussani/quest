import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FtiGrant } from 'src/app/grant-management/models/FtiGrant';
import { InfrastructureExpenses } from 'src/app/grant-management/models/InfrastructureExpenses';
import { RegionalDevelopmentGrant } from 'src/app/grant-management/models/RegionalDevelopmentGrant';
import { GrantManagementService } from 'src/app/grant-management/services/grant-management.service';
import { RegionalDevelopmentGrantService } from 'src/app/grant-management/services/regional-development-grant.service';
import { noop } from 'rxjs';

@Component({
  selector: 'app-regional-development-grant-info',
  templateUrl: './regional-development-grant-info.component.html',
  styleUrls: ['./regional-development-grant-info.component.css'],
})
export class RegionalDevelopmentGrantInfoComponent implements OnInit {
  @Input() data;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  grantTypes: any[] = [];
  grantObject: RegionalDevelopmentGrant;
  groups: any[] = [];
  submitted: boolean = false;
  categories: any[];
  regionalDevelopmentGrantTypes: any[];
  parameters: any;
  type: string;
  category: string;
  infrastructureExpenses: InfrastructureExpenses;
  addInfraExp = false;
  grant: FtiGrant;
  editInfrastructure: boolean = false;
  checkboxDisabled: boolean = true;
  doesCalculatedAmountExceedGrantAmount = false;
  doesCalculatedAmountExceedGrantAmount2 = false;
  constructor(
    private regionalDevelopmentGrantService: RegionalDevelopmentGrantService,
    private ftiGrantService: GrantManagementService,
  ) {
    this.infrastructureExpenses = new InfrastructureExpenses();
    this.grantObject = new RegionalDevelopmentGrant();
  }

  ngOnInit(): void {
    this.grant = this.data.grant;
    this.addInfraExp = this.data.addInfraExp;
    this.getRegionalDevelopmentGrantById();
    this.checkForExistingInfrastructureExpenses();
    this.ftiGrantService.getGrantsParameters().subscribe((res) => {
      this.regionalDevelopmentGrantTypes = res['regionalDevelopmentGrantTypes'];
      this.categories = res['categories'];
    });
  }
  getRegionalDevelopmentGrantById() {
    this.regionalDevelopmentGrantService.getRegionalDevelopmentGrantById(this.grant.id).subscribe((data) => {
      this.grantObject = data;
      this.setDelegationGroup(this.grantObject, this.grant);
      this.infrastructureExpenses = InfrastructureExpenses.create(data.infrastructureExpenses);
      this.infrastructureExpenses.grantToBeAwarded = this.getInfrastructureExpensesGrant();
      if (this.grant.editInfrastructure) {
        this.editInfrastructure = this.grant.editInfrastructure;
        this.setGovernmentCoverageAndTotalAmountToNull();
      }
      this.doesCalculatedAmountExceedGrantAmount =
        Math.abs(this.grant.project.grantAmount - this.infrastructureExpenses.grantToBeAwarded) /
          this.grant.project.grantAmount >
        0.001;
      this.doesCalculatedAmountExceedGrantAmount2 =
        Math.abs(this.grant.project.grantAmount - this.grantObject.premiumToBeVerified) /
          this.grant.project.grantAmount >
        0.001;
    });
    console.log(this.editInfrastructure);
  }

  setDelegationGroup(grantObject: RegionalDevelopmentGrant, grant: FtiGrant) {
    if (grantObject != null) {
      grantObject.group = 'NO_GROUP';
      if (grant?.project?.delegation?.delegationGroup != null) {
        grantObject.group = grant?.project?.delegation?.delegationGroup;
      }
    }
  }

  getGrant() {
    this.grantObject.infrastructureExpenses = this.infrastructureExpenses;
    return this.grantObject;
  }

  onInputChange() {
    this.infrastructureExpenses.grantToBeAwarded = this.getInfrastructureExpensesGrant();
  }

  getInfrastructureExpensesGrant() {
    return Math.min(
      this.infrastructureExpenses.totalAmountOfInfrastructureWorks * (this.infrastructureExpenses.percentage / 100),
      this.infrastructureExpenses.maximumAmount,
    );
  }

  setGovernmentCoverageAndTotalAmountToNull() {
    this.infrastructureExpenses.governmentCoverageOfInfrastructureExpenses = null;
    this.infrastructureExpenses.totalAmountOfInfrastructureWorks = null;
  }

  setInfrastructureGrantPossibility(event) {
    this.grantObject.hasInfrastructureRight = event.checked;
    this.regionalDevelopmentGrantService
      .updateRegionalDevelopmentGrantInfrastructureRight(this.grant.id, this.grantObject)
      .subscribe((res) => {
        this.grantObject.hasInfrastructureRight = res;
      });
    this.dataChangeEvent.emit(this.grantObject.hasInfrastructureRight);
  }

  checkForExistingInfrastructureExpenses() {
    this.regionalDevelopmentGrantService.checkForExistingInfrastructureExpenses(this.grant.id).subscribe((res) => {
      this.checkboxDisabled = res;
    });
  }

  close() {
    this.dataChangeEvent.emit(this.grantObject.hasInfrastructureRight);
    this.closeEvent.emit('close');
  }
}
