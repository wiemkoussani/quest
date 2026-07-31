import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OverviewFieldsUtilComponent } from './overview-fields-util.component';

describe('OverviewFieldsUtilComponent', () => {
  let component: OverviewFieldsUtilComponent;
  let fixture: ComponentFixture<OverviewFieldsUtilComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [OverviewFieldsUtilComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OverviewFieldsUtilComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
