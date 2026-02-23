package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.reservation.common.BusinessException;
import com.lab.reservation.common.ErrorCode;
import com.lab.reservation.common.PageResult;
import com.lab.reservation.dto.ReservationDTO;
import com.lab.reservation.entity.*;
import com.lab.reservation.mapper.*;
import com.lab.reservation.security.LoginUser;
import com.lab.reservation.service.OrderService;
import com.lab.reservation.service.RuleService;
import com.lab.reservation.vo.ReservationVO;
import com.lab.reservation.vo.TimeSlotVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReservationServiceImpl unit tests")
class ReservationServiceImplTest {

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private EquipmentMapper equipmentMapper;

    @Mock
    private LabMapper labMapper;

    @Mock
    private RuleService ruleService;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private User testUser;
    private Equipment testEquipment;
    private Lab testLab;
    private Reservation testReservation;
    private ReservationRule testRule;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("student1");
        testUser.setRealName("Student One");
        testUser.setRole("student");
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

        testLab = new Lab();
        testLab.setId(1L);
        testLab.setName("Lab A");
        testLab.setStatus("open");
        testLab.setOpenTime("08:00");
        testLab.setCloseTime("22:00");

        testReservation = new Reservation();
        testReservation.setId(1L);
        testReservation.setUserId(1L);
        testReservation.setEquipmentId(1L);
        testReservation.setDate(LocalDate.now().plusDays(1));
        testReservation.setStartTime("09:00");
        testReservation.setEndTime("10:00");
        testReservation.setPurpose("Experiment");
        testReservation.setParticipants(2);
        testReservation.setStatus("pending");

        testRule = new ReservationRule();
        testRule.setMaxDuration(2);
        testRule.setMaxAdvanceDays(30);
        testRule.setMinCancelHours(24);
        testRule.setMaxActiveReservations(3);
        testRule.setMinCreditScore(60);

        // Default equipment row lock stub for methods that serialize on equipment row.
        lenient().when(equipmentMapper.selectOne(any())).thenReturn(testEquipment);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private String futureDate(int days) {
        return LocalDate.now().plusDays(days).toString();
    }

    // ---- getReservationList ----

    @Test
    @DisplayName("getReservationList - returns paginated results")
    void getReservationList_success() {
        Page<Reservation> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(testReservation));
        page.setTotal(1);
        page.setPages(1);

