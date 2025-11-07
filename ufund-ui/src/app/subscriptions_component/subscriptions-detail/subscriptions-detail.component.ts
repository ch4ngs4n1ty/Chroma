import { Component } from '@angular/core';
import { Subscription } from '../../models/subscriptions';
import { NgIf, UpperCasePipe, CommonModule, AsyncPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { SubscriptionService } from '../../services/subscriptions.service';
import { Location } from '@angular/common';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-subscription-detail', // HTML tag <app-subscription-detail>
  standalone: true,
  imports: [FormsModule, NgIf, UpperCasePipe, RouterModule, CommonModule, AsyncPipe],
  templateUrl: './subscriptions-detail.component.html',
  styleUrls: ['./subscriptions-detail.component.css']
})
export class SubscriptionDetailComponent {
  subscription: Subscription | undefined; // holds selected subscription details

  /** Role observable for conditional rendering */
  isManager$ = this.auth.isManager$;

  constructor(
    private route: ActivatedRoute,           // gets ID from URL
    private subscriptionService: SubscriptionService, // fetch subscription
    private location: Location,              // go back to previous page
    private auth: AuthService                // authentication and role checking
  ) {}

  ngOnInit(): void {
    this.getSubscription(); // load subscription info
  }

  // fetch a subscription by ID from the route
  getSubscription(): void {
    const id = this.route.snapshot.paramMap.get('id')!;
    this.subscriptionService.getSubscription(id)
      .subscribe(s => (this.subscription = s));
  }

  // go back in history
  goBack(): void {
    this.location.back();
  }

  // save updated subscription data
  save(): void {
    if (this.subscription) {
      this.subscriptionService.updateSubscription(this.subscription)
        .subscribe(() => this.goBack());
    }
  }
}
