import {Component, Input, OnInit} from '@angular/core';
import {DashboardLayoutTemplate} from '../../../models/dashboard-layout-template';

@Component({
    selector: 'qt-dashboard-layout-template-view',
    templateUrl: './dashboard-layout-template-view.component.html',
    // styleUrls: ['./dashboard-layout-template-view.component.css']
})

export class DashboardLayoutTemplateViewComponent implements OnInit {

    @Input() dashboardTemplate: DashboardLayoutTemplate;
    public cols;

    constructor() {
    }

    ngOnInit() {
        const minY = this.dashboardTemplate.customGridsterItems[0].y;
        let cols = 0;
        this.dashboardTemplate.customGridsterItems.forEach(elt => {
            if (elt.y === minY) {
                cols += elt.cols;
            }
        });
        this.cols = cols;
    }

}
