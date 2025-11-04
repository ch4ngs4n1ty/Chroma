package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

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

    // Constructor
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
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getTarget() { return target; }
    public void setTarget(List<String> target) { this.target = (target != null) ? new ArrayList<>(target) : new ArrayList<>(); }

    public String getDownUpMbps() { return downUpMbps; }
    public void setDownUpMbps(String downUpMbps) { this.downUpMbps = downUpMbps; }

    public String getDataPolicy() { return dataPolicy; }
    public void setDataPolicy(String dataPolicy) { this.dataPolicy = dataPolicy; }

    public Double getMonthlyPriceUsd() { return monthlyPriceUsd; }
    public void setMonthlyPriceUsd(Double monthlyPriceUsd) { this.monthlyPriceUsd = monthlyPriceUsd; }

    public Double getSubsidizedPriceUsd() { return subsidizedPriceUsd; }
    public void setSubsidizedPriceUsd(Double subsidizedPriceUsd) { this.subsidizedPriceUsd = subsidizedPriceUsd; }

    public Boolean getTenPercentBundleEnhancement() { return tenPercentBundleEnhancement; }
    public void setTenPercentBundleEnhancement(Boolean tenPercentBundleEnhancement) { this.tenPercentBundleEnhancement = tenPercentBundleEnhancement; }

    @Override
    public String toString() {
        return String.format(STRING_FORMAT, id, name, String.valueOf(target), downUpMbps, dataPolicy, monthlyPriceUsd, subsidizedPriceUsd, tenPercentBundleEnhancement);
    }

}
