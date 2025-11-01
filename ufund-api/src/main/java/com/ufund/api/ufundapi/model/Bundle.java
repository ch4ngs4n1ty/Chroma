package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a curated set of Needs grouped as a single Bundle
 */
public class Bundle {
    public static final String STRING_FORMAT = "Bundle [id=%s, name=%s, needNames=%s]";

    @JsonProperty("id")
    private String id; // unique identifier (slug or UUID)

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("needNames")
    private List<String> needNames;

    // Optional computed by backend; included for UI convenience
    @JsonProperty("totalCostUsd")
    private Double totalCostUsd;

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

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getNeedNames() { return needNames; }
    public void setNeedNames(List<String> needNames) { this.needNames = (needNames != null) ? new ArrayList<>(needNames) : new ArrayList<>(); }

    public Double getTotalCostUsd() { return totalCostUsd; }
    public void setTotalCostUsd(Double totalCostUsd) { this.totalCostUsd = totalCostUsd; }

    @Override
    public String toString() {
        return String.format(STRING_FORMAT, id, name, String.valueOf(needNames));
    }
}

