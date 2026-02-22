package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.reservation.common.BusinessException;
import com.lab.reservation.common.ErrorCode;
import com.lab.reservation.common.PageResult;
import com.lab.reservation.dto.UsageDTO;
import com.lab.reservation.entity.*;
import com.lab.reservation.mapper.*;
import com.lab.reservation.security.LoginUser;
import com.lab.reservation.service.OrderService;
import com.lab.reservation.service.SseService;
import com.lab.reservation.vo.RealtimeStatusVO;
import com.lab.reservation.vo.UsageVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UsageServiceImpl unit tests")
class UsageServiceImplTest {

    @Mock
    private UsageRecordMapper usageRecordMapper;

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private EquipmentMapper equipmentMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private CreditRecordMapper creditRecordMapper;

    @Mock
    private OrderService orderService;

    @Mock
    private SseService sseService;

    @InjectMocks
    private UsageServiceImpl usageService;

    private User testUser;
    private Equipment testEquipment;
    private Reservation approvedReservation;
    private Reservation inUseReservation;
    private UsageRecord testUsageRecord;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("admin");
        testUser.setRealName("Test User");
        testUser.setRole("admin");
        testUser.setCreditScore(100);
        testUser.setStatus("active");

        // Set up SecurityContext for IDOR checks
        LoginUser loginUser = new LoginUser(testUser);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);

        testEquipment = new Equipment();
        testEquipment.setId(1L);
        testEquipment.setName("Oscilloscope");
        testEquipment.setLabId(1L);
        testEquipment.setStatus("available");

        approvedReservation = new Reservation();
        approvedReservation.setId(1L);
        approvedReservation.setUserId(1L);
        approvedReservation.setEquipmentId(1L);
        approvedReservation.setDate(LocalDate.of(2026, 3, 1));
        approvedReservation.setStartTime("09:00");
        approvedReservation.setEndTime("10:00");
        approvedReservation.setStatus("approved");

        inUseReservation = new Reservation();
        inUseReservation.setId(2L);
        inUseReservation.setUserId(1L);
        inUseReservation.setEquipmentId(1L);
        inUseReservation.setDate(LocalDate.of(2026, 3, 1));
        inUseReservation.setStartTime("09:00");
        inUseReservation.setEndTime("10:00");
        inUseReservation.setStatus("in-use");

        testUsageRecord = new UsageRecord();
        testUsageRecord.setId(1L);
        testUsageRecord.setReservationId(2L);
        testUsageRecord.setEquipmentId(1L);
        testUsageRecord.setUserId(1L);
        testUsageRecord.setCheckInTime(LocalDateTime.of(2026, 3, 1, 9, 0));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // ---- getUsageRecords ----

    @Test
    @DisplayName("getUsageRecords - returns paginated results")
    void getUsageRecords_success() {
        Page<UsageRecord> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(testUsageRecord));
        page.setTotal(1);
        page.setPages(1);

        when(usageRecordMapper.selectPage(any(Page.class), any())).thenReturn(page);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        PageResult<UsageVO> result = usageService.getUsageRecords(1, 10, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("Oscilloscope", result.getRecords().get(0).getEquipmentName());
        assertEquals("Test User", result.getRecords().get(0).getUserName());
    }

    @Test
    @DisplayName("getUsageRecords - with equipmentId filter")
    void getUsageRecords_withFilter() {
        Page<UsageRecord> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(testUsageRecord));
        page.setTotal(1);
        page.setPages(1);

        when(usageRecordMapper.selectPage(any(Page.class), any())).thenReturn(page);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        PageResult<UsageVO> result = usageService.getUsageRecords(1, 10, 1L);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    // ---- submitAction - check-in ----

    @Test
    @DisplayName("submitAction - check-in success")
    void submitAction_checkIn_success() {
        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(1L);
        request.setAction("check-in");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(1L)).thenReturn(approvedReservation);
        when(usageRecordMapper.insert(any(UsageRecord.class))).thenReturn(1);
        when(reservationMapper.update(any(Reservation.class), any())).thenReturn(1);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(equipmentMapper.updateById(any(Equipment.class))).thenReturn(1);
        // For SSE broadcast -> getRealtimeStatus
        when(equipmentMapper.selectList(any())).thenReturn(Collections.singletonList(testEquipment));
        when(reservationMapper.selectOne(any())).thenReturn(null);

        assertDoesNotThrow(() -> usageService.submitAction(1L, request));

        verify(reservationMapper).update(argThat(r -> "in-use".equals(r.getStatus())), any());
        verify(equipmentMapper).updateById(argThat(e -> "in-use".equals(e.getStatus())));
        verify(orderService).addEvent(eq(1L), eq("check-in"), eq("Test User"), anyString());
        verify(sseService).broadcast(any());
    }

    @Test
    @DisplayName("submitAction - check-in non-approved reservation throws RESERVATION_PROCESSED")
    void submitAction_checkIn_nonApproved() {
        approvedReservation.setStatus("pending");

        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(1L);
        request.setAction("check-in");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(1L)).thenReturn(approvedReservation);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> usageService.submitAction(1L, request));
        assertEquals(ErrorCode.RESERVATION_PROCESSED.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("submitAction - check-in null reservation throws RESERVATION_PROCESSED")
    void submitAction_checkIn_nullReservation() {
        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(999L);
        request.setAction("check-in");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(999L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> usageService.submitAction(1L, request));
        assertEquals(ErrorCode.RESERVATION_PROCESSED.getCode(), ex.getCode());
    }

    // ---- submitAction - check-out ----

    @Test
    @DisplayName("submitAction - check-out success with normal condition")
    void submitAction_checkOut_normalCondition() {
        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(2L);
        request.setAction("check-out");
        request.setCondition("normal");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(2L)).thenReturn(inUseReservation);
        when(usageRecordMapper.selectOne(any())).thenReturn(testUsageRecord);
        when(usageRecordMapper.updateById(any(UsageRecord.class))).thenReturn(1);
        when(reservationMapper.update(any(Reservation.class), any())).thenReturn(1);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(equipmentMapper.updateById(any(Equipment.class))).thenReturn(1);
        // For SSE broadcast -> getRealtimeStatus
        when(equipmentMapper.selectList(any())).thenReturn(Collections.singletonList(testEquipment));
        when(reservationMapper.selectOne(any())).thenReturn(null);

        assertDoesNotThrow(() -> usageService.submitAction(1L, request));

        verify(reservationMapper).update(argThat(r -> "completed".equals(r.getStatus())), any());
        verify(equipmentMapper).updateById(argThat(e -> "available".equals(e.getStatus())));
        verify(creditRecordMapper, never()).insert(any());
    }

    @Test
    @DisplayName("submitAction - check-out with damaged condition deducts 20 credit")
    void submitAction_checkOut_damagedCondition() {
        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(2L);
        request.setAction("check-out");
        request.setCondition("damaged");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(2L)).thenReturn(inUseReservation);
        when(usageRecordMapper.selectOne(any())).thenReturn(testUsageRecord);
        when(usageRecordMapper.updateById(any(UsageRecord.class))).thenReturn(1);
        when(reservationMapper.update(any(Reservation.class), any())).thenReturn(1);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(equipmentMapper.updateById(any(Equipment.class))).thenReturn(1);
        when(creditRecordMapper.insert(any(CreditRecord.class))).thenReturn(1);
        when(userMapper.updateById(any(User.class))).thenReturn(1);
        // For SSE broadcast -> getRealtimeStatus
        when(equipmentMapper.selectList(any())).thenReturn(Collections.singletonList(testEquipment));
        when(reservationMapper.selectOne(any())).thenReturn(null);

        assertDoesNotThrow(() -> usageService.submitAction(1L, request));

        verify(creditRecordMapper).insert(argThat(cr ->
                cr.getChange() == -20 && cr.getUserId().equals(1L)
        ));
        verify(userMapper).updateById(argThat(u -> u.getCreditScore() == 80));
    }

    @Test
    @DisplayName("submitAction - check-out with lost condition deducts 50 credit")
    void submitAction_checkOut_lostCondition() {
        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(2L);
        request.setAction("check-out");
        request.setCondition("lost");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(2L)).thenReturn(inUseReservation);
        when(usageRecordMapper.selectOne(any())).thenReturn(testUsageRecord);
        when(usageRecordMapper.updateById(any(UsageRecord.class))).thenReturn(1);
        when(reservationMapper.update(any(Reservation.class), any())).thenReturn(1);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(equipmentMapper.updateById(any(Equipment.class))).thenReturn(1);
        when(creditRecordMapper.insert(any(CreditRecord.class))).thenReturn(1);
        when(userMapper.updateById(any(User.class))).thenReturn(1);
        // For SSE broadcast -> getRealtimeStatus
        when(equipmentMapper.selectList(any())).thenReturn(Collections.singletonList(testEquipment));
        when(reservationMapper.selectOne(any())).thenReturn(null);

        assertDoesNotThrow(() -> usageService.submitAction(1L, request));

        verify(creditRecordMapper).insert(argThat(cr -> cr.getChange() == -50));
        verify(userMapper).updateById(argThat(u -> u.getCreditScore() == 50));
    }

    @Test
    @DisplayName("submitAction - check-out non-inuse reservation throws RESERVATION_PROCESSED")
    void submitAction_checkOut_nonInUse() {
        approvedReservation.setStatus("approved");

        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(1L);
        request.setAction("check-out");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(1L)).thenReturn(approvedReservation);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> usageService.submitAction(1L, request));
        assertEquals(ErrorCode.RESERVATION_PROCESSED.getCode(), ex.getCode());
    }

    // ---- submitAction - lock ----

    @Test
    @DisplayName("submitAction - lock success")
    void submitAction_lock_success() {
        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(1L);
        request.setAction("lock");
        request.setRemark("Maintenance needed");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(1L)).thenReturn(approvedReservation);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(equipmentMapper.updateById(any(Equipment.class))).thenReturn(1);
        // For SSE broadcast -> getRealtimeStatus
        when(equipmentMapper.selectList(any())).thenReturn(Collections.singletonList(testEquipment));
        when(reservationMapper.selectOne(any())).thenReturn(null);

        assertDoesNotThrow(() -> usageService.submitAction(1L, request));

        verify(equipmentMapper).updateById(argThat(e -> "locked".equals(e.getStatus())));
        verify(orderService).addEvent(eq(1L), eq("lock"), eq("Test User"), eq("Maintenance needed"));
    }

    @Test
    @DisplayName("submitAction - lock with null remark uses default message")
    void submitAction_lock_nullRemark() {
        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(1L);
        request.setAction("lock");
        request.setRemark(null);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(1L)).thenReturn(approvedReservation);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(equipmentMapper.updateById(any(Equipment.class))).thenReturn(1);
        when(equipmentMapper.selectList(any())).thenReturn(Collections.singletonList(testEquipment));
        when(reservationMapper.selectOne(any())).thenReturn(null);

        assertDoesNotThrow(() -> usageService.submitAction(1L, request));
        verify(orderService).addEvent(eq(1L), eq("lock"), eq("Test User"), anyString());
    }

    @Test
    @DisplayName("submitAction - lock reservation not found throws NOT_FOUND")
    void submitAction_lock_notFound() {
        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(999L);
        request.setAction("lock");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(999L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> usageService.submitAction(1L, request));
        assertEquals(ErrorCode.NOT_FOUND.getCode(), ex.getCode());
    }

    // ---- submitAction - unlock ----

    @Test
    @DisplayName("submitAction - unlock success")
    void submitAction_unlock_success() {
        testEquipment.setStatus("locked");

        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(1L);
        request.setAction("unlock");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(1L)).thenReturn(approvedReservation);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(equipmentMapper.updateById(any(Equipment.class))).thenReturn(1);
        when(equipmentMapper.selectList(any())).thenReturn(Collections.singletonList(testEquipment));
        when(reservationMapper.selectOne(any())).thenReturn(null);

        assertDoesNotThrow(() -> usageService.submitAction(1L, request));

        verify(equipmentMapper).updateById(argThat(e -> "available".equals(e.getStatus())));
    }

    @Test
    @DisplayName("submitAction - unlock not found throws NOT_FOUND")
    void submitAction_unlock_notFound() {
        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(999L);
        request.setAction("unlock");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(reservationMapper.selectById(999L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> usageService.submitAction(1L, request));
        assertEquals(ErrorCode.NOT_FOUND.getCode(), ex.getCode());
    }

    // ---- submitAction - invalid action ----

    @Test
    @DisplayName("submitAction - invalid action throws BAD_REQUEST")
    void submitAction_invalidAction() {
        UsageDTO.ActionRequest request = new UsageDTO.ActionRequest();
        request.setReservationId(1L);
        request.setAction("invalid");

        when(userMapper.selectById(1L)).thenReturn(testUser);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> usageService.submitAction(1L, request));
        assertEquals(ErrorCode.BAD_REQUEST.getCode(), ex.getCode());
    }

    // ---- getRealtimeStatus ----

    @Test
    @DisplayName("getRealtimeStatus - returns status for all equipment")
    void getRealtimeStatus_allEquipment() {
        when(equipmentMapper.selectList(any())).thenReturn(Collections.singletonList(testEquipment));
        when(reservationMapper.selectOne(any())).thenReturn(null);

        List<RealtimeStatusVO> result = usageService.getRealtimeStatus(null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Oscilloscope", result.get(0).getEquipmentName());
        assertEquals("available", result.get(0).getStatus());
        assertNull(result.get(0).getCurrentUser());
    }

    @Test
    @DisplayName("getRealtimeStatus - shows current user for in-use equipment")
    void getRealtimeStatus_inUseEquipment() {
        testEquipment.setStatus("in-use");

        when(equipmentMapper.selectList(any())).thenReturn(Collections.singletonList(testEquipment));
        when(reservationMapper.selectOne(any())).thenReturn(inUseReservation);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        List<RealtimeStatusVO> result = usageService.getRealtimeStatus(null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test User", result.get(0).getCurrentUser());
        assertEquals("10:00", result.get(0).getEstimatedEndTime());
    }

    @Test
    @DisplayName("getRealtimeStatus - with labId filter")
    void getRealtimeStatus_withLabFilter() {
        when(equipmentMapper.selectList(any())).thenReturn(Collections.singletonList(testEquipment));
        when(reservationMapper.selectOne(any())).thenReturn(null);

        List<RealtimeStatusVO> result = usageService.getRealtimeStatus(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
    }
}
