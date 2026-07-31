import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { Contact, CompanyDetails } from 'models-lib';
import { Project } from '../../../models/Project';
import { InvestmentPlan } from 'src/app/grant-management/models/InvestmentPlan';
import { FinancialPlan } from 'src/app/grant-management/models/FinancialPlan';

@Component({
  selector: 'app-grant-project-list-details',
  templateUrl: './grant-project-details.component.html',
  styleUrls: ['./grant-project-details.component.css'],
})
export class GrantProjectDetailsComponent implements OnInit {
  @Input() data: any;
  promoter: Contact;
  company: CompanyDetails;
  project: Project;
  investmentPlan: InvestmentPlan;
  financialPlan: FinancialPlan;

  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  @ViewChild('promoterDetailsContainer', { read: ViewContainerRef, static: true })
  promoterDetailsContainer: ViewContainerRef;

  constructor(private moduleLoadService?: ModuleLoadService) {}

  ngOnInit(): void {
    console.log(this.data);
    this.promoter = this.data.promoter;
    this.company = this.data.company;
    this.project = this.data;
    this.financialPlan = this.data.financialPlan;
    this.investmentPlan = this.data.investmentPlan;
  }

  closeWindow() {
    this.closeEvent.emit();
  }
}
