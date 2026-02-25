package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.reservation.entity.*;
import com.lab.reservation.mapper.*;
import com.lab.reservation.service.NotificationSseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationProjector {

    private final NotificationMapper notificationMapper;
    private final NotificationSubscriptionMapper notificationSubscriptionMapper;
    private final UserMapper userMapper;
    private final ReservationMapper reservationMapper;
    private final EquipmentMapper equipmentMapper;
    private final NotificationSseService notificationSseService;

    @Async
    public void project(OrderEvent event) {
        try {
            doProject(event);
        } catch (Exception e) {
            log.error("Failed to project notification for event id={}, action={}: {}",
                    event != null ? event.getId() : null,
                    event != null ? event.getAction() : null,
                    e.getMessage(), e);
        }
    }

    void doProject(OrderEvent event) {
        if (event == null || event.getId() == null || event.getReservationId() == null) {
            return;
        }

        String action = normalizeAction(event.getAction());
        if (action == null || action.isEmpty()) {
            return;
        }

        Set<Long> recipients = resolveRecipients(event.getUserId(), action);

        if (recipients.isEmpty()) {
            return;
        }

        String equipmentName = resolveEquipmentName(event.getReservationId());
        String type = mapActionToType(action);
        LocalDateTime createdAt = event.getTimestamp() != null ? event.getTimestamp() : LocalDateTime.now();
        String operatorName = event.getOperator() != null ? event.getOperator() : "未知用户";

        for (Long recipientId : recipients) {
            boolean isOwner = recipientId.equals(event.getUserId());
            String title = buildTitle(action, isOwner, operatorName);
            String content = buildContent(action, equipmentName, event.getComment(), isOwner, operatorName);

            Notification notification = new Notification();
            notification.setEventId(event.getId());
            notification.setUserId(recipientId);
            notification.setReservationId(event.getReservationId());
            notification.setType(type);
            notification.setTitle(truncate(title, 100));
            notification.setContent(truncate(content, 500));
            notification.setCreatedAt(createdAt);
            notification.setReadAt(null);
            try {
                notificationMapper.insert(notification);
                notificationSseService.push(recipientId);
            } catch (DuplicateKeyException ignored) {
                // uk_notification_event_user enforces idempotency for repeated projection.
            }
        }
    }

    /**
     * Resolve all recipient user IDs for a given event action using batch queries
     * to avoid N+1 subscription lookups.
     */
    private Set<Long> resolveRecipients(Long ownerId, String action) {
        // 1. Fetch all active admin users (single query)
        LambdaQueryWrapper<User> adminQuery = new LambdaQueryWrapper<User>()
                .eq(User::getRole, "admin")
                .eq(User::getStatus, "active");
        List<User> admins = userMapper.selectList(adminQuery);
        List<Long> adminIds = admins.stream().map(User::getId).collect(Collectors.toList());

        // 2. Collect all candidate user IDs for batch subscription lookup
        Set<Long> candidateIds = new LinkedHashSet<>();
        if (ownerId != null) {
            candidateIds.add(ownerId);
        }
        candidateIds.addAll(adminIds);

        if (candidateIds.isEmpty()) {
            return Collections.emptySet();
        }

        // 3. Batch-fetch subscriptions for all candidates in one IN query
        LambdaQueryWrapper<NotificationSubscription> subQuery = new LambdaQueryWrapper<NotificationSubscription>()
                .in(NotificationSubscription::getUserId, candidateIds)
                .eq(NotificationSubscription::getEventType, action);
        List<NotificationSubscription> subscriptions = notificationSubscriptionMapper.selectList(subQuery);

        // Index subscriptions by userId for O(1) lookup
        Map<Long, NotificationSubscription> subByUserId = new HashMap<>();
        for (NotificationSubscription sub : subscriptions) {
            subByUserId.put(sub.getUserId(), sub);
        }

        // 4. Determine recipients based on subscription state
        Set<Long> recipients = new LinkedHashSet<>();

        // Owner: included by default (no subscription record = enabled)
        if (ownerId != null) {
            NotificationSubscription ownerSub = subByUserId.get(ownerId);
            if (ownerSub == null || Boolean.TRUE.equals(ownerSub.getEnabled())) {
                recipients.add(ownerId);
            }
        }

        // Admins: excluded by default (no subscription record = not subscribed)
        for (Long adminId : adminIds) {
            NotificationSubscription adminSub = subByUserId.get(adminId);
            if (adminSub != null && Boolean.TRUE.equals(adminSub.getEnabled())) {
                recipients.add(adminId);
            }
        }

        return recipients;
    }

    private String resolveEquipmentName(Long reservationId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null || reservation.getEquipmentId() == null) {
            return "";
        }
        Equipment equipment = equipmentMapper.selectById(reservation.getEquipmentId());
        return equipment != null ? equipment.getName() : "";
    }

    private String normalizeAction(String action) {
        return action == null ? null : action.trim();
    }

    private String mapActionToType(String action) {
        if (action == null) {
            return "system";
        }
        switch (action) {
            case "submit":
            case "cancel":
                return "reservation";
            case "approve":
            case "reject":
            case "modify":
                return "review";
            case "check-in":
            case "check-out":
                return "usage";
            case "lock":
            case "unlock":
            default:
                return "system";
        }
    }

    private String buildTitle(String action, boolean isOwner, String operatorName) {
        if (action == null) {
            return "系统通知";
        }
        if (isOwner) {
            switch (action) {
                case "submit":
                    return "预约已提交";
                case "approve":
                    return "预约已通过";
                case "reject":
                    return "预约被拒绝";
                case "cancel":
                    return "预约已取消";
                case "check-in":
                    return "设备已签到";
                case "check-out":
                    return "设备已归还";
                case "lock":
                    return "设备已锁定";
                case "unlock":
                    return "设备已解锁";
                case "modify":
                    return "预约已修改";
                default:
                    return "预约状态更新";
            }
        }
        switch (action) {
            case "submit":
                return operatorName + " 提交了预约";
            case "approve":
                return operatorName + " 通过了预约";
            case "reject":
                return operatorName + " 拒绝了预约";
            case "cancel":
                return operatorName + " 取消了预约";
            case "check-in":
                return operatorName + " 已签到";
            case "check-out":
                return operatorName + " 已归还设备";
            case "lock":
                return "设备已锁定";
            case "unlock":
                return "设备已解锁";
            case "modify":
                return operatorName + " 修改了预约";
            default:
                return "预约状态更新";
        }
    }

    private String buildContent(String action, String equipName, String comment, boolean isOwner, String operatorName) {
        String base;
        if (action == null) {
            base = "系统通知";
        } else if (isOwner) {
            switch (action) {
                case "submit":
                    base = "您提交了「" + equipName + "」的预约申请";
                    break;
                case "approve":
                    base = "您预约的「" + equipName + "」已通过审核";
                    break;
                case "reject":
                    base = "您预约的「" + equipName + "」被拒绝";
                    break;
                case "cancel":
                    base = "您已取消「" + equipName + "」的预约";
                    break;
                case "check-in":
                    base = "您已签到使用「" + equipName + "」";
                    break;
                case "check-out":
                    base = "您已归还「" + equipName + "」";
                    break;
                case "lock":
                    base = "「" + equipName + "」已被锁定";
                    break;
                case "unlock":
                    base = "「" + equipName + "」已被解锁";
                    break;
                case "modify":
                    base = "「" + equipName + "」的预约已被修改";
                    break;
                default:
                    base = "「" + equipName + "」预约状态已更新";
                    break;
            }
        } else {
            switch (action) {
                case "submit":
                    base = operatorName + " 提交了「" + equipName + "」的预约申请";
                    break;
                case "approve":
                    base = operatorName + " 通过了「" + equipName + "」的预约审核";
                    break;
                case "reject":
                    base = operatorName + " 拒绝了「" + equipName + "」的预约";
                    break;
                case "cancel":
                    base = operatorName + " 取消了「" + equipName + "」的预约";
                    break;
                case "check-in":
                    base = operatorName + " 已签到使用「" + equipName + "」";
                    break;
                case "check-out":
                    base = operatorName + " 已归还「" + equipName + "」";
                    break;
                case "lock":
                    base = "「" + equipName + "」已被锁定";
                    break;
                case "unlock":
                    base = "「" + equipName + "」已被解锁";
                    break;
                case "modify":
                    base = "「" + equipName + "」的预约已被修改";
                    break;
                default:
                    base = "「" + equipName + "」预约状态已更新";
                    break;
            }
        }
        if (comment != null && !comment.isEmpty()) {
            base += "。备注: " + comment;
        }
        return base;
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }
}
