import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessTasksNotificationsComponent } from './process-tasks-notifications.component';

describe('ProcessTasksNotificationsComponent', () => {
  let component: ProcessTasksNotificationsComponent;
  let fixture: ComponentFixture<ProcessTasksNotificationsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessTasksNotificationsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessTasksNotificationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
