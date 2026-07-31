import { NgModule } from '@angular/core';
import { CommonModule, NgOptimizedImage } from '@angular/common';
import { UserRoleComponent } from './components/user-role/user-role.component';
import {
  FeatureToggleDirectiveModule,
  FroalaDirectiveModule,
  GlobalSearchModule,
  ImageCropResizeModule,
  InputValidationDirectiveModule,
  MultipleValuesGridColumnDirectiveModule,
  SearchDirectiveModule,
  TableFilterDirectiveModule,
  UploadFileModule,
  QuestTableModule,
  TextLimitPipeModule,
} from 'utils-lib';
import { RolesService } from './services/roles.services';
import { CompanyportalmanagementComponent } from './components/company-portal-management/company-portal-management.component';
import { InvestorportalmanagementComponent } from './components/investor-portal-management/investor-portal-management.component';
import { ProfileComponent } from './components/profile/profile.component';
import { RoleAddEditComponent } from './components/role-add-edit/role-add-edit.component';
import { RolesComponent } from './components/roles/roles.component';
import { UsersComponent } from './components/users/users.component';
import { TableModule } from 'primeng/table';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CheckboxModule } from 'primeng/checkbox';
import { DialogModule } from 'primeng/dialog';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { InputSwitchModule } from 'primeng/inputswitch';
import { FieldsetModule } from 'primeng/fieldset';
import { ButtonModule } from 'primeng/button';
import { ToastModule } from 'primeng/toast';
import { UserAddEditComponent } from './components/user-add-edit/user-add-edit.component';
import { InvestorPrtalManagementAddEditComponent } from './components/investor-prtal-management-add-edit/investor-prtal-management-add-edit.component';
import { OtherTeamComponent } from './components/other-team/other-team.component';
import { AddOtherTeamComponent } from './components/add-other-team/add-other-team.component';
import { FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { CompanyPortalManagementAddEditComponent } from './components/company-portal-management-add-edit/company-portal-management-add-edit.component';
import { WhitelistManagementComponent } from './components/whitelist-management/whitelist-management.component';
import { GlobalDeleteDirectiveModule } from '../utils/directives/global-delete.directive';
import { UserLogComponent } from './components/user-log/user-log.component';
import { RoleOverviewComponent } from './components/role-overview/role-overview.component';
import { TabViewModule } from 'primeng/tabview';
import { TooltipModule } from 'primeng/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { CalendarModule } from 'primeng/calendar';
import { StatusPipe } from './status.pipe';
import { MenubarModule } from 'primeng/menubar';
import { UserHistoryComponent } from './components/user-history/user-history.component';
import { UserPortalHistoryComponent } from './components/user-portal-history/user-portal-history.component';
import { LimitToPipeModule } from 'window-lib';
import { DropdownModule } from 'primeng/dropdown';
import { MailModule } from '../mailing/mail.module';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { UserDynamicLinkComponent } from './components/user-dynamic-link/user-dynamic-link.component';
import { UserManagementComponent } from './components/user-profile/user-profile.component';
import { ToggleButtonModule } from 'primeng/togglebutton';
import { InputTextModule } from 'primeng/inputtext';
import { SelectButtonModule } from 'primeng/selectbutton';
import { ActiveSessionsComponent } from './components/active-sessions/active-sessions.component';
import { CardModule } from 'primeng/card';
import { SidebarModule } from 'primeng/sidebar';
import { UtilsModule } from '../utils/utils.module';

@NgModule({
  imports: [
    CommonModule,
    MailModule,
    SearchDirectiveModule,
    TableModule,
    FormsModule,
    CheckboxModule,
    DialogModule,
    TabViewModule,
    AutoCompleteModule,
    InputSwitchModule,
    FieldsetModule,
    ButtonModule,
    ToastModule,
    TranslateModule,
    InputValidationDirectiveModule,
    TableFilterDirectiveModule,
    FroalaDirectiveModule,
    FroalaEditorModule.forRoot(),
    FroalaViewModule.forRoot(),
    GlobalDeleteDirectiveModule,
    QuestTableModule,
    TooltipModule,
    FeatureToggleDirectiveModule,
    CalendarModule,
    MultipleValuesGridColumnDirectiveModule,
    CalendarModule,
    UploadFileModule,
    MenubarModule,
    LimitToPipeModule,
    ImageCropResizeModule,
    GlobalSearchModule,
    DropdownModule,
    OverlayPanelModule,
    ToggleButtonModule,
    InputTextModule,
    SelectButtonModule,
    CardModule,
    TextLimitPipeModule,
    NgOptimizedImage,
    ReactiveFormsModule,
    SidebarModule,
    UtilsModule,
  ],
  declarations: [
    UserRoleComponent,
    CompanyportalmanagementComponent,
    InvestorportalmanagementComponent,
    ProfileComponent,
    RoleAddEditComponent,
    RolesComponent,
    UsersComponent,
    UserAddEditComponent,
    InvestorPrtalManagementAddEditComponent,
    OtherTeamComponent,
    AddOtherTeamComponent,
    CompanyPortalManagementAddEditComponent,
    WhitelistManagementComponent,
    UserLogComponent,
    RoleOverviewComponent,
    StatusPipe,
    UserHistoryComponent,
    UserPortalHistoryComponent,
    UserDynamicLinkComponent,
    UserManagementComponent,
    ActiveSessionsComponent,
  ],
  providers: [RolesService],
  exports: [StatusPipe],
})
export class UserManagementModule {}
