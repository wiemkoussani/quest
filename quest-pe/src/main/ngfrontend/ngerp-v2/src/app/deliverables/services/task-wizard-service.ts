import { BaseHttpService } from '../../utils/services/base-http.service';
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class TaskWizardService extends BaseHttpService {
  constructor(private http: HttpClient) {
    super('');
  }

  public static manageTemplateAutoSelectLabel(task, steps, active) {
    if (task.templateSelectionStrategy == 'Manually') {
      if (steps[active + 1].label.includes('(Auto-Select)')) {
        steps[active + 1].label = 'Templates';
      }
    } else if (task.templateSelectionStrategy == 'AutoSelect') {
      if (!steps[active + 1].label.includes('(Auto-Select)')) {
        steps[active + 1].label += `\n(Auto-Select)`;
      }
    }
  }
}
