import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { UploadArtifactComponent } from './upload-artifact.component';

describe('UploadArtifactComponent', () => {
  let component: UploadArtifactComponent;
  let fixture: ComponentFixture<UploadArtifactComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [UploadArtifactComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UploadArtifactComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
