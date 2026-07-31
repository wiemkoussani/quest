import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DeleteConfigurationComponent } from './delete-configuration.component';

describe('DeleteConfigurationComponent', () => {
  let component: DeleteConfigurationComponent;
  let fixture: ComponentFixture<DeleteConfigurationComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DeleteConfigurationComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeleteConfigurationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
