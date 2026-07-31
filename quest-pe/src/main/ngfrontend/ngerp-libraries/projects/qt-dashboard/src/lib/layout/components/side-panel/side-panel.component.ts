import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {CustomGridsterItem} from '../../../models/custom-gridster';

@Component({
    selector: 'side-panel',
    templateUrl: './side-panel.component.html',
    // styleUrls: ['./side-panel.component.css']
})
export class SidePanelComponent implements OnInit {


    @Input() widgetDisplayNames: string[] = [];

    @Output() draggedWidget = new EventEmitter<any>();
    @Output() applyLayoutTemplate = new EventEmitter<any>();

    dashboardLayoutTemplates: any[] = [];

    constructor() {
    }

    ngOnInit() {
        this.getDashboardLayoutTemplates();
    }

    public dragStart(event, element: string) {
        this.draggedWidget.emit(element);
    }

    public dragEnd() {
        this.draggedWidget.emit(null);
    }

    public applyTemplate(customGridsterItems : CustomGridsterItem[]) {
        let customGridsterComponents = [];
        customGridsterItems.forEach(elt => {
            customGridsterComponents.push({
                cols: elt.cols,
                rows: elt.rows,
                x: elt.x,
                y: elt.y,
                id: undefined,
                key: undefined,
                initData: undefined
            });
        });
        this.applyLayoutTemplate.emit(customGridsterComponents);
    }

    getDashboardLayoutTemplates() {
        // this.dashboardLayoutTemplateService.getDashboardLayoutTemplates().subscribe(res => this.dashboardLayoutTemplates = res);
        this.dashboardLayoutTemplates = [
            {
                'id': 1,
                'customGridsterItems': [
                    {
                        'id': 2,
                        'x': 0,
                        'y': 0,
                        'rows': 2,
                        'cols': 2
                    },
                    {
                        'id': 3,
                        'x': 2,
                        'y': 0,
                        'rows': 2,
                        'cols': 2
                    },
                    {
                        'id': 4,
                        'x': 0,
                        'y': 1,
                        'rows': 2,
                        'cols': 2
                    },
                    {
                        'id': 5,
                        'x': 2,
                        'y': 1,
                        'rows': 2,
                        'cols': 2
                    }
                ]
            },
            {
                'id': 6,
                'customGridsterItems': [
                    {
                        'id': 7,
                        'x': 0,
                        'y': 0,
                        'rows': 1,
                        'cols': 3
                    },
                    {
                        'id': 8,
                        'x': 3,
                        'y': 0,
                        'rows': 1,
                        'cols': 1
                    },
                    {
                        'id': 9,
                        'x': 0,
                        'y': 1,
                        'rows': 2,
                        'cols': 4
                    },
                    {
                        'id': 10,
                        'x': 0,
                        'y': 2,
                        'rows': 2,
                        'cols': 4
                    }
                ]
            },
            {
                'id': 11,
                'customGridsterItems': [
                    {
                        'id': 12,
                        'x': 0,
                        'y': 0,
                        'rows': 2,
                        'cols': 3
                    },
                    {
                        'id': 13,
                        'x': 3,
                        'y': 0,
                        'rows': 1,
                        'cols': 4
                    },
                    {
                        'id': 14,
                        'x': 3,
                        'y': 1,
                        'rows': 3,
                        'cols': 4
                    },
                    {
                        'id': 15,
                        'x': 0,
                        'y': 2,
                        'rows': 2,
                        'cols': 3
                    }
                ]
            },
            {
                'id': 16,
                'customGridsterItems': [
                    {
                        'id': 17,
                        'x': 0,
                        'y': 0,
                        'rows': 1,
                        'cols': 3
                    },
                    {
                        'id': 18,
                        'x': 3,
                        'y': 0,
                        'rows': 1,
                        'cols': 1
                    },
                    {
                        'id': 19,
                        'x': 0,
                        'y': 1,
                        'rows': 2,
                        'cols': 2
                    },
                    {
                        'id': 20,
                        'x': 2,
                        'y': 1,
                        'rows': 2,
                        'cols': 2
                    }
                ]
            }
        ];
    }
}
