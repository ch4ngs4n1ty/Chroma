// Angular route type
import { Routes } from '@angular/router';

// Existing components
import { DashboardComponent } from './dashboard/dashboard.component';
import { SubscriptionsComponent } from './subscriptions_component/subscriptions/subscriptions.component';
import { SubscriptionDetailComponent } from './subscriptions_component/subscriptions-detail/subscriptions-detail.component';
import { HomepageComponent } from './homepage/homepage.component';
import { NeedsDetailComponent } from './needs_components/needs-detail/needs-detail.component';
import { LoginComponent } from './auth_components/login/login.component';
import { RegisterComponent } from './auth_components/register/register.component';
import { CheckoutComponent } from './checkout/checkout.component';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },

  { path: 'home', component: HomepageComponent },
  { path: 'dashboard', component: DashboardComponent },

  // Subscriptions
  { path: 'subscriptions', component: SubscriptionsComponent },
  { path: 'detail/:id', component: SubscriptionDetailComponent },

  // Needs
  { path: 'need/:id', component: NeedsDetailComponent },

  // register / login
  { path: 'register', component: RegisterComponent},
  { path: 'login', component: LoginComponent},

  //checkout
  { path: 'checkout', component: CheckoutComponent},

  // Optional: simple 404 fallback
  { path: '**', redirectTo: 'home' },
];
