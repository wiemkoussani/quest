import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { SearchService } from '../../../utils/services/search.service';
import { CompanyMetricService } from '../../services/company-metric.service';
import { CompanyMetricResponsible } from '../../models/company-metric-responsible';
import { AuditComponent, SearchableEntityEnum } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { SelectItemGroup } from 'primeng/api';

@Component({
  selector: 'app-company-metric-responsible',
  templateUrl: './company-metric-responsible.component.html',
  styleUrls: ['./company-metric-responsible.component.css'],
})
export class CompanyMetricResponsibleComponent extends AuditComponent implements OnInit {
  @Input() categories: any[] = [];
  @Input() companyId: number;
  companyMetricResponsibleList: CompanyMetricResponsible[] = [];

  constructor(
    private searchService: SearchService,
    private companyMetricService: CompanyMetricService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit() {
    this.categories = this.data.categories;
    this.companyMetricService.getResponsibles(this.companyId).subscribe((res: any[]) => {
      res = res.filter((companyMetricResponsible) => {
        return this.categories
          .map((category) => category.value.value)
          .includes(companyMetricResponsible.category.value);
      });
      const categoriesWithNoResponsibles: any[] = [];
      this.categories.forEach((category) => {
        if (
          !res.map((companyMetricResponsible) => companyMetricResponsible.category.value).includes(category.value.value)
        ) {
          categoriesWithNoResponsibles.push(category);
        }
      });
      this.companyMetricResponsibleList = res;
      categoriesWithNoResponsibles.forEach((category) => {
        const aCompanyMetricResponsible: CompanyMetricResponsible = new CompanyMetricResponsible(
          this.companyId,
          category.value,
        );
        this.companyMetricResponsibleList.push(aCompanyMetricResponsible);
      });
      this.companyMetricResponsibleList.forEach((companyMetricResponsible) => {
        companyMetricResponsible.responsibles.forEach((responsible) => {
          responsible.name = `${responsible.firstName} ${responsible.lastName}`;
        });
      });
    });
  }

  save() {
    this.companyMetricService.saveResponsibles(this.companyId, this.companyMetricResponsibleList).subscribe(() => {
      this.dataChangeEvent.emit();
      this.closeWindow();
    });
  }
}
