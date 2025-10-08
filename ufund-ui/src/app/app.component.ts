// Core Angular imports
import { Component, OnInit } from '@angular/core';
import { RouterOutlet, RouterLink, Router } from '@angular/router';
import { ProgressService } from './progress.service';


// Import app components (so they can be used in the root template if needed)
import { SubscriptionsComponent } from './subscriptions/subscriptions.component';
import { MessagesComponent } from './messages/messages.component';
import { SubscriptionDetailComponent } from './subscriptions-detail/subscriptions-detail.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { SubscriptionSearchComponent } from './subscriptions-search/subscriptions-search.component';
import { HomepageComponent } from './homepage/homepage.component';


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
    HomepageComponent
  ],
  templateUrl: './app.component.html',  // external HTML template
  styleUrls: ['./app.component.css']    // external CSS styles
})
export class AppComponent {
  // title property → can be displayed in the template
  title = 'Chroma';

  constructor(private progress: ProgressService, private router: Router) {} //constructor for data persistence

  ngOnInit() {
    const snapshot = this.progress.load();
    if(snapshot?.lastUrl) { //avoiding infinite loop
      if(this.router.url === '/' || this.router.url ==='/home') {
        this.router.navigateByUrl(snapshot?.lastUrl);
      }
    }
  }
}
