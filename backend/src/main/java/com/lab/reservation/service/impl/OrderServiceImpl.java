package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.reservation.common.BusinessException;
import com.lab.reservation.common.ErrorCode;
import com.lab.reservation.entity.*;
import com.lab.reservation.mapper.*;
import com.lab.reservation.service.OrderService;
import com.lab.reservation.util.ConvertUtil;
import com.lab.reservation.vo.OrderEventVO;
import com.lab.reservation.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final ReservationMapper reservationMapper;
    private final OrderEventMapper orderEventMapper;
    private final UserMapper userMapper;
    private final EquipmentMapper equipmentMapper;
    private final NotificationProjector notificationProjector;

    @Override
    public OrderVO getOrder(Long reservationId) {
        return buildOrderVO(reservationId);
    }

    @Override
    public OrderVO getOrderByReservation(Long reservationId) {
        return buildOrderVO(reservationId);
    }

    @Override
    public void addEvent(Long reservationId, String action, String operator, String comment) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        OrderEvent event = new OrderEvent();
        event.setReservationId(reservationId);
        event.setUserId(reservation.getUserId());
        event.setAction(action);
        event.setOperator(operator);
        event.setComment(comment);
        event.setTimestamp(LocalDateTime.now());
        orderEventMapper.insert(event);
        notificationProjector.project(event);
    }

    private OrderVO buildOrderVO(Long reservationId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        OrderVO vo = new OrderVO();
        vo.setId(reservation.getId());
        vo.setReservationId(reservation.getId());
        vo.setUserId(reservation.getUserId());
        vo.setEquipmentId(reservation.getEquipmentId());
        vo.setStatus(reservation.getStatus());
        vo.setCreatedAt(ConvertUtil.formatDateTime(reservation.getCreatedAt()));

        // Enrich user name
        if (reservation.getUserId() != null) {
            User user = userMapper.selectById(reservation.getUserId());
            if (user != null) {
                vo.setUserName(user.getRealName());
            }
        }

        // Enrich equipment name
        if (reservation.getEquipmentId() != null) {
            Equipment equipment = equipmentMapper.selectById(reservation.getEquipmentId());
            if (equipment != null) {
                vo.setEquipmentName(equipment.getName());
            }
        }

        // Build timeline
        LambdaQueryWrapper<OrderEvent> eventWrapper = new LambdaQueryWrapper<>();
        eventWrapper.eq(OrderEvent::getReservationId, reservationId);
        eventWrapper.orderByAsc(OrderEvent::getTimestamp);
        List<OrderEvent> events = orderEventMapper.selectList(eventWrapper);

        List<OrderEventVO> timeline = events.stream().map(event -> {
            OrderEventVO evo = new OrderEventVO();
            evo.setAction(event.getAction());
            evo.setOperator(event.getOperator());
            evo.setComment(event.getComment());
            evo.setTimestamp(ConvertUtil.formatDateTime(event.getTimestamp()));
            return evo;
        }).collect(Collectors.toList());

        vo.setTimeline(timeline);
        return vo;
    }
}
