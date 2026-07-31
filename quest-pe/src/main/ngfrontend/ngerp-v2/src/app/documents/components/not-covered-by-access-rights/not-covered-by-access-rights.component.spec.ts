import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NotCoveredByAccessRightsComponent } from './not-covered-by-access-rights.component';

describe('NotCoveredByAccessRightsComponent', () => {
  let component: NotCoveredByAccessRightsComponent;
  let fixture: ComponentFixture<NotCoveredByAccessRightsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [NotCoveredByAccessRightsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(NotCoveredByAccessRightsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
