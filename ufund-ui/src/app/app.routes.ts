// Angular route type
import { Routes } from '@angular/router';

// Import the components we want to connect to routes
import { DashboardComponent } from './dashboard/dashboard.component';
import { SubscriptionsComponent } from './subscriptions/subscriptions.component';
import { SubscriptionDetailComponent } from './subscriptions-detail/subscriptions-detail.component';
import { HomepageComponent } from './homepage/homepage.component';

// Define all the application routes
export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' }, // default redirect -> /home
  { path: 'dashboard', component: DashboardComponent }, // /dashboard -> DashboardComponent
  { path: 'subscriptions', component: SubscriptionsComponent }, // /subscriptions -> SubscriptionsComponent
  { path: 'detail/:id', component: SubscriptionDetailComponent }, // /detail/123 -> SubscriptionDetailComponent
  { path: 'home', component: HomepageComponent }, // /home -> HomepageComponent
];
