import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OverviewFieldsComponent } from './overview-fields.component';

describe('OverviewFieldsComponent', () => {
  let component: OverviewFieldsComponent;
  let fixture: ComponentFixture<OverviewFieldsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [OverviewFieldsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OverviewFieldsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
