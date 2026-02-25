package com.lab.reservation.service.impl;

import com.lab.reservation.entity.*;
import com.lab.reservation.mapper.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationProjector unit tests")
class NotificationProjectorTest {

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private NotificationSubscriptionMapper notificationSubscriptionMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private EquipmentMapper equipmentMapper;

    @InjectMocks
    private NotificationProjector notificationProjector;

    @Test
    @DisplayName("project - sends notification to reservation user and subscribed admin")
    void project_success() {
        OrderEvent event = new OrderEvent();
        event.setId(1L);
        event.setReservationId(10L);
        event.setUserId(3L);
        event.setAction("approve");
        event.setComment("ok");
        event.setOperator("TestOperator");
        event.setTimestamp(LocalDateTime.now());

        User admin = new User();
        admin.setId(1L);
        admin.setRole("admin");
        admin.setStatus("active");
        when(userMapper.selectList(any())).thenReturn(Collections.singletonList(admin));

        // Admin has an enabled subscription; owner has no subscription record (default enabled)
        NotificationSubscription adminSub = new NotificationSubscription();
        adminSub.setUserId(1L);
        adminSub.setEventType("approve");
        adminSub.setEnabled(true);
        when(notificationSubscriptionMapper.selectList(any()))
                .thenReturn(Collections.singletonList(adminSub));

        Reservation reservation = new Reservation();
        reservation.setId(10L);
        reservation.setEquipmentId(20L);
        when(reservationMapper.selectById(10L)).thenReturn(reservation);

        Equipment equipment = new Equipment();
        equipment.setId(20L);
        equipment.setName("Oscilloscope");
        when(equipmentMapper.selectById(20L)).thenReturn(equipment);

        notificationProjector.project(event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper, times(2)).insert(captor.capture());
        List<Notification> notifications = captor.getAllValues();
        List<Long> deliveredUserIds = notifications.stream()
                .map(Notification::getUserId)
                .collect(Collectors.toList());
        assertTrue(deliveredUserIds.containsAll(Arrays.asList(3L, 1L)));

        Notification ownerNotification = notifications.stream()
                .filter(n -> n.getUserId().equals(3L)).findFirst().orElseThrow();
        assertTrue(ownerNotification.getContent().contains("您"));

        Notification adminNotification = notifications.stream()
                .filter(n -> n.getUserId().equals(1L)).findFirst().orElseThrow();
        assertTrue(adminNotification.getContent().contains("TestOperator"));
        assertFalse(adminNotification.getContent().contains("您"));
        assertTrue(adminNotification.getTitle().contains("TestOperator"));
    }

