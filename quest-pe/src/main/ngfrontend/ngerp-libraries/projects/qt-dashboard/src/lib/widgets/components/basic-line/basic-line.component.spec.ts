import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { BasicLineComponent } from './basic-line.component';

describe('BasicLineComponent', () => {
  let component: BasicLineComponent;
  let fixture: ComponentFixture<BasicLineComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
    declarations: [BasicLineComponent],
    teardown: { destroyAfterEach: false }
})
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BasicLineComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
