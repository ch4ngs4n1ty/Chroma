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
  /** CSV UI model for editing target audience list */
  targetCsv: string = '';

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
      .subscribe(s => {
        this.subscription = s;
        // Initialize CSV helper for targets
        this.targetCsv = (s?.target || []).join(', ');
      });
  }

  // go back in history
  goBack(): void {
    this.location.back();
  }

  // save updated subscription data
  save(): void {
    if (this.subscription) {
      // Normalize fields before saving
      // 1) target list from CSV
      const csv = (this.targetCsv || '').split(',')
        .map(x => x.trim())
        .filter(x => x.length > 0);
      this.subscription.target = csv;

      // 2) numeric coercion for prices
      const asNum = (v: any) => {
        const n = Number(v);
        return Number.isFinite(n) ? n : 0;
      };
      (this.subscription as any).monthly_price_usd = asNum((this.subscription as any).monthly_price_usd);
      (this.subscription as any).subsidized_price_usd = asNum((this.subscription as any).subsidized_price_usd);

      this.subscriptionService.updateSubscription(this.subscription)
        .subscribe(() => this.goBack());
    }
  }
}
