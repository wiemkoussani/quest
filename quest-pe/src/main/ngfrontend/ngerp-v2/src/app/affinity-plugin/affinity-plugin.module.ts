import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AddTrackedListComponent } from './components/add-tracked-list/add-tracked-list.component';
import { TrackedListsComponent } from './components/tracked-lists/tracked-lists.component';
import { SearchDirectiveModule, InputValidationDirectiveModule } from 'utils-lib';
import { TableModule } from 'primeng/table';
import { FormsModule } from '@angular/forms';
import { ToastModule } from 'primeng/toast';
import { AffinityProfileComponent } from './components/affinity-profile/affinity-profile.component';
import { AffinityTaskComponent } from './components/affinity-task/affinity-task.component';
import { AddAffinityUserComponent } from './components/add-affinity-user/add-affinity-user.component';
import { AffinityUserListComponent } from './components/affinity-user-list/affinity-user-list.component';
import { ButtonModule } from 'primeng/button';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { PanelModule } from 'primeng/panel';
import { TabViewModule } from 'primeng/tabview';

@NgModule({
  imports: [
    CommonModule,
    SearchDirectiveModule,
    TableModule,
    FormsModule,
    AutoCompleteModule,
    ButtonModule,
    ToastModule,
    InputValidationDirectiveModule,
    PanelModule,
    TabViewModule,
  ],
  declarations: [
    AddTrackedListComponent,
    TrackedListsComponent,
    AffinityProfileComponent,
    AffinityTaskComponent,
    AffinityUserListComponent,
    AddAffinityUserComponent,
  ],
  exports: [AffinityUserListComponent],
  // entryComponents: [
  //   AddTrackedListComponent,
  //   TrackedListsComponent,
  //   AffinityProfileComponent,
  //   AffinityTaskComponent,
  //   AffinityUserListComponent,
  //   AddAffinityUserComponent,
  // ],
})
export class AffinityPluginModule {}
