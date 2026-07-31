import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantPdfReviewComponent } from './grant-pdf-review.component';

describe('GrantPdfReviewComponent', () => {
  let component: GrantPdfReviewComponent;
  let fixture: ComponentFixture<GrantPdfReviewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantPdfReviewComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantPdfReviewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
