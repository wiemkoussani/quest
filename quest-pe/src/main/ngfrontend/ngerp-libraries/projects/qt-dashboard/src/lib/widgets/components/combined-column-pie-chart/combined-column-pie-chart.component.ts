import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {ColumnChartDrilldownComponent} from '../column-chart-drilldown/column-chart-drilldown.component';
import {PieChartDrillDownComponent} from '../pie-chart-drilldown/pie-chart-drill-down.component';
import {ChartConfiguration} from '../../../models/chart-configuration';

@Component({
    selector: 'combined-bar-pie-chart',
    templateUrl: './combined-column-pie-chart.component.html',
    styleUrls: ['./combined-column-pie-chart.component.css']
})

export class CombinedColumnPieChartComponent implements OnInit {

    @Input() dataSource: any;
    @Input() isLoading: boolean;
    @Input() isLoading$: any;
    @Input() chartConfig: ChartConfiguration;

    @ViewChild('barChartDrilldownComponent', { static: true }) barChartDrilldownComponent: ColumnChartDrilldownComponent;
    @ViewChild('pieChartDrilldownComponent', { static: true }) pieChartDrilldownComponent: PieChartDrillDownComponent;

    emptyDataSet: boolean = false;
    views: any[] = [
        {label: 'Percentage', value: false},
        {label: 'Amount', value: true},
    ];
    amount: boolean = false;

    constructor() {
    }

    ngOnInit(): void {
    }

    reflow() {
        this.barChartDrilldownComponent.reflow();
        this.pieChartDrilldownComponent.reflow();
    }

    drillUp() {
        this.barChartDrilldownComponent.drillUp();
        this.pieChartDrilldownComponent.drillUp();
    }
}
