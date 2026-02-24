package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.reservation.common.PageResult;
import com.lab.reservation.entity.Equipment;
import com.lab.reservation.entity.OrderEvent;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.mapper.EquipmentMapper;
import com.lab.reservation.mapper.OrderEventMapper;
import com.lab.reservation.mapper.ReservationMapper;
import com.lab.reservation.service.NotificationService;
import com.lab.reservation.vo.NotificationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final OrderEventMapper orderEventMapper;
    private final ReservationMapper reservationMapper;
    private final EquipmentMapper equipmentMapper;

    /**
     * Derive notifications from order_event entries related to the user's reservations.
     * For admins (userId == null from caller if needed), shows all events.
     * For regular users, shows events on their own reservations.
     */
    @Override
    public PageResult<NotificationVO> getNotifications(Long userId, int page, int size) {
        // Find reservation IDs belonging to this user
        List<Long> reservationIds = getReservationIdsForUser(userId);
        if (reservationIds.isEmpty()) {
            return emptyPage(page, size);
        }

        // Query order events for those reservations, ordered by most recent
        Page<OrderEvent> eventPage = orderEventMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<OrderEvent>()
                        .in(OrderEvent::getReservationId, reservationIds)
                        .orderByDesc(OrderEvent::getTimestamp));

        // Load reservation and equipment details for context
        Set<Long> resIdsInPage = eventPage.getRecords().stream()
                .map(OrderEvent::getReservationId)
                .collect(Collectors.toSet());

        Map<Long, Reservation> reservationMap = Collections.emptyMap();
        Map<Long, String> equipNameMap = Collections.emptyMap();
        if (!resIdsInPage.isEmpty()) {
            List<Reservation> reservations = reservationMapper.selectBatchIds(resIdsInPage);
            reservationMap = reservations.stream()
                    .collect(Collectors.toMap(Reservation::getId, r -> r));

            Set<Long> equipIds = reservations.stream()
                    .map(Reservation::getEquipmentId)
                    .collect(Collectors.toSet());
            if (!equipIds.isEmpty()) {
                List<Equipment> equipments = equipmentMapper.selectBatchIds(equipIds);
                equipNameMap = equipments.stream()
                        .collect(Collectors.toMap(Equipment::getId, Equipment::getName));
            }
        }

        // Convert to NotificationVO
        List<NotificationVO> items = new ArrayList<>();
        for (OrderEvent event : eventPage.getRecords()) {
            NotificationVO vo = new NotificationVO();
            vo.setId(event.getId());
            vo.setReservationId(event.getReservationId());
            vo.setCreatedAt(event.getTimestamp());
            vo.setRead(event.getReadAt() != null);
            vo.setType(mapActionToType(event.getAction()));

            Reservation res = reservationMap.get(event.getReservationId());
            String equipName = "";
            if (res != null) {
                equipName = equipNameMap.getOrDefault(res.getEquipmentId(), "");
            }

            vo.setTitle(buildTitle(event.getAction(), equipName));
            vo.setContent(buildContent(event.getAction(), equipName, event.getComment()));

            items.add(vo);
        }

        return new PageResult<>(items, eventPage.getTotal(),
                eventPage.getCurrent(), eventPage.getSize(), eventPage.getPages());
    }

    @Override
    public long getUnreadCount(Long userId) {
        List<Long> reservationIds = getReservationIdsForUser(userId);
        if (reservationIds.isEmpty()) {
            return 0;
        }
        Long count = orderEventMapper.selectCount(
                new LambdaQueryWrapper<OrderEvent>()
                        .in(OrderEvent::getReservationId, reservationIds)
                        .isNull(OrderEvent::getReadAt));
        return count != null ? count : 0;
    }

    @Override
    public void markAsRead(Long userId, Long notificationId) {
        List<Long> reservationIds = getReservationIdsForUser(userId);
        if (reservationIds.isEmpty()) {
            return;
        }
        orderEventMapper.update(null,
                new LambdaUpdateWrapper<OrderEvent>()
                        .eq(OrderEvent::getId, notificationId)
                        .in(OrderEvent::getReservationId, reservationIds)
                        .isNull(OrderEvent::getReadAt)
                        .set(OrderEvent::getReadAt, LocalDateTime.now()));
    }

    @Override
    public void markAllAsRead(Long userId) {
        List<Long> reservationIds = getReservationIdsForUser(userId);
        if (reservationIds.isEmpty()) {
            return;
        }
        orderEventMapper.update(null,
                new LambdaUpdateWrapper<OrderEvent>()
                        .in(OrderEvent::getReservationId, reservationIds)
                        .isNull(OrderEvent::getReadAt)
                        .set(OrderEvent::getReadAt, LocalDateTime.now()));
    }

    private List<Long> getReservationIdsForUser(Long userId) {
        List<Reservation> reservations = reservationMapper.selectList(
                new LambdaQueryWrapper<Reservation>()
                        .select(Reservation::getId)
                        .eq(Reservation::getUserId, userId));
        return reservations.stream().map(Reservation::getId).collect(Collectors.toList());
    }

    private PageResult<NotificationVO> emptyPage(int page, int size) {
        return new PageResult<>(Collections.emptyList(), 0, page, size, 0);
    }

    private String mapActionToType(String action) {
        if (action == null) return "system";
        switch (action) {
            case "submit":
            case "cancel":
                return "reservation";
            case "approve":
            case "reject":
                return "review";
            default:
                return "system";
        }
    }

    private String buildTitle(String action, String equipName) {
        if (action == null) return "系统通知";
        switch (action) {
            case "submit": return "预约已提交";
            case "approve": return "预约已通过";
            case "reject": return "预约被拒绝";
            case "cancel": return "预约已取消";
            case "check_in": return "设备已签到";
            case "check_out": return "设备已归还";
            default: return "预约状态更新";
        }
    }

    private String buildContent(String action, String equipName, String comment) {
        String base;
        if (action == null) {
            base = "系统通知";
        } else {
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
                case "check_in":
                    base = "您已签到使用「" + equipName + "」";
                    break;
                case "check_out":
                    base = "您已归还「" + equipName + "」";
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
}
