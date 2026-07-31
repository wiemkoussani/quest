import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { IpAddressRestrictionsComponent } from './ip-address-restrictions.component';

describe('IpAddressRestrictionsComponent', () => {
  let component: IpAddressRestrictionsComponent;
  let fixture: ComponentFixture<IpAddressRestrictionsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [IpAddressRestrictionsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(IpAddressRestrictionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
