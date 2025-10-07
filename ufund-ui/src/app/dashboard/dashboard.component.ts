// Angular imports for core features and common modules
import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Subscription } from '../subscriptions';
import { SubscriptionService } from '../subscriptions.service';
import { RouterModule } from '@angular/router';
import { SubscriptionSearchComponent } from '../subscriptions-search/subscriptions-search.component';

@Component({
  selector: 'app-dashboard', // tag used in HTML
  standalone: true,          // allows this component to be used on its own
  imports: [NgFor, NgIf, RouterModule, CommonModule, SubscriptionSearchComponent],
  templateUrl: './dashboard.component.html',  // HTML file for UI
  styleUrls: ['./dashboard.component.css']    // CSS file for styling
})
export class DashboardComponent implements OnInit {
  subscriptions: Subscription[] = []; // stores list of subscriptions

  // injects SubscriptionService so we can fetch data
  constructor(private subscriptionService: SubscriptionService) {}

  // lifecycle hook - runs when component loads
  ngOnInit(): void {
    this.getSubscriptions(); // load subscriptions on start
  }

  // method to fetch subscriptions from the service
  getSubscriptions(): void {
    this.subscriptionService.getSubscriptions()
      .subscribe(list => (this.subscriptions = list.slice(1, 5))); 
      // take only items 2–5 for the dashboard
  }
}
