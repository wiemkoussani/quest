import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { ActiveInvestorComponent } from './core/active-investor/active-investor.component';
import { HomeComponent } from './core/home/home.component';
const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: HomeComponent },
  { path: 'activeInvestor', component: ActiveInvestorComponent },
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
