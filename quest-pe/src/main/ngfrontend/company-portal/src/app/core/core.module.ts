import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HomeComponent } from './components/home/home.component';
import { LoadingBarHttpClientModule } from '@ngx-loading-bar/http-client';
import { MenuModule } from 'primeng/menu';
import { MenubarModule } from 'primeng/menubar';
import { ButtonModule } from 'primeng/button';
import { SelectButtonModule } from 'primeng/selectbutton';
import { CarouselModule } from 'primeng/carousel';
import { ToastModule } from 'primeng/toast';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { TooltipModule } from 'primeng/tooltip';
import { TranslateModule } from '@ngx-translate/core';
import { TextLimitPipeModule } from '../utils/pipes/text-limit.pipe';
import { WindowModule } from 'window-lib';

@NgModule({
  imports: [
    BrowserModule,
    BrowserAnimationsModule,
    FormsModule,
    CommonModule,
    LoadingBarHttpClientModule,
    MenuModule,
    MenubarModule,
    ButtonModule,
    SelectButtonModule,
    CarouselModule,
    CommonModule,
    MenubarModule,
    ToastModule,
    ButtonModule,
    CommonModule,
    OverlayPanelModule,
    TooltipModule,
    TranslateModule,
    TextLimitPipeModule,
    WindowModule,
  ],
  declarations: [HomeComponent],
  exports: [HomeComponent],
})
export class CoreModule {}
