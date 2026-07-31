import {
  AfterViewInit,
  Component,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { CustomizedEmailsTemplateGalleryComponent } from './customized-emails-template-gallery/customized-emails-template-gallery.component';
import { NotificationEmailsTemplateGalleryComponent } from './notification-emails-template-gallery/notification-emails-template-gallery.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { UnlayerTemplateGalleryComponent } from './unlayer-template-gallery/unlayer-template-gallery.component';

@Component({
  selector: 'app-template-gallery',
  templateUrl: './template-gallery.component.html',
  styleUrls: ['./template-gallery.component.css'],
})
export class TemplateGalleryComponent implements OnInit, AfterViewInit {
  @Input() data;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();

  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  constructor(private moduleLoadService: ModuleLoadService) {}

  ngOnInit() {
    console.log(this.data);
  }

  ngAfterViewInit() {
    if (this.data === 'CUSTOMIZED') {
      this.createCustomizedEmailTemplateGalleryComponent();
    } else if (this.data === 'NOTIFICATION') {
      this.createNotificationEmailsTemplateGalleryComponent();
    } else if (this.data === 'UNLAYER') {
      this.createUnlayerEmailsTemplateGalleryComponent();
    }
  }

  createCustomizedEmailTemplateGalleryComponent() {
    this.moduleLoadService
      .loadModule(CustomizedEmailsTemplateGalleryComponent)
      .then(() => {
        const factory = this.moduleLoadService.cfr.resolveComponentFactory(CustomizedEmailsTemplateGalleryComponent);
        const componentRef = factory.create(this.container.parentInjector);
        setTimeout(() => {
          componentRef.instance.dataChangeEvent.subscribe(() => this.dataChangeEvent.emit({ change: true }));
          componentRef.instance.closeEvent.emit();
        });
        this.container.insert(componentRef.hostView);
      })
      .catch((err) => console.error(err));
  }

  createNotificationEmailsTemplateGalleryComponent() {
    this.moduleLoadService
      .loadModule(NotificationEmailsTemplateGalleryComponent)
      .then(() => {
        const factory = this.moduleLoadService.cfr.resolveComponentFactory(NotificationEmailsTemplateGalleryComponent);
        const componentRef = factory.create(this.container.parentInjector);
        this.container.insert(componentRef.hostView);
      })
      .catch((err) => console.error(err));
  }
  createUnlayerEmailsTemplateGalleryComponent() {
    this.moduleLoadService
      .loadModule(UnlayerTemplateGalleryComponent)
      .then(() => {
        const factory = this.moduleLoadService.cfr.resolveComponentFactory(UnlayerTemplateGalleryComponent);
        const componentRef = factory.create(this.container.parentInjector);
        this.container.insert(componentRef.hostView);
      })
      .catch((err) => console.error(err));
  }

  closeWindow() {
    this.closeEvent.emit('close');
  }
}
