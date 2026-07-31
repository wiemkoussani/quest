import { ParametersService } from '../services/parameters.service';
import { TableColumnInitializerService } from '../../table/services/table-column-initializer.service';
import { CONFIG } from 'src/environments/config';
import { TranslateService } from '@ngx-translate/core';
import { QuestConfigService } from '../services/quest-config.service';
import { CssService } from '../services/css.service';
import { ActivatedRoute } from '@angular/router';

export function initializeConfiguration(parametersService: ParametersService) {
  return () =>
    new Promise<void>((resolve, reject) => {
      parametersService.setUserConfiguration().then(() => {
        resolve();
      });
    });
}

export function initializeApp(
  configService: QuestConfigService,
  translateService: TranslateService,
  tableColumnInitializerService: TableColumnInitializerService,
) {
  return async () => {
    const newConfigPromise = await configService.loadNewComponentsConfig(CONFIG['client']);
    const newCalculationConfigPromise = await configService.loadNewCalculationModesConfig(CONFIG['client']);
    configService.updateBackendConfig();
    let lang;
    if (localStorage.getItem('lang') == null) {
      lang = 'en';
    } else {
      lang = localStorage.getItem('lang');
    }
    translateService.setTranslation('en', configService.englishData);
    translateService.setTranslation('fr', configService.frenchData);
    translateService.setDefaultLang(lang);
    await tableColumnInitializerService.initAllTableColumns();

    return Promise.all([newConfigPromise, newCalculationConfigPromise]);
  };
}

export function initializeCssConfig(cssService: CssService, route: ActivatedRoute) {
  let client: string = CONFIG['client'];

  return () => {
    // Essayer d'extraire client param depuis le hash (routing n'est pas encore ajoutée ici )
    const hash = window.location.hash;
    if (hash.includes('?')) {
      const queryString = hash.split('?')[1];
      const params = new URLSearchParams(queryString);
      if (params.get('client')) {
        client = params.get('client')!;
      }
    }
    return cssService
      .fetchCssValuesFromCouchDB(client)
      .then((data) => {
        // Use the fetched data as needed
        cssService.setCssValues(data); // Move this line inside the .then() block
        console.log(data);
      })
      .catch((error) => {
        console.error('Error fetching data:', error);
      });
  };
}
