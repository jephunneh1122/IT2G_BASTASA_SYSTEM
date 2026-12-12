package com.yourdomain.dao;

import com.yourdomain.model.User;

/**
 * Small helper every menu uses to write to the activity_logs table.
 */
public class AuditLogger {

    private final ActivityLogDao activityLogDao;

    public AuditLogger(ActivityLogDao activityLogDao) {
        this.activityLogDao = activityLogDao;
    }

    public void log(User user, String actionType, String description) {
        activityLogDao.logAction(user.id(), actionType, description);
    }

    public void log(int userId, String actionType, String description) {
        activityLogDao.logAction(userId, actionType, description);
    }
}
