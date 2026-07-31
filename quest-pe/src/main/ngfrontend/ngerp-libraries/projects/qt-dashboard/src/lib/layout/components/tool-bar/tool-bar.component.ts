import {Component, EventEmitter, OnInit, Output} from '@angular/core';

@Component({
    selector: 'tool-bar',
    templateUrl: './tool-bar.component.html',
    styleUrls: ['./tool-bar.component.css']
})
export class ToolBarComponent implements OnInit {

    @Output() display = new EventEmitter<boolean>();
    @Output() saveDashboard = new EventEmitter<string>();
    @Output() addWidget = new EventEmitter<string>();
    @Output() clearAll = new EventEmitter();

    dashboardName: string = '';

    constructor() {
    }

    ngOnInit() {
    }
}
