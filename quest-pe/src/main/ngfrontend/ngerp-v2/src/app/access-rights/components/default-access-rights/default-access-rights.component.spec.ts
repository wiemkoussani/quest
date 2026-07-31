import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DefaultAccessRightsComponent } from './default-access-rights.component';

describe('DefaultAccessRightsComponent', () => {
  let component: DefaultAccessRightsComponent;
  let fixture: ComponentFixture<DefaultAccessRightsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DefaultAccessRightsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DefaultAccessRightsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
