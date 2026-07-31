import { Observable } from 'rxjs';

export interface TasksServiceInterface {
  setUpdateTaskActive(taskId: number): Observable<any>;
}
