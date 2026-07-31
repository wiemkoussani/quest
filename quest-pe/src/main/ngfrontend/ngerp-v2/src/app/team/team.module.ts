import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TeamComponent } from './components/team/team.component';
import { TeamService } from './services/team.service';
import { GlobalSearchModule, SearchDirectiveModule, TranslatePipeModule } from 'utils-lib';
import { ToastModule } from 'primeng/toast';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { FieldsetModule } from 'primeng/fieldset';
import { ButtonModule } from 'primeng/button';
import { DefaultDealTeamComponent } from './components/default-deal-team/default-deal-team.component';
import { TableModule } from 'primeng/table';
import { TranslateModule } from '@ngx-translate/core';
import { AccordionModule } from 'primeng/accordion';
import { TooltipModule } from 'primeng/tooltip';

import { AddTeamMemberComponent } from './components/add-team-member/add-team-member.component';

@NgModule({
  imports: [
    CommonModule,
    SearchDirectiveModule,
    ToastModule,
    FormsModule,
    ReactiveFormsModule,
    AutoCompleteModule,
    FieldsetModule,
    ButtonModule,
    TableModule,
    TranslateModule,
    AccordionModule,
    TooltipModule,
    GlobalSearchModule,
    TranslatePipeModule,
  ],
  declarations: [TeamComponent, DefaultDealTeamComponent, AddTeamMemberComponent],
  providers: [TeamService],
  // entryComponents: [TeamComponent, DefaultDealTeamComponent],
})
export class TeamModule {}
