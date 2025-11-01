// Core Angular imports
import { Component, OnInit } from '@angular/core';
import { RouterOutlet, RouterLink, Router } from '@angular/router';
import { ProgressService } from './services/progress.service';


// Import app components (so they can be used in the root template if needed)
import { SubscriptionsComponent } from './subscriptions_component/subscriptions/subscriptions.component';
import { MessagesComponent } from './messages/messages.component';
import { SubscriptionDetailComponent } from './subscriptions_component/subscriptions-detail/subscriptions-detail.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { SubscriptionSearchComponent } from './subscriptions_component/subscriptions-search/subscriptions-search.component';
import { HomepageComponent } from './homepage/homepage.component';

import { NeedsComponent } from './needs_components/needs/needs.component';
import { NeedsSearchComponent } from './needs_components/needs-search/needs-search.component';
import { NeedsDetailComponent } from './needs_components/needs-detail/needs-detail.component';
import { BundlesComponent } from './bundles_components/bundles/bundles.component';
import { BundlesDetailComponent } from './bundles_components/bundles-detail/bundles-detail.component';


@Component({
  selector: 'app-root', // root HTML tag → <app-root></app-root>
  standalone: true,     // allows this root component to work without NgModule
  imports: [
    RouterOutlet,         // allows <router-outlet> in template
    RouterLink,           // enables routerLink in template
    SubscriptionsComponent,
    MessagesComponent,
    SubscriptionDetailComponent,
    DashboardComponent,
    SubscriptionSearchComponent,
    HomepageComponent,
    NeedsComponent,
    NeedsSearchComponent,
    NeedsDetailComponent,
    BundlesComponent,
    BundlesDetailComponent
  ],
  templateUrl: './app.component.html',  // external HTML template
  styleUrls: ['./app.component.css']    // external CSS styles
})
export class AppComponent implements OnInit {
  // title property → can be displayed in the template
  title = 'Chroma';

  constructor(private progress: ProgressService, private router: Router) {} //constructor for data persistence

  ngOnInit() {
    const url = this.progress.getLastRoute();
    if(url && (this.router.url === '/' || this.router.url === '/home')) {
      this.router.navigateByUrl(url);
    }
  }
}
