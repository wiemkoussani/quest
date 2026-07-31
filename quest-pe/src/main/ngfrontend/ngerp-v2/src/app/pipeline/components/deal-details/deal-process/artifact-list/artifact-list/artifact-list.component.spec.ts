import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ArtifactListComponent } from './artifact-list.component';

describe('ArtifactListComponent', () => {
  let component: ArtifactListComponent;
  let fixture: ComponentFixture<ArtifactListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ArtifactListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ArtifactListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
