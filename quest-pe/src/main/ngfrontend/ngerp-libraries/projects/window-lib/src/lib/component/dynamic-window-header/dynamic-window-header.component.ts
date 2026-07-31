import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  EventEmitter,
  Input,
  OnChanges,
  OnInit,
  Optional,
  SimpleChanges,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { WindowConfig } from '../windowConfig';
import { IntroJsService } from '../intro-js/intro-js.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-dynamic-window-header',
  templateUrl: './dynamic-window-header.component.html',
  styleUrls: ['./dynamic-window-header.component.css'],
})
export class DynamicWindowHeaderComponent implements OnInit, OnChanges {
  @Input() component;
  @Input() config: WindowConfig;
  translateService?: TranslateService;

  constructor(private cfr: ComponentFactoryResolver, private introJsService: IntroJsService) {}
  @ViewChild('header', { read: ViewContainerRef, static: true }) container: ViewContainerRef;
  headerComponentRef: ComponentRef<{}>;

  onMinimize: EventEmitter<any> = new EventEmitter();

  ngOnInit(): void {
    if (this.component?.headerComponent != null) {
      this.container.clear();
      this.headerComponentRef = this.container.createComponent(
        this.cfr.resolveComponentFactory(this.component?.headerComponent),
      );
      const headerInstance: any = this.headerComponentRef.instance;
      headerInstance.component = this.component;
    }
  }
  ngOnChanges(changes: SimpleChanges): void {
    if (changes['component'] != null) {
      this.component = changes['component'].currentValue;
    }
    if (this.component?.headerComponent != null) {
      this.container.clear();
      this.headerComponentRef = this.container.createComponent(
        this.cfr.resolveComponentFactory(this.component?.headerComponent),
      );
      const headerInstance: any = this.headerComponentRef.instance;
      headerInstance.component = this.component;
    }
  }

  minimizeWindow() {
    this.onMinimize.emit();
  }

  demo() {
    if (this.translateService) {
      this.introJsService.startIntro(this.config.tutoInfo, (key: string) => this.translateService.instant(key));
    } else {
      this.introJsService.startIntro(this.config.tutoInfo);
    }
  }
  handleDataUpdate(updatedData: any): void {
    if (this.headerComponentRef && this.headerComponentRef.instance) {
      const headerInstance = this.headerComponentRef.instance as any;
      if (headerInstance.handleDataUpdate) {
        headerInstance.handleDataUpdate(updatedData);
      }
    }
  }
}
