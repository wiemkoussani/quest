import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DynamicLinkDescriptionComponent } from './dynamic-link-description.component';

describe('DynamicLinkDescriptionComponent', () => {
  let component: DynamicLinkDescriptionComponent;
  let fixture: ComponentFixture<DynamicLinkDescriptionComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DynamicLinkDescriptionComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DynamicLinkDescriptionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
