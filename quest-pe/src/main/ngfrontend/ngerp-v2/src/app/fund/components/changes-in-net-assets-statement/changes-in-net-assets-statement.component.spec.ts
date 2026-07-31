import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ChangesInNetAssetsStatementComponent } from './changes-in-net-assets-statement.component';

describe('ChangesInNetAssetsStatementComponent', () => {
  let component: ChangesInNetAssetsStatementComponent;
  let fixture: ComponentFixture<ChangesInNetAssetsStatementComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ChangesInNetAssetsStatementComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ChangesInNetAssetsStatementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
