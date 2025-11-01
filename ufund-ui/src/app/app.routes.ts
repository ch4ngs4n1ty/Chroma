import { Routes } from '@angular/router';

import { DashboardComponent } from './dashboard/dashboard.component';
import { SubscriptionsComponent } from './subscriptions_component/subscriptions/subscriptions.component';
import { SubscriptionDetailComponent } from './subscriptions_component/subscriptions-detail/subscriptions-detail.component';
import { HomepageComponent } from './homepage/homepage.component';
import { NeedsDetailComponent } from './needs_components/needs-detail/needs-detail.component';
import { LoginComponent } from './auth_components/login/login.component';
import { RegisterComponent } from './auth_components/register/register.component';
import { CheckoutComponent } from './checkout/checkout.component';
import { NeedsComponent } from './needs_components/needs/needs.component';
import { roleGuard } from './role.guard';
import { BundlesComponent } from './bundles_components/bundles/bundles.component';
import { BundlesDetailComponent } from './bundles_components/bundles-detail/bundles-detail.component';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },

  { path: 'home', component: HomepageComponent },
  { path: 'dashboard', component: DashboardComponent },

  // Subscriptions
  { path: 'subscriptions', component: SubscriptionsComponent },
  { path: 'detail/:id', component: SubscriptionDetailComponent },

  // Needs
  { path: 'needs', component: NeedsComponent },

  // 🔑 Use slug consistently
  { path: 'needs/:slug', component: NeedsDetailComponent },

  // Legacy redirects (optional, if old links exist)
  { path: 'need/:name', redirectTo: 'needs/:name', pathMatch: 'full' }, // only if you still use name somewhere

  {
    path: 'manage/needs',
    component: NeedsComponent,
    canActivate: [roleGuard],
    data: { role: 'admin' }
  },

  // Bundles (Helper-visible list; admin sees extra controls)
  { path: 'bundles', component: BundlesComponent },

  // Bundles (Manager only)
  {
    path: 'manage/bundles',
    component: BundlesComponent,
    canActivate: [roleGuard],
    data: { role: 'admin' }
  },
  {
    path: 'manage/bundles/:id',
    component: BundlesDetailComponent,
    canActivate: [roleGuard],
    data: { role: 'admin' }
  },

  // Auth
  { path: 'register', component: RegisterComponent },
  { path: 'login', component: LoginComponent },

  // Checkout
  { path: 'checkout', component: CheckoutComponent },

  // 404
  { path: '**', redirectTo: 'home' },
];
