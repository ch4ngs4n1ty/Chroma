// Angular route type
import { Routes } from '@angular/router';

// Existing components
import { DashboardComponent } from './dashboard/dashboard.component';
import { SubscriptionsComponent } from './subscriptions/subscriptions.component';
import { SubscriptionDetailComponent } from './subscriptions-detail/subscriptions-detail.component';
import { HomepageComponent } from './homepage/homepage.component';
import { NeedsComponent } from './needs/needs.component';
import { NeedsDetailComponent } from './needs-detail/needs-detail.component';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },

  { path: 'home', component: HomepageComponent },
  { path: 'dashboard', component: DashboardComponent },

  // Subscriptions
  { path: 'subscriptions', component: SubscriptionsComponent },
  { path: 'detail/:id', component: SubscriptionDetailComponent },

  // Needs
  { path: 'needs', component: NeedsComponent },
  { path: 'need/:id', component: NeedsDetailComponent },

  // Optional: simple 404 fallback
  { path: '**', redirectTo: 'home' },
];
