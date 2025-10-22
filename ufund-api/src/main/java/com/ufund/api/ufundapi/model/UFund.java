package com.ufund.api.ufundapi.model;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a subscription plan offered by UFund or Chroma.
 * <p>
 * A {@code UFund} defines an internet or connectivity plan — including its speed tier,
 * data policy, pricing, and subsidy level — as part of the organization's subscription offerings.
 * Each subscription can optionally provide a 10% enhancement bonus when bundled with a Need.
 * </p>
 *
 * <h2>Example JSON</h2>
 * <pre>
 * {
 *   "id": "sub-100",
 *   "name": "Student Plus",
 *   "target": ["students", "low_income"],
 *   "down_up_mbps": "300/100",
 *   "data_policy": "Unlimited data with fair-use policy",
 *   "monthly_price_usd": 45,
 *   "subsidized_price_usd": 25,
 *   "ten_percent_bundle_enhancement": true
 * }
 * </pre>
 *
 * <h2>Usage</h2>
 * This model corresponds to entries in {@code data/subscriptions.json}
 * and is serialized/deserialized automatically using Jackson annotations.
 */
public class UFund {
    /** String format used for readable logging/debugging. */
    static final String STRING_FORMAT =
            "UFund[id=%s, name=%s, target=%s, mbps=%s, policy=%s, price=%d, subsidized=%d, bundle=%s]";

    /** Unique identifier for this subscription (e.g., "sub-100"). */
    @JsonProperty("id")
    private String id;

    /** Display name of the subscription plan (e.g., "Student Plus"). */
    @JsonProperty("name")
    private String name;

    /** List of target audiences for this subscription (e.g., ["students", "low_income"]). */
    @JsonProperty("target")
    private List<String> target;

    /** Download and upload speeds of this plan, formatted as "down/up" Mbps (e.g., "300/100"). */
    @JsonProperty("down_up_mbps")
    private String downUpMbps;

    /** Description of the data policy (e.g., "Unlimited data with fair-use policy"). */
    @JsonProperty("data_policy")
    private String dataPolicy;

    /** Standard monthly price of this subscription, in USD. */
    @JsonProperty("monthly_price_usd")
    private int monthlyPriceUsd;

    /** Subsidized monthly price of this subscription, in USD (for eligible users). */
    @JsonProperty("subsidized_price_usd")
    private int subsidizedPriceUsd;

    /** Whether this subscription includes a 10% enhancement when bundled with a Need. */
    @JsonProperty("ten_percent_bundle_enhancement")
    private boolean tenPercentBundleEnhancement;

    /**
     * Default no-argument constructor required for JSON deserialization.
     */
    public UFund() {
        // Jackson no-arg constructor
    }

    /**
     * Constructs a {@code UFund} with a given ID and name.
     *
     * @param id   the unique ID of this subscription
     * @param name the name of the subscription
     */
    public UFund(String id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Constructs a fully populated {@code UFund} object.
     *
     * @param id                         unique ID of the subscription
     * @param name                       name of the subscription
     * @param target                     list of intended target audiences
     * @param downUpMbps                 download/upload speed description (e.g., "300/100")
     * @param dataPolicy                 description of data policy
     * @param monthlyPriceUsd            standard monthly cost in USD
     * @param subsidizedPriceUsd         subsidized monthly cost in USD
     * @param tenPercentBundleEnhancement whether this plan supports 10% bundle enhancement
     */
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

    /** @return the unique ID of this subscription */
    public String getId() { return id; }

    /** @param id sets the unique ID for this subscription */
    public void setId(String id) { this.id = id; }

    /** @return the display name of this subscription */
    public String getName() { return name; }

    /** @param name sets the display name of this subscription */
    public void setName(String name) { this.name = name; }

    /** @return the list of target audiences for this subscription */
    public List<String> getTarget() { return target; }

    /** @param target sets the list of target audiences for this subscription */
    public void setTarget(List<String> target) { this.target = target; }

    /** @return the download/upload speeds for this subscription (formatted as "down/up") */
    public String getDownUpMbps() { return downUpMbps; }

    /** @param downUpMbps sets the download/upload speeds (formatted as "down/up") */
    public void setDownUpMbps(String downUpMbps) { this.downUpMbps = downUpMbps; }

    /** @return the data policy for this subscription */
    public String getDataPolicy() { return dataPolicy; }

    /** @param dataPolicy sets the data policy for this subscription */
    public void setDataPolicy(String dataPolicy) { this.dataPolicy = dataPolicy; }

    /** @return the standard monthly price of this subscription, in USD */
    public int getMonthlyPriceUsd() { return monthlyPriceUsd; }

    /** @param monthlyPriceUsd sets the standard monthly price of this subscription, in USD */
    public void setMonthlyPriceUsd(int monthlyPriceUsd) { this.monthlyPriceUsd = monthlyPriceUsd; }

    /** @return the subsidized monthly price of this subscription, in USD */
    public int getSubsidizedPriceUsd() { return subsidizedPriceUsd; }

    /** @param subsidizedPriceUsd sets the subsidized monthly price of this subscription, in USD */
    public void setSubsidizedPriceUsd(int subsidizedPriceUsd) { this.subsidizedPriceUsd = subsidizedPriceUsd; }

    /** @return {@code true} if this plan provides a 10% enhancement when bundled with a Need */
    public boolean isTenPercentBundleEnhancement() { return tenPercentBundleEnhancement; }

    /** @param tenPercentBundleEnhancement sets whether this plan offers a 10% bundle enhancement */
    public void setTenPercentBundleEnhancement(boolean tenPercentBundleEnhancement) {
        this.tenPercentBundleEnhancement = tenPercentBundleEnhancement;
    }
}
