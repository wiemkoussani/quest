import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { TaskPreSendingParamsComponent } from './task-pre-sending-params.component';

describe('TaskPreSendingParamsComponent', () => {
  let component: TaskPreSendingParamsComponent;
  let fixture: ComponentFixture<TaskPreSendingParamsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [TaskPreSendingParamsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TaskPreSendingParamsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
