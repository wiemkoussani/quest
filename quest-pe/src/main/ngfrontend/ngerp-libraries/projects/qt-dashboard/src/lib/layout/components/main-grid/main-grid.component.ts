import {Component, EventEmitter, Input, OnInit} from '@angular/core';
import {CustomGridsterComponent} from '../../../models/custom-gridster-component';
import {GridsterConfig, GridsterItem} from 'angular-gridster2';
import {GridsterConfigService} from '../../../services/gridster-config.service';

@Component({
    selector: 'main-grid',
    templateUrl: './main-grid.component.html',
    // styleUrls: ['./main-grid.component.css']
})
export class MainGridComponent implements OnInit {

    @Input() reportingType: number;
    @Input() customGridsterComponents: CustomGridsterComponent[];
    @Input() usedWidgets;
    @Input() widgetsMap;
    @Input() initializer;

    draggedWidget: any;
    gridsterOptions: GridsterConfig;
    gridResizeEvent: EventEmitter<any> = new EventEmitter();
    itemResizeEvent: EventEmitter<any> = new EventEmitter();

    constructor(private gridsterConfigService: GridsterConfigService) {
        this.gridsterOptions = this.gridsterConfigService.gridsterLayoutOptions;
    }

    ngOnInit() {
        this.gridsterOptions.gridSizeChangedCallback = this.gridSizeChanged.bind(this);
        this.gridsterOptions.resizable.stop = this.itemResizeEventStop.bind(this);
    }

    gridSizeChanged() {
        this.gridResizeEvent.emit(1000);
    }

    itemResizeEventStop(item: GridsterItem) {
        this.itemResizeEvent.emit(item);
    }

    reflow() {
        this.gridsterOptions.api.resize();
        this.gridResizeEvent.emit(500);
    }

    dropGridsterItemContent(i: number) {
        this.customGridsterComponents[i].key = this.draggedWidget;
        this.customGridsterComponents[i] = {...this.customGridsterComponents[i]};
    }

    showUpdateInputBtn(i): boolean {
        const componentKey = this.customGridsterComponents[i].key;
        return componentKey && this.widgetsMap.get(componentKey).hasInitData;
    }

    removeItem(index: number) {
        this.customGridsterComponents.splice(index, 1);
    }

    clearCell(index: number) {
        this.customGridsterComponents[index].key = undefined;
        this.customGridsterComponents[index].initData = undefined;
        this.customGridsterComponents[index] = {...this.customGridsterComponents[index]};
    }

    addGridsterItem(): void {
        this.customGridsterComponents.push({
            cols: 1,
            rows: 1,
            x: 0,
            y: 0,
            id: undefined,
            key: undefined,
            initData: undefined
        });
    }

    clearAll() {
        this.customGridsterComponents = [];
    }

    onDataChangeHandler($event, i) {
        this.customGridsterComponents[i].data = $event;
    }
}
