import { CONFIG } from 'src/environments/config';
import { TranslateService } from '@ngx-translate/core';
import { QuestConfigService } from '../services/quest-config.service';
import { CssService } from '../services/css.service';

export function initializeApp(configService: QuestConfigService, translateService: TranslateService) {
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

    return Promise.all([newConfigPromise, newCalculationConfigPromise]);
  };
}
export function initializeCssConfig(cssService: CssService) {
  let clientName = CONFIG['client'];
  console.log(clientName);
  return () => {
    return cssService
      .fetchCssValuesFromCouchDB(clientName)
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
