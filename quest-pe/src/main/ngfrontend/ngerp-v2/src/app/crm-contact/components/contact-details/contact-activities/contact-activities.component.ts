import {
  Component,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ModuleLoadService } from '../../../../utils/services/module-load.service';
import { ActivityDetailsComponent } from '../../activity-details/activity-details.component';

@Component({
  selector: 'app-contact-activities',
  templateUrl: './contact-activities.component.html',
  styleUrls: ['./contact-activities.component.css'],
})
export class ContactActivitiesComponent implements OnInit {
  data: any;
  @ViewChild('ActivitiesContainer', { read: ViewContainerRef }) activitiesContainer: ViewContainerRef;
  @Output() closeEvent = new EventEmitter();

  constructor(
    private moduleLoadService: ModuleLoadService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {}
  ngOnInit() {
    this.moduleLoadService.loadModule(ActivityDetailsComponent).then(() => {
      const activitiesListFactory = this.moduleLoadService.cfr.resolveComponentFactory(ActivityDetailsComponent);
      const activitiesListComponent = activitiesListFactory.create(this.activitiesContainer.parentInjector);
      activitiesListComponent.instance.data = { ...this.data };
      this.activitiesContainer.insert(activitiesListComponent.hostView);
    });
  }
}
