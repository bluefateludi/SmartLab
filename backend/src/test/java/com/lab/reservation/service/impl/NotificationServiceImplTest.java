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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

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
    @DisplayName("getNotifications - returns empty page when user has no events")
    void getNotifications_noEvents() {
        Page<OrderEvent> eventPage = new Page<>(1, 10);
        eventPage.setRecords(Collections.emptyList());
        eventPage.setTotal(0);
        eventPage.setPages(0);
        when(orderEventMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(eventPage);

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 1, 10);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
        assertTrue(result.getRecords().isEmpty());
        assertEquals(1, result.getPage());
        assertEquals(10, result.getSize());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaQueryWrapper<OrderEvent>> wrapperCaptor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(orderEventMapper).selectPage(any(Page.class), wrapperCaptor.capture());
        String sql = wrapperCaptor.getValue().getCustomSqlSegment();
        assertTrue(sql.contains("user_id"), "Query must filter by user_id");
    }

    @Test
    @DisplayName("getNotifications - returns notifications with correct read status")
    void getNotifications_withReadStatus() {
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

        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
        when(reservationMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(reservation));

        Equipment equipment = new Equipment();
        equipment.setId(200L);
        equipment.setName("Oscilloscope");
        when(equipmentMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(equipment));

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 1, 10);

        assertNotNull(result);
        assertEquals(2, result.getTotal());
        assertEquals(2, result.getRecords().size());

        NotificationVO readVO = result.getRecords().get(0);
        assertEquals(10L, readVO.getId());
        assertTrue(readVO.isRead());
        assertEquals("review", readVO.getType());
        assertEquals(100L, readVO.getReservationId());

        NotificationVO unreadVO = result.getRecords().get(1);
        assertEquals(11L, unreadVO.getId());
        assertFalse(unreadVO.isRead());
        assertEquals("reservation", unreadVO.getType());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaQueryWrapper<OrderEvent>> wrapperCaptor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(orderEventMapper).selectPage(any(Page.class), wrapperCaptor.capture());
        String sql = wrapperCaptor.getValue().getCustomSqlSegment();
        assertTrue(sql.contains("user_id"), "Query must filter by user_id");
    }

    @Test
    @DisplayName("getNotifications - builds correct title and content for each action type")
    void getNotifications_actionMapping() {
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

        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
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
    @DisplayName("getUnreadCount - counts only events where readAt is null for given userId")
    void getUnreadCount_countsUnread() {
        when(orderEventMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(3L);

        long count = notificationService.getUnreadCount(1L);

        assertEquals(3, count);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaQueryWrapper<OrderEvent>> wrapperCaptor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(orderEventMapper).selectCount(wrapperCaptor.capture());
        String sql = wrapperCaptor.getValue().getCustomSqlSegment();
        assertTrue(sql.contains("user_id"), "Query must filter by user_id");
        assertTrue(sql.contains("read_at"), "Query must filter by read_at IS NULL");
    }

    @Test
    @DisplayName("getUnreadCount - returns 0 when no unread events")
    void getUnreadCount_zeroUnread() {
        when(orderEventMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(0L);

        long count = notificationService.getUnreadCount(1L);

        assertEquals(0, count);
    }

    @Test
    @DisplayName("getUnreadCount - handles null selectCount result")
    void getUnreadCount_nullResult() {
        when(orderEventMapper.selectCount(any(LambdaQueryWrapper.class)))
                .thenReturn(null);

        long count = notificationService.getUnreadCount(1L);

        assertEquals(0, count);
    }

    // ---- markAsRead ----

    @Test
    @DisplayName("markAsRead - updates readAt for specific event belonging to user")
    void markAsRead_success() {
        when(orderEventMapper.update(isNull(), any(LambdaUpdateWrapper.class)))
                .thenReturn(1);

        notificationService.markAsRead(1L, 10L);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaUpdateWrapper<OrderEvent>> wrapperCaptor = ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
        verify(orderEventMapper).update(isNull(), wrapperCaptor.capture());
        String sql = wrapperCaptor.getValue().getCustomSqlSegment();
        assertTrue(sql.contains("user_id"), "Update must filter by user_id");
        assertTrue(sql.contains("id"), "Update must filter by notification id");
    }

    // ---- markAllAsRead ----

    @Test
    @DisplayName("markAllAsRead - updates readAt for all unread events of user")
    void markAllAsRead_success() {
        when(orderEventMapper.update(isNull(), any(LambdaUpdateWrapper.class)))
                .thenReturn(5);

        notificationService.markAllAsRead(1L);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<LambdaUpdateWrapper<OrderEvent>> wrapperCaptor = ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
        verify(orderEventMapper).update(isNull(), wrapperCaptor.capture());
        String sql = wrapperCaptor.getValue().getCustomSqlSegment();
        assertTrue(sql.contains("user_id"), "Update must filter by user_id");
        assertTrue(sql.contains("read_at"), "Update must filter by read_at IS NULL");
    }

    // ---- action type mapping ----

    @Test
    @DisplayName("getNotifications - maps cancel action to reservation type")
    void getNotifications_cancelActionType() {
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

        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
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

        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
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

        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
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

    @Test
    @DisplayName("getNotifications - maps check-in action to usage type")
    void getNotifications_checkInActionType() {
        OrderEvent event = new OrderEvent();
        event.setId(10L);
        event.setReservationId(100L);
        event.setAction("check-in");
        event.setTimestamp(LocalDateTime.now());

        Page<OrderEvent> eventPage = new Page<>(1, 10);
        eventPage.setRecords(Collections.singletonList(event));
        eventPage.setTotal(1);
        eventPage.setPages(1);
        when(orderEventMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(eventPage);

        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
        when(reservationMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(reservation));

        Equipment equipment = new Equipment();
        equipment.setId(200L);
        equipment.setName("Laser");
        when(equipmentMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(equipment));

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 1, 10);

        NotificationVO vo = result.getRecords().get(0);
        assertEquals("usage", vo.getType());
        assertEquals("设备已签到", vo.getTitle());
    }

    @Test
    @DisplayName("getNotifications - maps lock action to system type")
    void getNotifications_lockActionType() {
        OrderEvent event = new OrderEvent();
        event.setId(10L);
        event.setReservationId(100L);
        event.setAction("lock");
        event.setTimestamp(LocalDateTime.now());

        Page<OrderEvent> eventPage = new Page<>(1, 10);
        eventPage.setRecords(Collections.singletonList(event));
        eventPage.setTotal(1);
        eventPage.setPages(1);
        when(orderEventMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenReturn(eventPage);

        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setUserId(1L);
        reservation.setEquipmentId(200L);
        when(reservationMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(reservation));

        Equipment equipment = new Equipment();
        equipment.setId(200L);
        equipment.setName("Microscope");
        when(equipmentMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(equipment));

        PageResult<NotificationVO> result = notificationService.getNotifications(1L, 1, 10);

        NotificationVO vo = result.getRecords().get(0);
        assertEquals("system", vo.getType());
        assertEquals("设备已锁定", vo.getTitle());
        assertTrue(vo.getContent().contains("Microscope"));
    }
}
