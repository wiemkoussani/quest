import { Directive, Input, TemplateRef, ViewContainerRef, OnInit, NgModule, Inject } from '@angular/core';
import { QuestConfigServiceInterface } from '../interfaces/quest-config.service.interface';

@Directive({
  selector: '[featureToggle]',
})
export class FeatureToggleDirective implements OnInit {
  @Input() featureToggle: string;

  constructor(
    @Inject('CONFIG') private CONFIG: any,
    @Inject('QuestConfigService') private questConfigService: QuestConfigServiceInterface,
    private templateRef: TemplateRef<any>,
    private viewContainer: ViewContainerRef,
  ) {}

  ngOnInit() {
    if (this.isVisible(this.featureToggle)) {
      this.viewContainer.createEmbeddedView(this.templateRef);
    } else {
      this.viewContainer.clear();
    }
  }

  isVisible(key: string): boolean {
    let current = true;
    if (key != null) {
      const keys = key.split('.');
      current = this.questConfigService.visiblityData;
      for (const k of keys) {
        current = current[k];
      }
    }

    return current;
  }

  isEnabled() {
    const { features } = this.CONFIG;
    const { fields } = this.CONFIG;

    if (features['*']) {
      return true;
    }
    if (!this.featureToggle) {
      return true;
    }
    if (this.featureToggle.split('.').length > 1) {
      return fields[this.featureToggle.split('.')[0]][this.featureToggle.split('.')[1]];
    }
    return features[this.featureToggle];
  }
}
