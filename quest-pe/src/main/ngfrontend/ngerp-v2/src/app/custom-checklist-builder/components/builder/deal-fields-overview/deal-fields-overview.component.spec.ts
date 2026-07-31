import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DealFieldsOverviewComponent } from './deal-fields-overview.component';

describe('DealFieldsOverviewComponent', () => {
  let component: DealFieldsOverviewComponent;
  let fixture: ComponentFixture<DealFieldsOverviewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DealFieldsOverviewComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DealFieldsOverviewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
