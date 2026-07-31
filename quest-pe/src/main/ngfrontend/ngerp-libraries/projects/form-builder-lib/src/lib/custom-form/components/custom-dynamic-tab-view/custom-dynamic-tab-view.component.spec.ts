import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CustomDynamicTabViewComponent } from './custom-dynamic-tab-view.component';

describe('CustomDynamicTabViewComponent', () => {
  let component: CustomDynamicTabViewComponent;
  let fixture: ComponentFixture<CustomDynamicTabViewComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CustomDynamicTabViewComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CustomDynamicTabViewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
