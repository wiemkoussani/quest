import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessArtifactsListComponent } from './process-artifacts-list.component';

describe('ProcessArtifactsListComponent', () => {
  let component: ProcessArtifactsListComponent;
  let fixture: ComponentFixture<ProcessArtifactsListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessArtifactsListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessArtifactsListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
