import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessValidateArtifactTaskComponent } from './process-validate-artifact-task.component';

describe('ProcessValidateArtifactTaskComponent', () => {
  let component: ProcessValidateArtifactTaskComponent;
  let fixture: ComponentFixture<ProcessValidateArtifactTaskComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessValidateArtifactTaskComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessValidateArtifactTaskComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
