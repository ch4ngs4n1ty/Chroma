export interface Subscription {
  id: string;
  name: string;
  target: string[];                  
  down_up_mbps: string;               
  data_policy: string;                
  monthly_price_usd: number;          
  subsidized_price_usd: number;        
  ten_percent_bundle_enhancement: boolean; 
}
