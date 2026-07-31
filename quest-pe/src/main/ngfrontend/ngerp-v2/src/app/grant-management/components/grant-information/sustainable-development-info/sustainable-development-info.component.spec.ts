import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SustainableDevelopmentInfoComponent } from './sustainable-development-info.component';

describe('SustainableDevelopmentInfoComponent', () => {
  let component: SustainableDevelopmentInfoComponent;
  let fixture: ComponentFixture<SustainableDevelopmentInfoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [SustainableDevelopmentInfoComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(SustainableDevelopmentInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
