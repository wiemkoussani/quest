import { Component, ComponentFactoryResolver, ComponentRef, OnInit, ViewChild, ViewContainerRef } from '@angular/core';
import { TemplateAffectationRulesComponent } from '../template-affectation-rules/template-affectation-rules.component';
import { DefaultTemplateAffectationComponent } from '../../default-template-affectation/default-template-affectation.component';
import { SelectItem } from 'primeng/api';
import { MetricInstanceService } from '../../services/metric-instance.service';
import { TemplateService } from '../../services/template.service';
import { ConfirmationDialogService } from 'window-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-template-affectation',
  templateUrl: './template-affectation.component.html',
  styleUrls: ['./template-affectation.component.css'],
})
export class TemplateAffectationComponent implements OnInit {
  @ViewChild('affectationRules', { read: ViewContainerRef, static: true }) affectationRulesContainer: ViewContainerRef;
  @ViewChild('defaultAffectation', { read: ViewContainerRef, static: true })
  defaultAffectationContainer: ViewContainerRef;
  categoriesList: SelectItem[] = [];
  selectedCategory: any = { value: '' };
  rulesComponent: ComponentRef<TemplateAffectationRulesComponent>;
  defaultComponent: ComponentRef<DefaultTemplateAffectationComponent>;
  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private metricInstanceService: MetricInstanceService,
    private templateService: TemplateService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {
    this.metricInstanceService.getMetricsCategories().subscribe((res) => {
      this.categoriesList = [];
      res.map((category) => this.categoriesList.push({ label: category.value, value: category }));
      this.selectedCategory = this.categoriesList[0].value;
      this.injectRulesComponent();
      this.injectDefaultComponent();
      this.rulesComponent.instance.category = this.selectedCategory.value;
      this.defaultComponent.instance.category = this.selectedCategory.value;
    });
  }

  injectRulesComponent = () => {
    this.affectationRulesContainer.detach();
    const factory = this.componentFactoryResolver.resolveComponentFactory(TemplateAffectationRulesComponent);
    this.rulesComponent = factory.create(this.affectationRulesContainer.parentInjector);
    this.affectationRulesContainer.insert(this.rulesComponent.hostView);
  };

  injectDefaultComponent = () => {
    this.defaultAffectationContainer.detach();
    const factory = this.componentFactoryResolver.resolveComponentFactory(DefaultTemplateAffectationComponent);
    this.defaultComponent = factory.create(this.defaultAffectationContainer.parentInjector);
    this.defaultAffectationContainer.insert(this.defaultComponent.hostView);
  };

  save(options: { saveWithExecution: boolean } = { saveWithExecution: false }) {
    this.templateService
      .saveTemplateAffectationRules(
        {
          rules: this.rulesComponent.instance.rules,
          defaultStrategy: this.defaultComponent.instance.defaultStrategy,
          customAffectationTemplates: this.defaultComponent.instance.customAffectationTemplates,
          saveWithExecution: options.saveWithExecution,
        },
        this.selectedCategory.value,
      )
      .subscribe(() => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Template Affectation Rule has been saved',
          'Success',
        );
      });
  }

  applyToAll() {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to apply these rules to all companies ?')
      .subscribe(() => {
        this.save({ saveWithExecution: true });
      });
  }

  applyNewCompaniesOnly() {
    this.save({ saveWithExecution: false });
  }

  setStyle(event) {
    this.categoriesList.map((item) => {
      if (this.categoriesList.indexOf(item) == event.index) {
        item.styleClass = 'categories';
      } else {
        item.styleClass = '';
      }
    });
  }

  categoryClickHandler($event: any) {
    this.selectedCategory = this.categoriesList[$event.index].value;
    this.setStyle($event);
    this.rulesComponent.instance.category = this.selectedCategory.value;
    this.defaultComponent.instance.category = this.selectedCategory.value;
  }
}
