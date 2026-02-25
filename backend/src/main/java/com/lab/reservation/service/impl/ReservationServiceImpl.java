package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.reservation.common.BusinessException;
import com.lab.reservation.common.ErrorCode;
import com.lab.reservation.common.PageResult;
import com.lab.reservation.dto.ReservationDTO;
import com.lab.reservation.entity.*;
import com.lab.reservation.mapper.*;
import com.lab.reservation.security.SecurityUtil;
import com.lab.reservation.service.OrderService;
import com.lab.reservation.service.ReservationService;
import com.lab.reservation.service.RuleService;
import com.lab.reservation.util.ConvertUtil;
import com.lab.reservation.vo.ReservationVO;
import com.lab.reservation.vo.TimeSlotVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationMapper reservationMapper;
    private final UserMapper userMapper;
    private final EquipmentMapper equipmentMapper;
    private final LabMapper labMapper;
    private final RuleService ruleService;
    private final OrderService orderService;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final List<String> ACTIVE_STATUSES = Arrays.asList("pending", "approved", "in-use");
    private static final long MINUTES_PER_HOUR = 60L;
    private static final ZoneId ZONE_SHANGHAI = ZoneId.of("Asia/Shanghai");

    @Override
    public PageResult<ReservationVO> getReservationList(ReservationDTO.QueryRequest query) {
        Page<Reservation> pageParam = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();

        // IDOR: non-admin users can only see their own reservations
        String currentRole = SecurityUtil.getCurrentRole();
        if (!"admin".equals(currentRole)) {
            wrapper.eq(Reservation::getUserId, SecurityUtil.getCurrentUserId());
        } else if (query.getUserId() != null) {
            wrapper.eq(Reservation::getUserId, query.getUserId());
        }

        if (query.getEquipmentId() != null) {
            wrapper.eq(Reservation::getEquipmentId, query.getEquipmentId());
        }
        if (query.getStatus() != null && !query.getStatus().isEmpty()) {
            wrapper.eq(Reservation::getStatus, query.getStatus());
        }
        if (query.getDateFrom() != null && !query.getDateFrom().isEmpty()) {
            wrapper.ge(Reservation::getDate, LocalDate.parse(query.getDateFrom()));
        }
        if (query.getDateTo() != null && !query.getDateTo().isEmpty()) {
            wrapper.le(Reservation::getDate, LocalDate.parse(query.getDateTo()));
        }
        wrapper.orderByDesc(Reservation::getCreatedAt);

        Page<Reservation> result = reservationMapper.selectPage(pageParam, wrapper);
        List<ReservationVO> records = toVOList(result.getRecords());

        return new PageResult<>(records, result.getTotal(), result.getCurrent(),
                result.getSize(), result.getPages());
    }

    @Override
    public ReservationVO getReservation(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // IDOR: non-admin users can only view their own reservations
        String currentRole = SecurityUtil.getCurrentRole();
        if (!"admin".equals(currentRole) && !reservation.getUserId().equals(SecurityUtil.getCurrentUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        return buildReservationVO(reservation);
    }

    @Override
    @Transactional
    public ReservationVO createReservation(Long userId, ReservationDTO.CreateRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        Equipment equipment = equipmentMapper.selectById(request.getEquipmentId());
        if (equipment == null) {
            throw new BusinessException(ErrorCode.EQUIPMENT_NOT_FOUND);
        }
        if (!"available".equals(equipment.getStatus())) {
            throw new BusinessException(ErrorCode.EQUIPMENT_UNAVAILABLE);
        }

        Lab lab = labMapper.selectById(equipment.getLabId());
        if (lab != null && "closed".equals(lab.getStatus())) {
            throw new BusinessException(ErrorCode.LAB_CLOSED);
        }

        Long labId = equipment.getLabId();
        ReservationRule rule = ruleService.findMatchingRule(request.getEquipmentId(), labId, user.getRole());
        LocalDate reservationDate = LocalDate.parse(request.getDate());
        LocalTime start = LocalTime.parse(request.getStartTime(), TIME_FORMATTER);
        LocalTime end = LocalTime.parse(request.getEndTime(), TIME_FORMATTER);
        validateReservationDateAndTime(reservationDate, start, end);
        validateReservationWithinLabOpenHours(start, end, lab);

        if (rule != null) {
            // Check credit score
            if (user.getCreditScore() < rule.getMinCreditScore()) {
                throw new BusinessException(ErrorCode.CREDIT_INSUFFICIENT);
            }

            // Check active reservations count
            LambdaQueryWrapper<Reservation> countWrapper = new LambdaQueryWrapper<>();
            countWrapper.eq(Reservation::getUserId, userId);
            countWrapper.in(Reservation::getStatus, ACTIVE_STATUSES);
            long activeCount = reservationMapper.selectCount(countWrapper);
            if (activeCount >= rule.getMaxActiveReservations()) {
                throw new BusinessException(ErrorCode.MAX_RESERVATION_EXCEEDED);
            }

            // Check advance days
            long daysDiff = ChronoUnit.DAYS.between(LocalDate.now(ZONE_SHANGHAI), reservationDate);
            if (daysDiff > rule.getMaxAdvanceDays()) {
                throw new BusinessException(400, "超过最大提前预约天数限制");
            }

            // Check duration
            long durationMinutes = ChronoUnit.MINUTES.between(start, end);
            long maxDurationMinutes = convertMaxDurationHoursToMinutes(rule.getMaxDuration());
            if (durationMinutes > maxDurationMinutes) {
                throw new BusinessException(400, "预约时长超过限制");
            }
        }

        // Serialize reservation creation on the same equipment to avoid write skew under concurrency.
        lockEquipmentRow(request.getEquipmentId());

        // Check time slot conflict
        checkTimeSlotConflict(request.getEquipmentId(), request.getDate(),
                request.getStartTime(), request.getEndTime(), null);

        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setEquipmentId(request.getEquipmentId());
        reservation.setDate(reservationDate);
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setPurpose(request.getPurpose());
        reservation.setParticipants(request.getParticipants());
        reservation.setRemark(request.getRemark());
        reservation.setStatus("pending");

        try {
            reservationMapper.insert(reservation);
        } catch (DuplicateKeyException ex) {
            // Defensive fallback when DB uniqueness guard rejects a concurrent conflicting reservation.
            throw new BusinessException(ErrorCode.TIME_SLOT_CONFLICT);
        }

        // Create order event
        orderService.addEvent(reservation.getId(), "submit", user.getRealName(), "提交预约申请");

        return buildReservationVO(reservation);
    }

    @Override
    @Transactional
    public ReservationVO updateReservation(Long id, ReservationDTO.CreateRequest request) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // Ownership check: only the reservation owner or admin can update
        Long currentUserId = SecurityUtil.getCurrentUserId();
        String currentRole = SecurityUtil.getCurrentRole();
        if (!reservation.getUserId().equals(currentUserId) && !"admin".equals(currentRole)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        LocalDate reservationDate = LocalDate.parse(request.getDate());
        LocalTime start = LocalTime.parse(request.getStartTime(), TIME_FORMATTER);
        LocalTime end = LocalTime.parse(request.getEndTime(), TIME_FORMATTER);
        validateReservationDateAndTime(reservationDate, start, end);
        Equipment equipment = equipmentMapper.selectById(request.getEquipmentId());
        if (equipment == null) {
            throw new BusinessException(ErrorCode.EQUIPMENT_NOT_FOUND);
        }
        Lab lab = equipment.getLabId() != null ? labMapper.selectById(equipment.getLabId()) : null;
        validateReservationWithinLabOpenHours(start, end, lab);

        // Serialize updates on the same equipment to avoid concurrent overlap writes.
        lockEquipmentRow(request.getEquipmentId());

        // Check time slot conflict (exclude self)
        checkTimeSlotConflict(request.getEquipmentId(), request.getDate(),
                request.getStartTime(), request.getEndTime(), id);

        reservation.setEquipmentId(request.getEquipmentId());
        reservation.setDate(reservationDate);
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setPurpose(request.getPurpose());
        reservation.setParticipants(request.getParticipants());
        reservation.setRemark(request.getRemark());

        try {
            reservationMapper.updateById(reservation);
        } catch (DuplicateKeyException ex) {
            throw new BusinessException(ErrorCode.TIME_SLOT_CONFLICT);
        }
        return buildReservationVO(reservation);
    }

    @Override
    @Transactional
    public void cancelReservation(Long id, Long userId) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // Ownership check: only the reservation owner or admin can cancel
        Long currentUserId = SecurityUtil.getCurrentUserId();
        String currentRole = SecurityUtil.getCurrentRole();
        if (!reservation.getUserId().equals(currentUserId) && !"admin".equals(currentRole)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        if (!"pending".equals(reservation.getStatus()) && !"approved".equals(reservation.getStatus())) {
            throw new BusinessException(ErrorCode.RESERVATION_PROCESSED);
        }

        // Check cancel time constraint from rule
        Equipment equipment = equipmentMapper.selectById(reservation.getEquipmentId());
        Long labId = equipment != null ? equipment.getLabId() : null;
        User user = userMapper.selectById(userId);
        String userRole = user != null ? user.getRole() : "student";

        ReservationRule rule = ruleService.findMatchingRule(reservation.getEquipmentId(), labId, userRole);
        if (rule != null && rule.getMinCancelHours() > 0) {
            LocalDateTime reservationStart = LocalDateTime.of(
                    reservation.getDate(),
                    LocalTime.parse(reservation.getStartTime(), TIME_FORMATTER));
            long hoursUntil = ChronoUnit.HOURS.between(LocalDateTime.now(ZONE_SHANGHAI), reservationStart);
            if (hoursUntil < rule.getMinCancelHours()) {
                throw new BusinessException(ErrorCode.CANCEL_TIMEOUT);
            }
        }

        reservation.setStatus("cancelled");

        // Conditional update: only succeed if status is still pending/approved (race condition protection)
        LambdaUpdateWrapper<Reservation> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Reservation::getId, id);
        updateWrapper.in(Reservation::getStatus, Arrays.asList("pending", "approved"));
        int rows = reservationMapper.update(reservation, updateWrapper);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.RESERVATION_PROCESSED);
        }

        String operatorName = user != null ? user.getRealName() : "Unknown";
        orderService.addEvent(reservation.getId(), "cancel", operatorName, "取消预约");
    }

    @Override
    public List<TimeSlotVO> getTimeSlots(Long equipmentId, String date) {
        Equipment equipment = equipmentMapper.selectById(equipmentId);
        if (equipment == null) {
            throw new BusinessException(ErrorCode.EQUIPMENT_NOT_FOUND);
        }

        // Get lab open/close times
        String openTime = "08:00";
        String closeTime = "22:00";
        if (equipment.getLabId() != null) {
            Lab lab = labMapper.selectById(equipment.getLabId());
            if (lab != null) {
                if (lab.getOpenTime() != null) openTime = lab.getOpenTime();
                if (lab.getCloseTime() != null) closeTime = lab.getCloseTime();
            }
        }

        // Get existing reservations for this equipment+date
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getEquipmentId, equipmentId);
        wrapper.eq(Reservation::getDate, LocalDate.parse(date));
        wrapper.in(Reservation::getStatus, ACTIVE_STATUSES);
        List<Reservation> existingReservations = reservationMapper.selectList(wrapper);

        // Generate 1-hour slots
        LocalTime start = LocalTime.parse(openTime, TIME_FORMATTER);
        LocalTime end = LocalTime.parse(closeTime, TIME_FORMATTER);
        List<TimeSlotVO> slots = new ArrayList<>();

        while (start.isBefore(end)) {
            LocalTime slotEnd = start.plusHours(1);
            if (slotEnd.isAfter(end)) {
                slotEnd = end;
            }

            TimeSlotVO slot = new TimeSlotVO();
            slot.setStartTime(start.format(TIME_FORMATTER));
            slot.setEndTime(slotEnd.format(TIME_FORMATTER));
            slot.setAvailable(true);

            // Check overlap with existing reservations
            for (Reservation r : existingReservations) {
                LocalTime rStart = LocalTime.parse(r.getStartTime(), TIME_FORMATTER);
                LocalTime rEnd = LocalTime.parse(r.getEndTime(), TIME_FORMATTER);
                if (start.isBefore(rEnd) && slotEnd.isAfter(rStart)) {
                    slot.setAvailable(false);
                    slot.setReservationId(r.getId());
                    break;
                }
            }

            slots.add(slot);
            start = slotEnd;
        }

        return slots;
    }

    private void checkTimeSlotConflict(Long equipmentId, String date,
                                        String startTime, String endTime, Long excludeId) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getEquipmentId, equipmentId);
        wrapper.eq(Reservation::getDate, LocalDate.parse(date));
        wrapper.in(Reservation::getStatus, ACTIVE_STATUSES);
        if (excludeId != null) {
            wrapper.ne(Reservation::getId, excludeId);
        }
        // Overlap: existing.start < new.end AND existing.end > new.start
        wrapper.lt(Reservation::getStartTime, endTime);
        wrapper.gt(Reservation::getEndTime, startTime);
        // Pessimistic lock: serialize concurrent conflict checks within the same transaction
        wrapper.last("FOR UPDATE");

        Long count = reservationMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.TIME_SLOT_CONFLICT);
        }
    }

    private void lockEquipmentRow(Long equipmentId) {
        LambdaQueryWrapper<Equipment> equipmentLockWrapper = new LambdaQueryWrapper<>();
        equipmentLockWrapper.eq(Equipment::getId, equipmentId);
        equipmentLockWrapper.last("FOR UPDATE");

        Equipment lockedEquipment = equipmentMapper.selectOne(equipmentLockWrapper);
        if (lockedEquipment == null) {
            throw new BusinessException(ErrorCode.EQUIPMENT_NOT_FOUND);
        }
    }

    private void validateReservationDateAndTime(LocalDate reservationDate, LocalTime start, LocalTime end) {
        if (reservationDate.isBefore(LocalDate.now(ZONE_SHANGHAI))) {
            throw new BusinessException(400, "预约日期不能早于今天");
        }
        if (!start.isBefore(end)) {
            throw new BusinessException(400, "开始时间必须早于结束时间");
        }
    }

    private long convertMaxDurationHoursToMinutes(Integer maxDurationHours) {
        return maxDurationHours * MINUTES_PER_HOUR;
    }

    private void validateReservationWithinLabOpenHours(LocalTime start, LocalTime end, Lab lab) {
        String openTime = "08:00";
        String closeTime = "22:00";
        if (lab != null) {
            if (lab.getOpenTime() != null && !lab.getOpenTime().isEmpty()) {
                openTime = lab.getOpenTime();
            }
            if (lab.getCloseTime() != null && !lab.getCloseTime().isEmpty()) {
                closeTime = lab.getCloseTime();
            }
        }

        LocalTime labOpenTime = LocalTime.parse(openTime, TIME_FORMATTER);
        LocalTime labCloseTime = LocalTime.parse(closeTime, TIME_FORMATTER);
        if (start.isBefore(labOpenTime) || end.isAfter(labCloseTime)) {
            throw new BusinessException(400, "预约时间必须在实验室开放时间内");
        }
    }

    private ReservationVO buildReservationVO(Reservation reservation) {
        return toVOList(Collections.singletonList(reservation)).get(0);
    }

    private List<ReservationVO> toVOList(List<Reservation> reservations) {
        if (reservations == null || reservations.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> userIds = new LinkedHashSet<>();
        Set<Long> equipmentIds = new LinkedHashSet<>();
        for (Reservation r : reservations) {
            if (r.getUserId() != null) userIds.add(r.getUserId());
            if (r.getReviewerId() != null) userIds.add(r.getReviewerId());
            if (r.getEquipmentId() != null) equipmentIds.add(r.getEquipmentId());
        }

        Map<Long, User> userMap = userIds.isEmpty() ? Collections.emptyMap()
                : userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));
        Map<Long, Equipment> equipMap = equipmentIds.isEmpty() ? Collections.emptyMap()
                : equipmentMapper.selectBatchIds(equipmentIds).stream()
                    .collect(Collectors.toMap(Equipment::getId, Function.identity(), (a, b) -> a));
        Set<Long> labIds = equipMap.values().stream()
                .map(Equipment::getLabId).filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, Lab> labMap = labIds.isEmpty() ? Collections.emptyMap()
                : labMapper.selectBatchIds(labIds).stream()
                    .collect(Collectors.toMap(Lab::getId, Function.identity(), (a, b) -> a));

        return reservations.stream().map(r -> toVO(r, userMap, equipMap, labMap)).collect(Collectors.toList());
    }

    private ReservationVO toVO(Reservation reservation, Map<Long, User> userMap,
                               Map<Long, Equipment> equipMap, Map<Long, Lab> labMap) {
        ReservationVO vo = new ReservationVO();
        vo.setId(reservation.getId());
        vo.setUserId(reservation.getUserId());
        vo.setEquipmentId(reservation.getEquipmentId());
        vo.setDate(reservation.getDate() != null ? reservation.getDate().toString() : null);
        vo.setStartTime(reservation.getStartTime());
        vo.setEndTime(reservation.getEndTime());
        vo.setPurpose(reservation.getPurpose());
        vo.setParticipants(reservation.getParticipants());
        vo.setRemark(reservation.getRemark());
        vo.setStatus(reservation.getStatus());
        vo.setReviewerId(reservation.getReviewerId());
        vo.setReviewComment(reservation.getReviewComment());
        vo.setCreatedAt(ConvertUtil.formatDateTime(reservation.getCreatedAt()));
        vo.setUpdatedAt(ConvertUtil.formatDateTime(reservation.getUpdatedAt()));

        User user = reservation.getUserId() != null ? userMap.get(reservation.getUserId()) : null;
        if (user != null) vo.setUserName(user.getRealName());

        Equipment equipment = reservation.getEquipmentId() != null ? equipMap.get(reservation.getEquipmentId()) : null;
        if (equipment != null) {
            vo.setEquipmentName(equipment.getName());
            Lab lab = equipment.getLabId() != null ? labMap.get(equipment.getLabId()) : null;
            if (lab != null) vo.setLabName(lab.getName());
        }

        User reviewer = reservation.getReviewerId() != null ? userMap.get(reservation.getReviewerId()) : null;
        if (reviewer != null) vo.setReviewerName(reviewer.getRealName());

        return vo;
    }
}
