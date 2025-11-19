package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a broadband subscription plan offered by the provider.
 *
 * This model maps directly to JSON payloads exchanged with the UI. Fields
 * are intentionally named to match the frontend TypeScript interface for
 * simpler integration.
 */
public class Subscription {
    
    public static final String STRING_FORMAT = "Subscription [id=%s, name=%s, target=%s, downUpMbps=%s, dataPolicy=%s, monthlyPriceUsd=%s, subsidizedPriceUsd=%s, tenPercentBundleEnhancement=%s]";

    @JsonProperty("id")
    private String id; // e.g., "sub-100", "sub-200"

    @JsonProperty("name")
    private String name; // e.g., "Chroma Basic"

    @JsonProperty("target")
    private List<String> target; // e.g., ["Students", "Low-income"]

    @JsonProperty("down_up_mbps")
    private String downUpMbps; // e.g., "50/10"

    @JsonProperty("data_policy")
    private String dataPolicy; // e.g., "Unlimited (network management above 500 GB)"

    @JsonProperty("monthly_price_usd")
    private Double monthlyPriceUsd; // e.g., 35

    @JsonProperty("subsidized_price_usd")
    private Double subsidizedPriceUsd; // e.g., 12

    @JsonProperty("ten_percent_bundle_enhancement")
    private Boolean tenPercentBundleEnhancement; // whether bonus applies

    /**
     * Creates a Subscription instance.
     * @param id unique subscription identifier (e.g., sub-###)
     * @param name display name of the plan (e.g., "Chroma Basic")
     * @param target audience tags (e.g., ["Students", "Low-income"]) 
     * @param downUpMbps speed string (download/upload), e.g., "50/10"
     * @param dataPolicy data cap/policy description
     * @param monthlyPriceUsd full monthly price in USD
     * @param subsidizedPriceUsd discounted monthly price in USD (optional)
     * @param tenPercentBundleEnhancement whether a 10% bundle enhancement applies
     */
    public Subscription(
        @JsonProperty("id") String id,
        @JsonProperty("name") String name,
        @JsonProperty("target") List<String> target,
        @JsonProperty("down_up_mbps") String downUpMbps,
        @JsonProperty("data_policy") String dataPolicy,
        @JsonProperty("monthly_price_usd") Double monthlyPriceUsd,
        @JsonProperty("subsidized_price_usd") Double subsidizedPriceUsd,
        @JsonProperty("ten_percent_bundle_enhancement") Boolean tenPercentBundleEnhancement
    ) {
        this.id = id;
        this.name = name;
        this.target = (target != null) ? new ArrayList<>(target) : new ArrayList<>();
        this.downUpMbps = downUpMbps;
        this.dataPolicy = dataPolicy;
        this.monthlyPriceUsd = monthlyPriceUsd;
        this.subsidizedPriceUsd = subsidizedPriceUsd;
        this.tenPercentBundleEnhancement = tenPercentBundleEnhancement;
    }
    
    // Getters and setters
    /** The unique identifier for this subscription. */
    public String getId() { return id; }
    /** Sets the unique identifier for this subscription. */
    public void setId(String id) { this.id = id; }

    /** The display name of the plan. */
    public String getName() { return name; }
    /** Sets the display name of the plan. */
    public void setName(String name) { this.name = name; }

    /** Audience tags for whom this plan is intended. */
    public List<String> getTarget() { return target; }
    /** Replaces the target audience list (defensive-copies input). */
    public void setTarget(List<String> target) { this.target = (target != null) ? new ArrayList<>(target) : new ArrayList<>(); }

    /** Download/Upload speed string, e.g., "50/10". */
    public String getDownUpMbps() { return downUpMbps; }
    /** Sets the speed string. */
    public void setDownUpMbps(String downUpMbps) { this.downUpMbps = downUpMbps; }

    /** Data usage policy description. */
    public String getDataPolicy() { return dataPolicy; }
    /** Sets the data usage policy description. */
    public void setDataPolicy(String dataPolicy) { this.dataPolicy = dataPolicy; }

    /** Full monthly price (USD). */
    public Double getMonthlyPriceUsd() { return monthlyPriceUsd; }
    /** Sets the full monthly price (USD). */
    public void setMonthlyPriceUsd(Double monthlyPriceUsd) { this.monthlyPriceUsd = monthlyPriceUsd; }

    /** Discounted monthly price (USD), if applicable. */
    public Double getSubsidizedPriceUsd() { return subsidizedPriceUsd; }
    /** Sets the discounted monthly price (USD). */
    public void setSubsidizedPriceUsd(Double subsidizedPriceUsd) { this.subsidizedPriceUsd = subsidizedPriceUsd; }

    /** Whether a 10% bundle enhancement applies. */
    public Boolean getTenPercentBundleEnhancement() { return tenPercentBundleEnhancement; }
    /** Sets the 10% bundle enhancement flag. */
    public void setTenPercentBundleEnhancement(Boolean tenPercentBundleEnhancement) { this.tenPercentBundleEnhancement = tenPercentBundleEnhancement; }

    @Override
    /** String representation for logging/debugging. */
    public String toString() {
        return String.format(STRING_FORMAT, id, name, String.valueOf(target), downUpMbps, dataPolicy, monthlyPriceUsd, subsidizedPriceUsd, tenPercentBundleEnhancement);
    }

}
