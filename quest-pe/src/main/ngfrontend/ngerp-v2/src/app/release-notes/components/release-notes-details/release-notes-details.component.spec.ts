import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ReleaseNotesDetailsComponent } from './release-notes-details.component';

describe('ReleaseNotesDetailsComponent', () => {
  let component: ReleaseNotesDetailsComponent;
  let fixture: ComponentFixture<ReleaseNotesDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ReleaseNotesDetailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ReleaseNotesDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
