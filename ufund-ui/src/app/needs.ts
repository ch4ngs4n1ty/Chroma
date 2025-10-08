// Defines the structure of a Need object
export interface Need {
  id: string;             // unique identifier (e.g., "need-001")
  name: string;           // human-readable name of the need (e.g., "4G/5G Hotspot")

  type: string;           // category of the need (e.g., "hardware", "service")
  cost_usd: number;       // cost per unit in USD
  quantity: number;       // number of units required

  subscription_id?: string; // optional link to a subscription (e.g., "sub-200")
}