        when(reservationMapper.selectPage(any(Page.class), any())).thenReturn(page);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);

        ReservationDTO.QueryRequest query = new ReservationDTO.QueryRequest();
        query.setPage(1);
        query.setSize(10);

        PageResult<ReservationVO> result = reservationService.getReservationList(query);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("Student One", result.getRecords().get(0).getUserName());
    }

    // ---- getReservation ----

    @Test
    @DisplayName("getReservation - success")
    void getReservation_success() {
        when(reservationMapper.selectById(1L)).thenReturn(testReservation);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);

        ReservationVO result = reservationService.getReservation(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Oscilloscope", result.getEquipmentName());
    }

    @Test
    @DisplayName("getReservation - not found throws NOT_FOUND")
    void getReservation_notFound() {
        when(reservationMapper.selectById(999L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.getReservation(999L));
        assertEquals(ErrorCode.NOT_FOUND.getCode(), ex.getCode());
    }

    // ---- createReservation ----

    @Test
    @DisplayName("createReservation - success without rule")
    void createReservation_successNoRule() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(1));
        request.setStartTime("09:00");
        request.setEndTime("10:00");
        request.setPurpose("Experiment");
        request.setParticipants(2);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(null);
        when(reservationMapper.selectCount(any())).thenReturn(0L);
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        assertDoesNotThrow(() -> reservationService.createReservation(1L, request));
        verify(reservationMapper).insert(argThat(r -> "pending".equals(r.getStatus())));
        verify(orderService).addEvent(any(), eq("submit"), eq("Student One"), anyString());
    }

    @Test
    @DisplayName("createReservation - rule maxDuration uses hour semantics")
    void createReservation_maxDurationHourSemantics() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(1));
        request.setStartTime("09:00");
        request.setEndTime("11:00");
        request.setPurpose("Experiment");
        request.setParticipants(2);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(testRule);
        when(reservationMapper.selectCount(any())).thenReturn(0L);
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        assertDoesNotThrow(() -> reservationService.createReservation(1L, request));
        verify(reservationMapper).insert(any(Reservation.class));
    }

    @Test
    @DisplayName("createReservation - start time before lab open time throws 400")
    void createReservation_startBeforeLabOpenTime() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(1));
        request.setStartTime("07:00");
        request.setEndTime("09:00");
        request.setPurpose("Experiment");
        request.setParticipants(2);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(400, ex.getCode());
        assertEquals("预约时间必须在实验室开放时间内", ex.getMessage());
    }

    @Test
    @DisplayName("createReservation - duration over rule maxDuration throws 400")
    void createReservation_durationExceedsMaxDuration() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(1));
        request.setStartTime("09:00");
        request.setEndTime("12:00");
        request.setPurpose("Experiment");
        request.setParticipants(2);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(testRule);
        when(reservationMapper.selectCount(any())).thenReturn(0L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(400, ex.getCode());
        assertEquals("预约时长超过限制", ex.getMessage());
    }

    @Test
    @DisplayName("createReservation - user not found throws NOT_FOUND")
    void createReservation_userNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(999L, request));
        assertEquals(ErrorCode.NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("createReservation - equipment not found throws EQUIPMENT_NOT_FOUND")
    void createReservation_equipmentNotFound() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(999L)).thenReturn(null);

        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(999L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(ErrorCode.EQUIPMENT_NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("createReservation - unavailable equipment throws EQUIPMENT_UNAVAILABLE")
    void createReservation_equipmentUnavailable() {
        testEquipment.setStatus("in-use");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);

        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(ErrorCode.EQUIPMENT_UNAVAILABLE.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("createReservation - closed lab throws LAB_CLOSED")
    void createReservation_labClosed() {
        testLab.setStatus("closed");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);

        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(ErrorCode.LAB_CLOSED.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("createReservation - insufficient credit throws CREDIT_INSUFFICIENT")
    void createReservation_insufficientCredit() {
        testUser.setCreditScore(50);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(testRule);

        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(1));
        request.setStartTime("09:00");
        request.setEndTime("10:00");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(ErrorCode.CREDIT_INSUFFICIENT.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("createReservation - max reservations exceeded throws MAX_RESERVATION_EXCEEDED")
    void createReservation_maxReservationsExceeded() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(testRule);
        when(reservationMapper.selectCount(any())).thenReturn(3L);

        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(1));
        request.setStartTime("09:00");
        request.setEndTime("10:00");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(ErrorCode.MAX_RESERVATION_EXCEEDED.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("createReservation - time slot conflict throws TIME_SLOT_CONFLICT")
    void createReservation_timeSlotConflict() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(null);
        // First selectCount call is for time slot conflict check
        when(reservationMapper.selectCount(any())).thenReturn(1L);

        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(1));
        request.setStartTime("09:00");
        request.setEndTime("10:00");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(ErrorCode.TIME_SLOT_CONFLICT.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("createReservation - duplicate key from DB throws TIME_SLOT_CONFLICT")
    void createReservation_duplicateKeyConflict() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(1));
        request.setStartTime("09:00");
        request.setEndTime("10:00");
        request.setPurpose("Experiment");
        request.setParticipants(2);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(null);
        when(reservationMapper.selectCount(any())).thenReturn(0L);
        when(reservationMapper.insert(any(Reservation.class))).thenThrow(new DuplicateKeyException("duplicate"));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(ErrorCode.TIME_SLOT_CONFLICT.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("createReservation - equipment lock missing row throws EQUIPMENT_NOT_FOUND")
    void createReservation_equipmentLockMissingRow() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(1));
        request.setStartTime("09:00");
        request.setEndTime("10:00");
        request.setPurpose("Experiment");
        request.setParticipants(2);

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(equipmentMapper.selectOne(any())).thenReturn(null);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(ErrorCode.EQUIPMENT_NOT_FOUND.getCode(), ex.getCode());
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    @DisplayName("createReservation - past date throws validation error")
    void createReservation_pastDate() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(LocalDate.now().minusDays(1).toString());
        request.setStartTime("09:00");
        request.setEndTime("10:00");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(400, ex.getCode());
        assertEquals("预约日期不能早于今天", ex.getMessage());
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    @DisplayName("createReservation - start time must be before end time")
    void createReservation_startNotBeforeEnd() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(LocalDate.now().plusDays(1).toString());
        request.setStartTime("10:00");
        request.setEndTime("10:00");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.createReservation(1L, request));
        assertEquals(400, ex.getCode());
        assertEquals("开始时间必须早于结束时间", ex.getMessage());
        verify(reservationMapper, never()).selectCount(any());
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    // ---- updateReservation ----

    @Test
    @DisplayName("updateReservation - success")
    void updateReservation_success() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(2));
        request.setStartTime("10:00");
        request.setEndTime("11:00");
        request.setPurpose("Updated purpose");
        request.setParticipants(3);

        when(reservationMapper.selectById(1L)).thenReturn(testReservation);
        when(reservationMapper.selectCount(any())).thenReturn(0L);
        when(reservationMapper.updateById(any(Reservation.class))).thenReturn(1);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);

        ReservationVO result = reservationService.updateReservation(1L, request);

        assertNotNull(result);
        verify(reservationMapper).updateById(any(Reservation.class));
    }

    @Test
    @DisplayName("updateReservation - duplicate key from DB throws TIME_SLOT_CONFLICT")
    void updateReservation_duplicateKeyConflict() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(2));
        request.setStartTime("10:00");
        request.setEndTime("11:00");
        request.setPurpose("Updated purpose");
        request.setParticipants(3);

        when(reservationMapper.selectById(1L)).thenReturn(testReservation);
        when(reservationMapper.selectCount(any())).thenReturn(0L);
        when(reservationMapper.updateById(any(Reservation.class))).thenThrow(new DuplicateKeyException("duplicate"));
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.updateReservation(1L, request));
        assertEquals(ErrorCode.TIME_SLOT_CONFLICT.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("updateReservation - not found throws NOT_FOUND")
    void updateReservation_notFound() {
        when(reservationMapper.selectById(999L)).thenReturn(null);

        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(1));
        request.setStartTime("09:00");
        request.setEndTime("10:00");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.updateReservation(999L, request));
        assertEquals(ErrorCode.NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("updateReservation - outside lab open/close window throws 400")
    void updateReservation_outsideLabOpenCloseWindow() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(futureDate(2));
        request.setStartTime("21:30");
        request.setEndTime("22:30");
        request.setPurpose("Updated purpose");
        request.setParticipants(3);

        when(reservationMapper.selectById(1L)).thenReturn(testReservation);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.updateReservation(1L, request));
        assertEquals(400, ex.getCode());
        assertEquals("预约时间必须在实验室开放时间内", ex.getMessage());
    }

    @Test
    @DisplayName("updateReservation - past date throws validation error")
    void updateReservation_pastDate() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(LocalDate.now().minusDays(1).toString());
        request.setStartTime("09:00");
        request.setEndTime("10:00");

        when(reservationMapper.selectById(1L)).thenReturn(testReservation);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.updateReservation(1L, request));
        assertEquals(400, ex.getCode());
        assertEquals("预约日期不能早于今天", ex.getMessage());
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    @Test
    @DisplayName("updateReservation - start time must be before end time")
    void updateReservation_startNotBeforeEnd() {
        ReservationDTO.CreateRequest request = new ReservationDTO.CreateRequest();
        request.setEquipmentId(1L);
        request.setDate(LocalDate.now().plusDays(1).toString());
        request.setStartTime("11:00");
        request.setEndTime("11:00");

        when(reservationMapper.selectById(1L)).thenReturn(testReservation);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.updateReservation(1L, request));
        assertEquals(400, ex.getCode());
        assertEquals("开始时间必须早于结束时间", ex.getMessage());
        verify(reservationMapper, never()).selectCount(any());
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    // ---- cancelReservation ----

    @Test
    @DisplayName("cancelReservation - success for pending reservation without rule")
    void cancelReservation_successPending() {
        testReservation.setStatus("pending");

        when(reservationMapper.selectById(1L)).thenReturn(testReservation);
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(ruleService.findMatchingRule(1L, 1L, "student")).thenReturn(null);
        when(reservationMapper.update(any(Reservation.class), any())).thenReturn(1);

        assertDoesNotThrow(() -> reservationService.cancelReservation(1L, 1L));
        verify(reservationMapper).update(argThat(r -> "cancelled".equals(r.getStatus())), any());
        verify(orderService).addEvent(eq(1L), eq("cancel"), eq("Student One"), anyString());
    }

    @Test
    @DisplayName("cancelReservation - not found throws NOT_FOUND")
    void cancelReservation_notFound() {
        when(reservationMapper.selectById(999L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.cancelReservation(999L, 1L));
        assertEquals(ErrorCode.NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("cancelReservation - already processed throws RESERVATION_PROCESSED")
    void cancelReservation_alreadyProcessed() {
        testReservation.setStatus("completed");

        when(reservationMapper.selectById(1L)).thenReturn(testReservation);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.cancelReservation(1L, 1L));
        assertEquals(ErrorCode.RESERVATION_PROCESSED.getCode(), ex.getCode());
    }

    // ---- getTimeSlots ----

    @Test
    @DisplayName("getTimeSlots - returns available slots")
    void getTimeSlots_success() {
        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(reservationMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<TimeSlotVO> slots = reservationService.getTimeSlots(1L, futureDate(1));

        assertNotNull(slots);
        assertFalse(slots.isEmpty());
        // Lab open 08:00 - 22:00 = 14 one-hour slots
        assertEquals(14, slots.size());
        assertTrue(slots.get(0).isAvailable());
        assertEquals("08:00", slots.get(0).getStartTime());
        assertEquals("09:00", slots.get(0).getEndTime());
    }

    @Test
    @DisplayName("getTimeSlots - equipment not found throws EQUIPMENT_NOT_FOUND")
    void getTimeSlots_equipmentNotFound() {
        when(equipmentMapper.selectById(999L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> reservationService.getTimeSlots(999L, futureDate(1)));
        assertEquals(ErrorCode.EQUIPMENT_NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    @DisplayName("getTimeSlots - marks overlapping slots as unavailable")
    void getTimeSlots_withOverlap() {
        Reservation existing = new Reservation();
        existing.setId(10L);
        existing.setStartTime("09:00");
        existing.setEndTime("10:00");
        existing.setStatus("approved");

        when(equipmentMapper.selectById(1L)).thenReturn(testEquipment);
        when(labMapper.selectById(1L)).thenReturn(testLab);
        when(reservationMapper.selectList(any())).thenReturn(Collections.singletonList(existing));

        List<TimeSlotVO> slots = reservationService.getTimeSlots(1L, futureDate(1));

        // Slot 09:00-10:00 should be unavailable
        TimeSlotVO slot0900 = slots.stream()
                .filter(s -> "09:00".equals(s.getStartTime()))
                .findFirst().orElse(null);
        assertNotNull(slot0900);
        assertFalse(slot0900.isAvailable());
        assertEquals(10L, slot0900.getReservationId());

        // Slot 08:00-09:00 should be available
        TimeSlotVO slot0800 = slots.stream()
                .filter(s -> "08:00".equals(s.getStartTime()))
                .findFirst().orElse(null);
        assertNotNull(slot0800);
        assertTrue(slot0800.isAvailable());
    }
}
