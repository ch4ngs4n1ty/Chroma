// Angular core + router imports
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

// Import app components that will be linked to routes
import { SubscriptionsComponent } from './subscriptions_component/subscriptions/subscriptions.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { SubscriptionDetailComponent } from './subscriptions_component/subscriptions-detail/subscriptions-detail.component';
import { HomepageComponent } from './homepage/homepage.component';

// Define all app routes
const routes: Routes = [
  { path: '', redirectTo: '/homepage', pathMatch: 'full' }, // default redirect -> homepage
  { path: 'dashboard', component: DashboardComponent },      // /dashboard -> Dashboard
  { path: 'detail/:id', component: SubscriptionDetailComponent }, // /detail/:id -> Subscription detail
  { path: 'subscriptions', component: SubscriptionsComponent },   // /subscriptions -> Subscriptions list
  { path: 'home', component: HomepageComponent }             // /home -> Homepage
];

// Module that sets up routing
@NgModule({
  imports: [RouterModule.forRoot(routes)], // configure router at app level
  exports: [RouterModule]                  // make router available everywhere
})
export class AppRoutingModule { }
