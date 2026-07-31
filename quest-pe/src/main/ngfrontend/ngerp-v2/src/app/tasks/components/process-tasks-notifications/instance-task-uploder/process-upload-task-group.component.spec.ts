import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessUploadTaskGroupComponent } from './process-upload-task-group.component';

describe('ProcessUploadTaskGroupComponent', () => {
  let component: ProcessUploadTaskGroupComponent;
  let fixture: ComponentFixture<ProcessUploadTaskGroupComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessUploadTaskGroupComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessUploadTaskGroupComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
