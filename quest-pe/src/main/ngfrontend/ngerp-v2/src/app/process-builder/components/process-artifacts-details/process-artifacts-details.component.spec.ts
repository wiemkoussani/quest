import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessArtifactsDetailsComponent } from './process-artifacts-details.component';

describe('ProcessArtifactsDetailsComponent', () => {
  let component: ProcessArtifactsDetailsComponent;
  let fixture: ComponentFixture<ProcessArtifactsDetailsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessArtifactsDetailsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessArtifactsDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
