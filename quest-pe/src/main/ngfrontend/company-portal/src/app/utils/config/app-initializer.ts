import { TranslateService } from '@ngx-translate/core';
import { QuestConfigService } from '../services/quest-config.service';
import { CONFIG } from '../../../environments/config';

export function initializeApp(configService: QuestConfigService, translateService: TranslateService) {
  return async () => {
    const newConfigPromise = await configService.loadNewComponentsConfig(CONFIG['client']);
    const newCalculationConfigPromise = await configService.loadNewCalculationModesConfig(CONFIG['client']);
    configService.updateBackendConfig();
    let lang;
    if (localStorage.getItem('lang') == null) {
      lang = 'fr';
    } else {
      lang = localStorage.getItem('lang');
    }
    translateService.setTranslation('en', configService.englishData);
    translateService.setTranslation('fr', configService.frenchData);
    translateService.setDefaultLang(lang);

    return Promise.all([newConfigPromise, newCalculationConfigPromise]);
  };
}
