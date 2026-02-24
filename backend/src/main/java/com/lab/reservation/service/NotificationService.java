package com.lab.reservation.service;

import com.lab.reservation.common.PageResult;
import com.lab.reservation.vo.NotificationVO;

public interface NotificationService {

    /**
     * Get paginated notifications for the current user.
     */
    PageResult<NotificationVO> getNotifications(Long userId, int page, int size);

    /**
     * Get unread notification count for the current user.
     */
    long getUnreadCount(Long userId);

    /**
     * Mark a single notification as read.
     */
    void markAsRead(Long userId, Long notificationId);

    /**
     * Mark all notifications as read for the current user.
     */
    void markAllAsRead(Long userId);
}
