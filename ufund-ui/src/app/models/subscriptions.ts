// Defines the structure of a Subscription object
export interface Subscription {
  id: string;        // unique identifier (e.g., UUID or string ID)
  name: string;      // product name (e.g., "Chroma Basic")

  target: string[];  // who the plan is for (e.g., ["Students", "Low-income"])

  down_up_mbps: string; // internet speed (download/upload) as text (e.g., "50/10")
  data_policy: string;  // data usage policy (e.g., "Unlimited above 500 GB")

  monthly_price_usd: number;     // full monthly price in USD
  subsidized_price_usd: number;  // discounted price in USD (for qualifying users)

  ten_percent_bundle_enhancement: boolean; 
  // whether a 10% bonus applies if bundled with a "Need"
}
