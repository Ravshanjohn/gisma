package com.app.backend.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Demonstrates INHERITANCE — Exercise extends BaseEntity.
 */
public class Exercise extends BaseEntity {

    private String title;
    private String slug;
    private String description;
    private String instructions;
    private String icon;
    private String difficulty;

    @JsonProperty("estimated_time")
    private int estimatedTime;

    @JsonProperty("estimated_time_unit")
    private String estimatedTimeUnit;

    private String status;

    @JsonProperty("access_level")
    private String accessLevel;

    private int position;

    @JsonProperty("instructor_id")
    private String instructorId;

    public Exercise() {}

    @Override
    public String describe() {
        return "Exercise[slug=" + slug + ", difficulty=" + difficulty + ", status=" + status + "]";
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public int getEstimatedTime() { return estimatedTime; }
    public void setEstimatedTime(int estimatedTime) { this.estimatedTime = estimatedTime; }

    public String getEstimatedTimeUnit() { return estimatedTimeUnit; }
    public void setEstimatedTimeUnit(String estimatedTimeUnit) { this.estimatedTimeUnit = estimatedTimeUnit; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public String getInstructorId() { return instructorId; }
    public void setInstructorId(String instructorId) { this.instructorId = instructorId; }
}
