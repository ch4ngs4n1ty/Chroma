package com.ufund.api.ufundapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Domain object for a UFund subscription.
 * Matches the structure in data/subscriptions.json.
 */
public class UFund {
    static final String STRING_FORMAT =
            "UFund[id=%s, name=%s, target=%s, mbps=%s, policy=%s, price=%d, subsidized=%d, bundle=%s]";

    @JsonProperty("id")
    private String id; // e.g., "sub-100"

    @JsonProperty("name")
    private String name;

    @JsonProperty("target")
    private List<String> target;

    @JsonProperty("down_up_mbps")
    private String downUpMbps;

    @JsonProperty("data_policy")
    private String dataPolicy;

    @JsonProperty("monthly_price_usd")
    private int monthlyPriceUsd;

    @JsonProperty("subsidized_price_usd")
    private int subsidizedPriceUsd;

    @JsonProperty("ten_percent_bundle_enhancement")
    private boolean tenPercentBundleEnhancement;

    public UFund() {
        // Jackson no-arg constructor
    }

    public UFund(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // Full convenience constructor (optional)
    public UFund(String id, String name, List<String> target, String downUpMbps,
                 String dataPolicy, int monthlyPriceUsd, int subsidizedPriceUsd,
                 boolean tenPercentBundleEnhancement) {
        this.id = id;
        this.name = name;
        this.target = target;
        this.downUpMbps = downUpMbps;
        this.dataPolicy = dataPolicy;
        this.monthlyPriceUsd = monthlyPriceUsd;
        this.subsidizedPriceUsd = subsidizedPriceUsd;
        this.tenPercentBundleEnhancement = tenPercentBundleEnhancement;
    }

    // Getters / setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getTarget() { return target; }
    public void setTarget(List<String> target) { this.target = target; }

    public String getDownUpMbps() { return downUpMbps; }
    public void setDownUpMbps(String downUpMbps) { this.downUpMbps = downUpMbps; }

    public String getDataPolicy() { return dataPolicy; }
    public void setDataPolicy(String dataPolicy) { this.dataPolicy = dataPolicy; }

    public int getMonthlyPriceUsd() { return monthlyPriceUsd; }
    public void setMonthlyPriceUsd(int monthlyPriceUsd) { this.monthlyPriceUsd = monthlyPriceUsd; }

    public int getSubsidizedPriceUsd() { return subsidizedPriceUsd; }
    public void setSubsidizedPriceUsd(int subsidizedPriceUsd) { this.subsidizedPriceUsd = subsidizedPriceUsd; }

    public boolean isTenPercentBundleEnhancement() { return tenPercentBundleEnhancement; }
    public void setTenPercentBundleEnhancement(boolean tenPercentBundleEnhancement) {
        this.tenPercentBundleEnhancement = tenPercentBundleEnhancement;
    }

    @Override
    public String toString() {
        return String.format(STRING_FORMAT, id, name, target, downUpMbps, dataPolicy,
                monthlyPriceUsd, subsidizedPriceUsd, tenPercentBundleEnhancement);
    }
}
