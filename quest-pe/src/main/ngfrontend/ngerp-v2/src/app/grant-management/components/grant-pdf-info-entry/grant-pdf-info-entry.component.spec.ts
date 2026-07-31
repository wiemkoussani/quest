import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantPdfInfoEntryComponent } from './grant-pdf-info-entry.component';

describe('GrantPdfInfoEntryComponent', () => {
  let component: GrantPdfInfoEntryComponent;
  let fixture: ComponentFixture<GrantPdfInfoEntryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantPdfInfoEntryComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantPdfInfoEntryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
