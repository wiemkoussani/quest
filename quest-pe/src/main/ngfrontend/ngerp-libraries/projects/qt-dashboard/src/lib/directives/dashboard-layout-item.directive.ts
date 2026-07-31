import {
    ComponentFactoryResolver,
    ComponentRef,
    Directive,
    EventEmitter,
    Input,
    OnChanges,
    OnDestroy,
    OnInit, Output,
    ViewContainerRef
} from '@angular/core';
import {GridsterConfig} from 'angular-gridster2';
import {CustomGridsterComponent} from '../models/custom-gridster-component';
import {noop} from 'rxjs';

@Directive({
    selector: '[qtDashboardLayoutItem]'
})

export class DashboardLayoutItemDirective implements OnInit, OnChanges, OnDestroy {

    @Input() customGridsterComponent: CustomGridsterComponent;
    @Input() gridsterOptions: GridsterConfig;
    @Input() onGridResize: EventEmitter<any>;
    @Input() onItemResize: EventEmitter<any> = new EventEmitter();
    @Input() widgetsMap;
    @Input() usedWidgets;
    @Input() initializer;
    @Output() onDataChange: EventEmitter<any> = new EventEmitter();
    private dynamicComponentRef: ComponentRef<any>;
    private gridResizeTimer: any;
    private itemResizeTimer: any;
    private currentWidget: string;

    constructor(private container: ViewContainerRef, private resolver: ComponentFactoryResolver) {
    }

    ngOnInit(): void {
        this.subscribeToGridResizeEvent();
        this.subscribeToItemResizeEvent();
    }

    subscribeToGridResizeEvent() {
        this.onGridResize.subscribe((periodToResize) => {
            clearTimeout(this.gridResizeTimer);
            if (this.dynamicComponentRef) {
                this.gridResizeTimer = setTimeout(() => {
                        this.dynamicComponentRef.instance.reflow();
                    }
                    , periodToResize);
            }
        });
    }

    subscribeToItemResizeEvent() {
        this.onItemResize.subscribe(item => {
            if (item === this.customGridsterComponent) {
                clearTimeout(this.itemResizeTimer);
                if (this.dynamicComponentRef) {
                    this.itemResizeTimer = setTimeout(() => {
                            this.dynamicComponentRef.instance.reflow();
                        }
                        , 500);
                }
            }
        });
    }

    ngOnChanges() {
        let key = this.customGridsterComponent.key;
        if (this.dynamicComponentRef) {
            this.dynamicComponentRef.destroy();
            this.removeComponentKey();
        }
        if (this.widgetsMap.has(key)) {
            let component: any = this.widgetsMap.get(key).component;
            if (component) {
                let loaded: boolean = this.usedWidgets.indexOf(key)>-1;
                this.usedWidgets.push(key);
                this.currentWidget = key;
                this.createComponent(component, key, loaded, this.customGridsterComponent);
            }
        }
    }

    createComponent(component: any, key: string, loaded: boolean, data?: any) {
        this.dynamicComponentRef = this.container.createComponent(this.resolver.resolveComponentFactory<any>(component));
        this.dynamicComponentRef.instance.widget = key;
        this.dynamicComponentRef.instance.chartConfig = this.widgetsMap.get(key).chartConfig;
        if(key == "Custom Widget"){
            this.passCustomWidgetDependencies(data);
        }
        const customWidgetHasNoConfiguration = (this.dynamicComponentRef.instance.extraConfig != undefined)?this.dynamicComponentRef.instance.extraConfig.chartsDefinition.length == 0:false;
        if(!((key == "Custom Widget") && customWidgetHasNoConfiguration)){
            !loaded ? this.initializer(key) : noop();
        }
        setTimeout(() => this.dynamicComponentRef.instance.reflow(), 500);
    }

    private passCustomWidgetDependencies(data: any) {
        this.dynamicComponentRef.instance.onDataChange.subscribe(res => this.onDataChange.emit(res));
        if (data.extraConfig != undefined) {
            this.dynamicComponentRef.instance.getInitResult(data.extraConfig);
        }
    }

    removeComponentKey() {
        let index = this.usedWidgets.findIndex(key => key === this.currentWidget);
        this.usedWidgets.splice(index, 1);
    }

    ngOnDestroy(): void {
        if (this.dynamicComponentRef) {
            this.dynamicComponentRef.destroy();
            this.removeComponentKey();
        }
    }
}
