import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { TaskMainInformationComponent } from './task-main-information.component';

describe('TaskMainInformationComponent', () => {
  let component: TaskMainInformationComponent;
  let fixture: ComponentFixture<TaskMainInformationComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [TaskMainInformationComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TaskMainInformationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
