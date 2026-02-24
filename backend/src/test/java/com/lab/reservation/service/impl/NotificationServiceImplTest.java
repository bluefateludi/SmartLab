package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.reservation.common.PageResult;
import com.lab.reservation.entity.Equipment;
import com.lab.reservation.entity.OrderEvent;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.mapper.EquipmentMapper;
import com.lab.reservation.mapper.OrderEventMapper;
import com.lab.reservation.mapper.ReservationMapper;
import com.lab.reservation.vo.NotificationVO;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationServiceImpl unit tests")
class NotificationServiceImplTest {

    @Mock
    private OrderEventMapper orderEventMapper;

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private EquipmentMapper equipmentMapper;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @BeforeAll
    static void initMybatisPlusLambdaCache() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(configuration, "");
        TableInfoHelper.initTableInfo(assistant, OrderEvent.class);
        TableInfoHelper.initTableInfo(assistant, Reservation.class);
        TableInfoHelper.initTableInfo(assistant, Equipment.class);
    }

    // ---- getNotifications ----

    @Test
    @DisplayName("getNotifications - returns empty page when user has no reservations")
    void getNotifications_noReservations() {
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 1, 10);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
        assertTrue(result.getRecords().isEmpty());
        assertEquals(1, result.getPage());
        assertEquals(10, result.getSize());
    }

    @Test
    @DisplayName("getNotifications - returns notifications with correct read status")
    void getNotifications_withReadStatus() {
        // User has one reservation
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(reservation));

        // Two order events: one read, one unread
        OrderEvent readEvent = new OrderEvent();
        readEvent.setId(10L);
        readEvent.setReservationId(100L);
        readEvent.setAction("approve");
        readEvent.setTimestamp(LocalDateTime.of(2026, 2, 24, 10, 0));
        readEvent.setReadAt(LocalDateTime.of(2026, 2, 24, 11, 0));

        OrderEvent unreadEvent = new OrderEvent();
        unreadEvent.setId(11L);
        unreadEvent.setReservationId(100L);
        unreadEvent.setAction("submit");
        unreadEvent.setTimestamp(LocalDateTime.of(2026, 2, 24, 9, 0));
        unreadEvent.setReadAt(null);

        Page<OrderEvent> eventPage = new Page<>(1, 10);
        eventPage.setRecords(Arrays.asList(readEvent, unreadEvent));
        eventPage.setTotal(2);
        eventPage.setPages(1);
        when(orderEventMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(eventPage);

        // Reservation lookup for context
        when(reservationMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(reservation));

        // Equipment lookup for name
        Equipment equipment = new Equipment();
        equipment.setId(200L);
        equipment.setName("Oscilloscope");
        when(equipmentMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(equipment));

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 1, 10);

        assertNotNull(result);
        assertEquals(2, result.getTotal());
        assertEquals(2, result.getRecords().size());

        // First record (readEvent - approve, read)
        NotificationVO readVO = result.getRecords().get(0);
        assertEquals(10L, readVO.getId());
        assertTrue(readVO.isRead());
        assertEquals("review", readVO.getType());
        assertEquals(100L, readVO.getReservationId());

        // Second record (unreadEvent - submit, unread)
        NotificationVO unreadVO = result.getRecords().get(1);
        assertEquals(11L, unreadVO.getId());
        assertFalse(unreadVO.isRead());
        assertEquals("reservation", unreadVO.getType());
    }

    @Test
    @DisplayName("getNotifications - builds correct title and content for each action type")
    void getNotifications_actionMapping() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(reservation));

        OrderEvent event = new OrderEvent();
        event.setId(10L);
        event.setReservationId(100L);
        event.setAction("reject");
        event.setComment("Equipment under maintenance");
        event.setTimestamp(LocalDateTime.now());
        event.setReadAt(null);

        Page<OrderEvent> eventPage = new Page<>(1, 10);
        eventPage.setRecords(Collections.singletonList(event));
        eventPage.setTotal(1);
        eventPage.setPages(1);
        when(orderEventMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(eventPage);

        when(reservationMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(reservation));

        Equipment equipment = new Equipment();
        equipment.setId(200L);
        equipment.setName("Microscope");
        when(equipmentMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(equipment));

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 1, 10);

        NotificationVO vo = result.getRecords().get(0);
        assertEquals("review", vo.getType());
        assertTrue(vo.getTitle().contains("拒绝"));
        assertTrue(vo.getContent().contains("Microscope"));
        assertTrue(vo.getContent().contains("Equipment under maintenance"));
    }

    @Test
    @DisplayName("getNotifications - pagination parameters passed correctly")
    void getNotifications_pagination() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(reservation));

        Page<OrderEvent> eventPage = new Page<>(2, 5);
        eventPage.setRecords(Collections.emptyList());
        eventPage.setTotal(8);
        eventPage.setPages(2);
        when(orderEventMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(eventPage);

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 2, 5);

        assertNotNull(result);
        assertEquals(8, result.getTotal());
        assertEquals(2, result.getPage());
        assertEquals(5, result.getSize());
        assertEquals(2, result.getPages());
    }

    // ---- getUnreadCount ----

    @Test
    @DisplayName("getUnreadCount - returns 0 when user has no reservations")
    void getUnreadCount_noReservations() {
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        long count = notificationService.getUnreadCount(1L);

        assertEquals(0, count);
        verify(orderEventMapper, never()).selectCount(any());
    }

    @Test
    @DisplayName("getUnreadCount - counts only events where readAt is null")
    void getUnreadCount_countsUnread() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(reservation));

        when(orderEventMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(3L);

        long count = notificationService.getUnreadCount(1L);

        assertEquals(3, count);
    }

    @Test
    @DisplayName("getUnreadCount - handles null selectCount result")
    void getUnreadCount_nullResult() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(reservation));

        when(orderEventMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(null);

        long count = notificationService.getUnreadCount(1L);

        assertEquals(0, count);
    }

    // ---- markAsRead ----

    @Test
    @DisplayName("markAsRead - updates readAt for specific event belonging to user")
    void markAsRead_success() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(reservation));

        when(orderEventMapper.update(isNull(), any(LambdaUpdateWrapper.class)))
                .thenReturn(1);

        notificationService.markAsRead(1L, 10L);

        verify(orderEventMapper).update(isNull(), any(LambdaUpdateWrapper.class));
    }

    @Test
    @DisplayName("markAsRead - does nothing when user has no reservations")
    void markAsRead_noReservations() {
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        notificationService.markAsRead(1L, 10L);

        verify(orderEventMapper, never()).update(any(), any());
    }

    // ---- markAllAsRead ----

    @Test
    @DisplayName("markAllAsRead - updates readAt for all unread events of user")
    void markAllAsRead_success() {
        Reservation res1 = new Reservation();
        res1.setId(100L);
        Reservation res2 = new Reservation();
        res2.setId(101L);
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(res1, res2));

        when(orderEventMapper.update(isNull(), any(LambdaUpdateWrapper.class)))
                .thenReturn(5);

        notificationService.markAllAsRead(1L);

        verify(orderEventMapper).update(isNull(), any(LambdaUpdateWrapper.class));
    }

    @Test
    @DisplayName("markAllAsRead - does nothing when user has no reservations")
    void markAllAsRead_noReservations() {
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        notificationService.markAllAsRead(1L);

        verify(orderEventMapper, never()).update(any(), any());
    }

    // ---- action type mapping ----

    @Test
    @DisplayName("getNotifications - maps cancel action to reservation type")
    void getNotifications_cancelActionType() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(reservation));

        OrderEvent event = new OrderEvent();
        event.setId(10L);
        event.setReservationId(100L);
        event.setAction("cancel");
        event.setTimestamp(LocalDateTime.now());

        Page<OrderEvent> eventPage = new Page<>(1, 10);
        eventPage.setRecords(Collections.singletonList(event));
        eventPage.setTotal(1);
        eventPage.setPages(1);
        when(orderEventMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(eventPage);

        when(reservationMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(reservation));

        Equipment equipment = new Equipment();
        equipment.setId(200L);
        equipment.setName("Laser");
        when(equipmentMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(equipment));

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 1, 10);

        NotificationVO vo = result.getRecords().get(0);
        assertEquals("reservation", vo.getType());
        assertEquals("预约已取消", vo.getTitle());
    }

    @Test
    @DisplayName("getNotifications - maps unknown action to system type")
    void getNotifications_unknownActionType() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(reservation));

        OrderEvent event = new OrderEvent();
        event.setId(10L);
        event.setReservationId(100L);
        event.setAction("custom_action");
        event.setTimestamp(LocalDateTime.now());

        Page<OrderEvent> eventPage = new Page<>(1, 10);
        eventPage.setRecords(Collections.singletonList(event));
        eventPage.setTotal(1);
        eventPage.setPages(1);
        when(orderEventMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(eventPage);

        when(reservationMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(reservation));

        Equipment equipment = new Equipment();
        equipment.setId(200L);
        equipment.setName("Spectrometer");
        when(equipmentMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(equipment));

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 1, 10);

        NotificationVO vo = result.getRecords().get(0);
        assertEquals("system", vo.getType());
    }

    @Test
    @DisplayName("getNotifications - handles null action gracefully")
    void getNotifications_nullAction() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
        when(reservationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.singletonList(reservation));

        OrderEvent event = new OrderEvent();
        event.setId(10L);
        event.setReservationId(100L);
        event.setAction(null);
        event.setTimestamp(LocalDateTime.now());

        Page<OrderEvent> eventPage = new Page<>(1, 10);
        eventPage.setRecords(Collections.singletonList(event));
        eventPage.setTotal(1);
        eventPage.setPages(1);
        when(orderEventMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(eventPage);

        when(reservationMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(reservation));

        Equipment equipment = new Equipment();
        equipment.setId(200L);
        equipment.setName("Spectrometer");
        when(equipmentMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(equipment));

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 1, 10);

        NotificationVO vo = result.getRecords().get(0);
        assertEquals("system", vo.getType());
        assertEquals("系统通知", vo.getTitle());
    }
}
