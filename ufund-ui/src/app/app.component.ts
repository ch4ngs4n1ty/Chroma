import { Component } from '@angular/core';
import { RouterOutlet, RouterLink } from '@angular/router';
import { SubscriptionsComponent } from './subscriptions/subscriptions.component';
import { MessagesComponent } from './messages/messages.component'
import { SubscriptionDetailComponent } from './subscriptions-detail/subscriptions-detail.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { SubscriptionSearchComponent } from './subscriptions-search/subscriptions-search.component';
import { HomepageComponent } from './homepage/homepage.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, SubscriptionsComponent, MessagesComponent, SubscriptionDetailComponent, DashboardComponent, SubscriptionSearchComponent, HomepageComponent],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  title = 'Chroma';
  
}
