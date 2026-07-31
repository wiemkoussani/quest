import { NgModule } from '@angular/core';

import { LoginComponent } from './login/login.component';
import { ProfileComponent } from './profile/profile.component';
import { ActiveInvestorComponent } from './active-investor/active-investor.component';
import { ActiveInvestorSelectionComponent } from './active-investor-selection/active-investor-selection.component';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { SelectButtonModule } from 'primeng/selectbutton';
import { RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RealTimeChatModule } from 'chat-lib';

@NgModule({
  imports: [
    RealTimeChatModule,
    CommonModule,
    FormsModule,
    RouterModule,
    AutoCompleteModule,
    DropdownModule,
    ButtonModule,
    InputTextModule,
    SelectButtonModule,
  ],
  declarations: [LoginComponent, ProfileComponent, ActiveInvestorComponent, ActiveInvestorSelectionComponent],
  // entryComponents: [LoginComponent, ProfileComponent, ActiveInvestorComponent, ActiveInvestorSelectionComponent],
})
export class CoreModule {}
