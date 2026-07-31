import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantPdfValidationComponent } from './grant-pdf-validation.component';

describe('GrantPdfValidationComponent', () => {
  let component: GrantPdfValidationComponent;
  let fixture: ComponentFixture<GrantPdfValidationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantPdfValidationComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantPdfValidationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