    @Test
    @DisplayName("project - uses batch query for subscriptions instead of per-user queries")
    void project_batchSubscriptionQuery() {
        OrderEvent event = new OrderEvent();
        event.setId(10L);
        event.setReservationId(100L);
        event.setUserId(50L);
        event.setAction("submit");
        event.setOperator("Tester");
        event.setTimestamp(LocalDateTime.now());

        User admin1 = new User();
        admin1.setId(1L);
        admin1.setRole("admin");
        admin1.setStatus("active");
        User admin2 = new User();
        admin2.setId(2L);
        admin2.setRole("admin");
        admin2.setStatus("active");
        User admin3 = new User();
        admin3.setId(3L);
        admin3.setRole("admin");
        admin3.setStatus("active");
        when(userMapper.selectList(any())).thenReturn(Arrays.asList(admin1, admin2, admin3));

        // admin1 subscribed, admin2 disabled, admin3 no record (default: not subscribed)
        NotificationSubscription sub1 = new NotificationSubscription();
        sub1.setUserId(1L);
        sub1.setEventType("submit");
        sub1.setEnabled(true);
        NotificationSubscription sub2 = new NotificationSubscription();
        sub2.setUserId(2L);
        sub2.setEventType("submit");
        sub2.setEnabled(false);
        when(notificationSubscriptionMapper.selectList(any()))
                .thenReturn(Arrays.asList(sub1, sub2));

        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setEquipmentId(200L);
        when(reservationMapper.selectById(100L)).thenReturn(reservation);

        Equipment equipment = new Equipment();
        equipment.setId(200L);
        equipment.setName("TestEquip");
        when(equipmentMapper.selectById(200L)).thenReturn(equipment);

        notificationProjector.project(event);

        // Only 1 batch selectList call on subscriptionMapper (not N calls)
        verify(notificationSubscriptionMapper, times(1)).selectList(any());
        verify(notificationSubscriptionMapper, never()).selectOne(any());

        // Owner (50) + admin1 (1) = 2 notifications; admin2 disabled, admin3 no record
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper, times(2)).insert(captor.capture());
        List<Long> deliveredUserIds = captor.getAllValues().stream()
                .map(Notification::getUserId)
                .collect(Collectors.toList());
        assertTrue(deliveredUserIds.contains(50L), "owner should receive notification");
        assertTrue(deliveredUserIds.contains(1L), "subscribed admin should receive notification");
        assertFalse(deliveredUserIds.contains(2L), "disabled admin should NOT receive notification");
        assertFalse(deliveredUserIds.contains(3L), "unsubscribed admin should NOT receive notification");
    }

    @Test
    @DisplayName("project - ignores duplicate delivery errors to stay idempotent")
    void project_idempotent() {
        OrderEvent event = new OrderEvent();
        event.setId(2L);
        event.setReservationId(11L);
        event.setUserId(3L);
        event.setAction("submit");
        event.setComment("提交预约申请");
        event.setOperator("TestOperator");
        event.setTimestamp(LocalDateTime.now());

        when(userMapper.selectList(any())).thenReturn(Collections.emptyList());
        // No subscription record for owner -> default enabled
        when(notificationSubscriptionMapper.selectList(any())).thenReturn(Collections.emptyList());

        Reservation reservation = new Reservation();
        reservation.setId(11L);
        reservation.setEquipmentId(21L);
        when(reservationMapper.selectById(11L)).thenReturn(reservation);

        Equipment equipment = new Equipment();
        equipment.setId(21L);
        equipment.setName("Microscope");
        when(equipmentMapper.selectById(21L)).thenReturn(equipment);

        doThrow(new DuplicateKeyException("duplicate")).when(notificationMapper).insert(any(Notification.class));

        assertDoesNotThrow(() -> notificationProjector.project(event));
        verify(notificationMapper, times(1)).insert(any(Notification.class));
    }

    @Test
    @DisplayName("project - null operator falls back to default name for admin notification")
    void project_nullOperator_usesDefault() {
        OrderEvent event = new OrderEvent();
        event.setId(3L);
        event.setReservationId(12L);
        event.setUserId(5L);
        event.setAction("submit");
        event.setTimestamp(LocalDateTime.now());
        // operator intentionally not set (null)

        User admin = new User();
        admin.setId(1L);
        admin.setRole("admin");
        admin.setStatus("active");
        when(userMapper.selectList(any())).thenReturn(Collections.singletonList(admin));

        // Batch: admin subscription enabled, owner has no record (default enabled)
        NotificationSubscription adminSub = new NotificationSubscription();
        adminSub.setUserId(1L);
        adminSub.setEventType("submit");
        adminSub.setEnabled(true);
        when(notificationSubscriptionMapper.selectList(any()))
                .thenReturn(Collections.singletonList(adminSub));

        Reservation reservation = new Reservation();
        reservation.setId(12L);
        reservation.setEquipmentId(22L);
        when(reservationMapper.selectById(12L)).thenReturn(reservation);

        Equipment equipment = new Equipment();
        equipment.setId(22L);
        equipment.setName("Spectrometer");
        when(equipmentMapper.selectById(22L)).thenReturn(equipment);

        notificationProjector.project(event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper, times(2)).insert(captor.capture());

        Notification adminNotification = captor.getAllValues().stream()
                .filter(n -> n.getUserId().equals(1L)).findFirst().orElseThrow();
        assertTrue(adminNotification.getContent().contains("未知用户"));
    }

    @Test
    @DisplayName("project - truncates content exceeding 500 characters")
    void project_truncatesLongContent() {
        String longComment = "A".repeat(600);

        OrderEvent event = new OrderEvent();
        event.setId(4L);
        event.setReservationId(13L);
        event.setUserId(5L);
        event.setAction("approve");
        event.setComment(longComment);
        event.setOperator("Tester");
        event.setTimestamp(LocalDateTime.now());

        when(userMapper.selectList(any())).thenReturn(Collections.emptyList());
        // No subscription record for owner -> default enabled
        when(notificationSubscriptionMapper.selectList(any())).thenReturn(Collections.emptyList());

        Reservation reservation = new Reservation();
        reservation.setId(13L);
        reservation.setEquipmentId(23L);
        when(reservationMapper.selectById(13L)).thenReturn(reservation);

        Equipment equipment = new Equipment();
        equipment.setId(23L);
        equipment.setName("Centrifuge");
        when(equipmentMapper.selectById(23L)).thenReturn(equipment);

        notificationProjector.project(event);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper, times(1)).insert(captor.capture());

        Notification notification = captor.getValue();
        assertTrue(notification.getContent().length() <= 500,
                "content must not exceed 500 characters, was " + notification.getContent().length());
        assertTrue(notification.getContent().endsWith("..."));
        assertTrue(notification.getTitle().length() <= 100,
                "title must not exceed 100 characters, was " + notification.getTitle().length());
    }

    @Test
    @DisplayName("project - owner with disabled subscription does not receive notification")
    void project_ownerDisabledSubscription() {
        OrderEvent event = new OrderEvent();
        event.setId(5L);
        event.setReservationId(14L);
        event.setUserId(7L);
        event.setAction("approve");
        event.setOperator("Admin");
        event.setTimestamp(LocalDateTime.now());

        when(userMapper.selectList(any())).thenReturn(Collections.emptyList());

        // Owner explicitly disabled
        NotificationSubscription ownerSub = new NotificationSubscription();
        ownerSub.setUserId(7L);
        ownerSub.setEventType("approve");
        ownerSub.setEnabled(false);
        when(notificationSubscriptionMapper.selectList(any()))
                .thenReturn(Collections.singletonList(ownerSub));

        notificationProjector.project(event);

        // No recipients -> no inserts
        verify(notificationMapper, never()).insert(any(Notification.class));
    }

    @Test
    @DisplayName("project - swallows exceptions without propagating")
    void project_swallowsExceptions() {
        OrderEvent event = new OrderEvent();
        event.setId(99L);
        event.setReservationId(100L);
        event.setUserId(10L);
        event.setAction("approve");
        event.setOperator("Admin");
        event.setTimestamp(LocalDateTime.now());

        when(userMapper.selectList(any())).thenThrow(new RuntimeException("DB connection lost"));

        assertDoesNotThrow(() -> notificationProjector.project(event));
    }
}
