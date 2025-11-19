// Defines the structure of a Need object (matches backend Java model)
export interface Need {
  name: string;              // unique identifier (primary key)
  cost: number;              // cost per item (double)
  currentQuantity: number;   // how many have been funded so far
  requiredQuantity: number;  // total required amount
  type: string;              // category (e.g., "hardware", "service")
  // Optional: present when added via a Bundle; used for discount at checkout
  bundleId?: string;
}
