import {Component, Input, OnInit} from '@angular/core';

@Component({
    selector: 'top-n-table',
    templateUrl: './top-n-table.component.html',
    styleUrls: ['./top-n-table.component.css']
})
export class TopNTableComponent implements OnInit {

    @Input() dataSource: any[];
    @Input() isLoading: boolean;
    @Input() chartConfig: any;

    cols: any[] = [
        {field: 'name', header: 'Investor', width: '15%'},
        {field: 'amount', header: 'Amount', width: '10%'},
        {field: 'percentage', header: 'Percentage', width: '10%'}];
    rows:any = {label:'5',value:50};
    rowOptions:[{label:'5',value:5},{label:'10',value:10},{label:'15',value:15},{label:'20',value:20}];

    constructor() {
    }

    ngOnInit() {
    }
}
