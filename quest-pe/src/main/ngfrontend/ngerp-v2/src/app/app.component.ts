import { Component, OnInit, ViewChild } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { CONFIG } from 'src/environments/config';
import { Title } from '@angular/platform-browser';
import { IgxSpreadsheetComponent } from 'igniteui-angular-spreadsheet';
import { PrimeNGConfig } from 'primeng/api';
import * as momenttz from 'moment-timezone';
import {FeatureToggleService} from "./utils/services/feature-toggle.service";

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css'],
})
export class AppComponent implements OnInit {
  title = 'app';

  constructor(private primengConfig: PrimeNGConfig, private translate: TranslateService, private titleService: Title,private featureToggleService: FeatureToggleService) {
    featureToggleService.loadAiVisibilityFlag();
    momenttz.tz.setDefault('UTC');
    // let lang;
    // if (localStorage.getItem('lang') == null){
    //     lang= 'en';
    // }else{
    //     lang = localStorage.getItem('lang');
    // }
    // console.log(CONFIG['client']+"_"+lang);

    // translate.use(CONFIG['client']+"_"+lang);
    translate.get('WINDOW.TITLE').subscribe((title) => {
      this.titleService.setTitle(title);
    });
  }

  ngOnInit(): void {
    this.primengConfig.ripple = true;
  }
}
