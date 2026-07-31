import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HeldHistoriesComponent } from './held-histories.component';

describe('HeldHistoriesComponent', () => {
  let component: HeldHistoriesComponent;
  let fixture: ComponentFixture<HeldHistoriesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [HeldHistoriesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(HeldHistoriesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
