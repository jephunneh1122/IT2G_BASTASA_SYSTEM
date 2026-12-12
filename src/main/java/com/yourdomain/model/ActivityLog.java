package com.yourdomain.model;

/** One row of the activity_logs table (the system audit trail). */
public record ActivityLog(int id, int userId, String actionType, String description, String timestamp) {
}
