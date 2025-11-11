package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a curated set of Needs that can be surfaced as a single option
 * in the UI. A Bundle is identified by a stable {@code id} and lists the
 * {@code needNames} that belong to it. The model is Jackson-annotated so it
 * can be serialized/deserialized directly to/from the API payloads.
 *
 * <p>Notes:</p>
 * - {@code needNames} contains Need names (not full Need objects). The API or
 *   client can look up the corresponding {@link Need} records by name.
 * - {@code totalCostUsd} is optional and may be computed on the server for
 *   convenience. It can be {@code null} if not calculated.
 */
public class Bundle {
    public static final String STRING_FORMAT = "Bundle [id=%s, name=%s, needNames=%s]";

    @JsonProperty("id")
    private String id; // Unique identifier (slug or UUID)

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("needNames")
    private List<String> needNames;

    // Optional computed by backend; included for UI convenience
    @JsonProperty("totalCostUsd")
    private Double totalCostUsd;

    /**
     * Creates a new Bundle.
     *
     * @param id            unique identifier for the bundle (slug or UUID)
     * @param name          human-readable bundle name
     * @param description   optional description displayed in the UI
     * @param needNames     list of Need names included in this bundle (may be null)
     * @param totalCostUsd  optional total cost precomputed by the backend (may be null)
     */
    public Bundle(
        @JsonProperty("id") String id,
        @JsonProperty("name") String name,
        @JsonProperty("description") String description,
        @JsonProperty("needNames") List<String> needNames,
        @JsonProperty("totalCostUsd") Double totalCostUsd
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.needNames = (needNames != null) ? new ArrayList<>(needNames) : new ArrayList<>();
        this.totalCostUsd = totalCostUsd;
    }

    /**
     * Gets the unique identifier of this bundle.
     * @return id (slug or UUID)
     */
    public String getId() { return id; }

    /**
     * Sets the unique identifier of this bundle.
     * @param id slug or UUID; should be stable across requests
     */
    public void setId(String id) { this.id = id; }

    /**
     * Gets the human-readable bundle name.
     * @return name of the bundle
     */
    public String getName() { return name; }

    /**
     * Sets the human-readable bundle name.
     * @param name display name used in UI
     */
    public void setName(String name) { this.name = name; }

    /**
     * Gets the description for this bundle.
     * @return description text or null
     */
    public String getDescription() { return description; }

    /**
     * Sets the description for this bundle.
     * @param description optional text shown in UI; may be null
     */
    public void setDescription(String description) { this.description = description; }

    /**
     * Gets the list of Need names that make up this bundle.
     * <p>Note: This returns the internal list; callers can modify it to update
     * the bundle in-memory. Use {@link #setNeedNames(List)} to replace the list
     * entirely.</p>
     * @return mutable list of Need names (never null)
     */
    public List<String> getNeedNames() { return needNames; }

    /**
     * Replaces the Need names contained in this bundle.
     * <p>Null-safe: a {@code null} value will clear the list.</p>
     * <p>A defensive copy of the provided list is stored to prevent external
     * mutation of the caller's list instance.</p>
     * @param needNames new list of Need names; may be null to clear
     */
    public void setNeedNames(List<String> needNames) { this.needNames = (needNames != null) ? new ArrayList<>(needNames) : new ArrayList<>(); }

    /**
     * Gets the optional precomputed total cost (USD) for this bundle.
     * @return total cost or null if not computed
     */
    public Double getTotalCostUsd() { return totalCostUsd; }

    /**
     * Sets the optional precomputed total cost (USD) for this bundle.
     * @param totalCostUsd total cost value; may be null if not available
     */
    public void setTotalCostUsd(Double totalCostUsd) { this.totalCostUsd = totalCostUsd; }

    @Override
    /**
     * Returns a concise string representation for logging/debugging.
     */
    public String toString() {
        return String.format(STRING_FORMAT, id, name, String.valueOf(needNames));
    }
}

