import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SubscriptionDetailComponent } from './subscriptions-detail.component';

describe('HeroDetailComponent', () => {
  let component: SubscriptionDetailComponent;
  let fixture: ComponentFixture<SubscriptionDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubscriptionDetailComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(SubscriptionDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
