package com.ufund.api.ufundapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a "Need" in the Chroma / UFund API system.
 * <p>
 * A Need models an individual item or service that can be funded or bundled
 * with a subscription (e.g., a hardware router, accessory, or connectivity service).
 * Each Need includes pricing, quantity, and an optional link to a subscription.
 * </p>
 *
 * <h2>Example JSON</h2>
 * <pre>
 * {
 *   "id": "need-101",
 *   "name": "Wi-Fi Hotspot",
 *   "type": "hardware",
 *   "cost_usd": 45.00,
 *   "quantity": 3,
 *   "subscription_id": "sub-200"
 * }
 * </pre>
 *
 * <h2>Usage</h2>
 * This model is serialized/deserialized automatically by Jackson via {@link JsonProperty}
 * annotations to match the JSON field names used by the frontend and data layer.
 */
public class Need {

    /** Unique identifier for the Need (e.g., "need-101"). */
    @JsonProperty("id")
    private String id;

    /** The name or title of the Need (e.g., "Wi-Fi Hotspot"). */
    @JsonProperty("name")
    private String name;

    /** The category or type of Need (e.g., "hardware", "accessory", "service"). */
    @JsonProperty("type")
    private String type;

    /** The cost of the Need in U.S. dollars. */
    @JsonProperty("cost_usd")
    private double costUsd;

    /** The available quantity of this Need. */
    @JsonProperty("quantity")
    private int quantity;

    /** Optional link to a subscription (e.g., "sub-200") that this Need belongs to. */
    @JsonProperty("subscription_id")
    private String subscriptionId;

    /**
     * Default no-argument constructor required for JSON deserialization.
     */
    public Need() {}

    /**
     * Constructs a new {@code Need} with the specified ID and name.
     * Typically used for lightweight creation when other fields are added later.
     *
     * @param id   the unique ID of the Need
     * @param name the name of the Need
     */
    public Need(String id, String name) {
        this.id = id;
        this.name = name;
    }

    /** @return the unique ID of the Need */
    public String getId() { return id; }

    /** @param id sets the unique ID for this Need */
    public void setId(String id) { this.id = id; }

    /** @return the display name of the Need */
    public String getName() { return name; }

    /** @param name sets the display name of this Need */
    public void setName(String name) { this.name = name; }

    /** @return the category or type of this Need */
    public String getType() { return type; }

    /** @param type sets the category or type of this Need (e.g., "hardware") */
    public void setType(String type) { this.type = type; }

    /** @return the cost of this Need in USD */
    public double getCostUsd() { return costUsd; }

    /** @param costUsd sets the cost of this Need in USD */
    public void setCostUsd(double costUsd) { this.costUsd = costUsd; }

    /** @return the available quantity for this Need */
    public int getQuantity() { return quantity; }

    /** @param quantity sets the available quantity for this Need */
    public void setQuantity(int quantity) { this.quantity = quantity; }

    /** @return the subscription ID linked to this Need, or {@code null} if none */
    public String getSubscriptionId() { return subscriptionId; }

    /** @param subscriptionId sets the linked subscription ID (optional) */
    public void setSubscriptionId(String subscriptionId) { this.subscriptionId = subscriptionId; }
}
