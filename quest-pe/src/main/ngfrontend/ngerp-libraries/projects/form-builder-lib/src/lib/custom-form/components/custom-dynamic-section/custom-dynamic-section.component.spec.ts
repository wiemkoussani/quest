import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CustomDynamicSectionComponent } from './custom-dynamic-section.component';

describe('CustomDynamicSectionComponent', () => {
  let component: CustomDynamicSectionComponent;
  let fixture: ComponentFixture<CustomDynamicSectionComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CustomDynamicSectionComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CustomDynamicSectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
