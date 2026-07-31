import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DealDetailsHeaderComponent } from './deal-details-header.component';

describe('DealDetailsHeaderComponent', () => {
  let component: DealDetailsHeaderComponent;
  let fixture: ComponentFixture<DealDetailsHeaderComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DealDetailsHeaderComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DealDetailsHeaderComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
