import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule, TitleCasePipe } from '@angular/common';
import { TasksListComponent } from './components/tasks-list/tasks-list.component';
import { ToastModule } from 'primeng/toast';
import { ButtonModule } from 'primeng/button';
import { TaskValidationComponent } from './components/task-validation/task-validation.component';
import { ScenarioPeriodModule } from '../utils/components/scenario-period/scenario-period.component';
import { TasksHistoryComponent } from './components/tasks-history/tasks-history.component';
import { TaskStatusDetailsComponent } from './components/task-status-details/task-status-details.component';
import { MetricExcelLikeModule } from '../utils/modules/metric-excel-like/metric-excel-like.component';
import { TableModule } from 'primeng/table';
import { TabViewModule } from 'primeng/tabview';
import { PaginatorModule } from 'primeng/paginator';
import { LazyLoadService } from '../utils/services/lazy-load.service';
@NgModule({
    imports: [
        CommonModule,
        FormsModule,
        ToastModule,
        ButtonModule,
        TabViewModule,
        ScenarioPeriodModule,
        TableModule,
        MetricExcelLikeModule,
        CommonModule,
        PaginatorModule,
        CommonModule,
    ],
    providers: [
        {
            provide: 'ModuleLoadServiceInterface',
            useClass: LazyLoadService,
        },
        TitleCasePipe,
    ],
    declarations: [TasksListComponent, TaskValidationComponent, TasksHistoryComponent, TaskStatusDetailsComponent]
})
export class TaskModule {}
