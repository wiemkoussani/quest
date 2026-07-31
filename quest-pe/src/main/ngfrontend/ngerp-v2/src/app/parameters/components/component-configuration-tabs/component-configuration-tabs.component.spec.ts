import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ComponentConfigurationTabsComponent } from './component-configuration-tabs.component';

describe('ComponentConfigurationTabsComponent', () => {
  let component: ComponentConfigurationTabsComponent;
  let fixture: ComponentFixture<ComponentConfigurationTabsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ComponentConfigurationTabsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ComponentConfigurationTabsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
