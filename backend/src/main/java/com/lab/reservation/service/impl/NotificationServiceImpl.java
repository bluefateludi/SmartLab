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

    @Override
    public PageResult<NotificationVO> getNotifications(Long userId, int page, int size) {
        LambdaQueryWrapper<OrderEvent> queryWrapper = new LambdaQueryWrapper<OrderEvent>()
                .eq(OrderEvent::getUserId, userId)
                .orderByDesc(OrderEvent::getTimestamp);

        Page<OrderEvent> eventPage = orderEventMapper.selectPage(
                new Page<>(page, size), queryWrapper);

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
        LambdaQueryWrapper<OrderEvent> queryWrapper = new LambdaQueryWrapper<OrderEvent>()
                .eq(OrderEvent::getUserId, userId)
                .isNull(OrderEvent::getReadAt);
        Long count = orderEventMapper.selectCount(queryWrapper);
        return count != null ? count : 0;
    }

    @Override
    public void markAsRead(Long userId, Long notificationId) {
        LambdaUpdateWrapper<OrderEvent> updateWrapper = new LambdaUpdateWrapper<OrderEvent>()
                .eq(OrderEvent::getId, notificationId)
                .eq(OrderEvent::getUserId, userId)
                .isNull(OrderEvent::getReadAt)
                .set(OrderEvent::getReadAt, LocalDateTime.now());
        orderEventMapper.update(null, updateWrapper);
    }

    @Override
    public void markAllAsRead(Long userId) {
        LambdaUpdateWrapper<OrderEvent> updateWrapper = new LambdaUpdateWrapper<OrderEvent>()
                .eq(OrderEvent::getUserId, userId)
                .isNull(OrderEvent::getReadAt)
                .set(OrderEvent::getReadAt, LocalDateTime.now());
        orderEventMapper.update(null, updateWrapper);
    }

    private String mapActionToType(String action) {
        if (action == null) return "system";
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
                return "system";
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
            case "check-in": return "设备已签到";
            case "check-out": return "设备已归还";
            case "lock": return "设备已锁定";
            case "unlock": return "设备已解锁";
            case "modify": return "预约已修改";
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
        }
        if (comment != null && !comment.isEmpty()) {
            base += "。备注: " + comment;
        }
        return base;
    }
}
