package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.reservation.common.BusinessException;
import com.lab.reservation.common.ErrorCode;
import com.lab.reservation.common.PageResult;
import com.lab.reservation.dto.UsageDTO;
import com.lab.reservation.entity.*;
import com.lab.reservation.mapper.*;
import com.lab.reservation.security.SecurityUtil;
import com.lab.reservation.service.OrderService;
import com.lab.reservation.service.SseService;
import com.lab.reservation.service.UsageService;
import com.lab.reservation.util.ConvertUtil;
import com.lab.reservation.vo.RealtimeStatusVO;
import com.lab.reservation.vo.UsageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsageServiceImpl implements UsageService {

    private final UsageRecordMapper usageRecordMapper;
    private final ReservationMapper reservationMapper;
    private final EquipmentMapper equipmentMapper;
    private final UserMapper userMapper;
    private final CreditRecordMapper creditRecordMapper;
    private final OrderService orderService;
    private final SseService sseService;

    @Override
    public PageResult<UsageVO> getUsageRecords(int page, int size, Long equipmentId) {
        Page<UsageRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<UsageRecord> wrapper = new LambdaQueryWrapper<>();

        // IDOR: non-admin/non-teacher users can only see their own usage records
        String currentRole = SecurityUtil.getCurrentRole();
        if (!"admin".equals(currentRole) && !"teacher".equals(currentRole)) {
            wrapper.eq(UsageRecord::getUserId, SecurityUtil.getCurrentUserId());
        }

        if (equipmentId != null) {
            wrapper.eq(UsageRecord::getEquipmentId, equipmentId);
        }
        wrapper.orderByDesc(UsageRecord::getCreatedAt);

        Page<UsageRecord> result = usageRecordMapper.selectPage(pageParam, wrapper);
        List<UsageVO> records = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        return new PageResult<>(records, result.getTotal(), result.getCurrent(),
                result.getSize(), result.getPages());
    }

    @Override
    @Transactional
    public void submitAction(Long userId, UsageDTO.ActionRequest request) {
        String action = request.getAction();
        User user = userMapper.selectById(userId);
        String operatorName = user != null ? user.getRealName() : "Unknown";

        switch (action) {
            case "check-in":
                handleCheckIn(userId, request, operatorName);
                break;
            case "check-out":
                handleCheckOut(request, operatorName);
                break;
            case "lock":
                handleLock(request, operatorName);
                break;
            case "unlock":
                handleUnlock(request, operatorName);
                break;
            default:
                throw new BusinessException(ErrorCode.BAD_REQUEST);
        }
    }

    @Override
    public List<RealtimeStatusVO> getRealtimeStatus(Long labId) {
        LambdaQueryWrapper<Equipment> wrapper = new LambdaQueryWrapper<>();
        if (labId != null) {
            wrapper.eq(Equipment::getLabId, labId);
        }
        List<Equipment> equipmentList = equipmentMapper.selectList(wrapper);

        List<RealtimeStatusVO> result = new ArrayList<>();
        for (Equipment equipment : equipmentList) {
            RealtimeStatusVO vo = new RealtimeStatusVO();
            vo.setEquipmentId(equipment.getId());
            vo.setEquipmentName(equipment.getName());
            vo.setStatus(equipment.getStatus());

            // Find active in-use reservation
            LambdaQueryWrapper<Reservation> resWrapper = new LambdaQueryWrapper<>();
            resWrapper.eq(Reservation::getEquipmentId, equipment.getId());
            resWrapper.eq(Reservation::getStatus, "in-use");
            resWrapper.last("LIMIT 1");
            Reservation activeRes = reservationMapper.selectOne(resWrapper);

            if (activeRes != null) {
                User resUser = userMapper.selectById(activeRes.getUserId());
                if (resUser != null) {
                    vo.setCurrentUser(resUser.getRealName());
                }
                vo.setEstimatedEndTime(activeRes.getEndTime());
            }

            result.add(vo);
        }

        return result;
    }

    private void handleCheckIn(Long userId, UsageDTO.ActionRequest request, String operatorName) {
        Reservation reservation = reservationMapper.selectById(request.getReservationId());
        if (reservation == null || !"approved".equals(reservation.getStatus())) {
            throw new BusinessException(ErrorCode.RESERVATION_PROCESSED);
        }

        // Ownership check: only the reservation owner can check in
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (!reservation.getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // Create usage record
        UsageRecord record = new UsageRecord();
        record.setReservationId(reservation.getId());
        record.setEquipmentId(reservation.getEquipmentId());
        record.setUserId(reservation.getUserId());
        record.setCheckInTime(LocalDateTime.now());
        usageRecordMapper.insert(record);

        // Conditional update: only succeed if status is still 'approved' (race condition protection)
        reservation.setStatus("in-use");
        LambdaUpdateWrapper<Reservation> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Reservation::getId, reservation.getId());
        updateWrapper.eq(Reservation::getStatus, "approved");
        int rows = reservationMapper.update(reservation, updateWrapper);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.RESERVATION_PROCESSED);
        }

        // Update equipment status
        Equipment equipment = equipmentMapper.selectById(reservation.getEquipmentId());
        if (equipment != null) {
            equipment.setStatus("in-use");
            equipmentMapper.updateById(equipment);
        }

        orderService.addEvent(reservation.getId(), "check-in", operatorName, "签到使用设备");

        // Broadcast SSE update
        sseService.broadcast(getRealtimeStatus(null));
    }

    private void handleCheckOut(UsageDTO.ActionRequest request, String operatorName) {
        Reservation reservation = reservationMapper.selectById(request.getReservationId());
        if (reservation == null || !"in-use".equals(reservation.getStatus())) {
            throw new BusinessException(ErrorCode.RESERVATION_PROCESSED);
        }

        // Ownership check: only the reservation owner can check out
        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (!reservation.getUserId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // Find usage record
        LambdaQueryWrapper<UsageRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UsageRecord::getReservationId, reservation.getId());
        wrapper.isNull(UsageRecord::getCheckOutTime);
        wrapper.last("LIMIT 1");
        UsageRecord record = usageRecordMapper.selectOne(wrapper);

        if (record != null) {
            record.setCheckOutTime(LocalDateTime.now());
            record.setCondition(request.getCondition());
            record.setRemark(request.getRemark());
            usageRecordMapper.updateById(record);
        }

        // Conditional update: only succeed if status is still 'in-use' (race condition protection)
        reservation.setStatus("completed");
        LambdaUpdateWrapper<Reservation> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Reservation::getId, reservation.getId());
        updateWrapper.eq(Reservation::getStatus, "in-use");
        int rows = reservationMapper.update(reservation, updateWrapper);
        if (rows == 0) {
            throw new BusinessException(ErrorCode.RESERVATION_PROCESSED);
        }

        // Update equipment status
        Equipment equipment = equipmentMapper.selectById(reservation.getEquipmentId());
        if (equipment != null) {
            equipment.setStatus("available");
            equipmentMapper.updateById(equipment);
        }

        orderService.addEvent(reservation.getId(), "check-out", operatorName, "归还设备");

        // Handle damaged/lost credit deduction
        if (request.getCondition() != null) {
            int deduction = 0;
            String reason = null;
            if ("damaged".equals(request.getCondition())) {
                deduction = -20;
                reason = "设备损坏扣分";
            } else if ("lost".equals(request.getCondition())) {
                deduction = -50;
                reason = "设备丢失扣分";
            }

            if (deduction != 0) {
                CreditRecord creditRecord = new CreditRecord();
                creditRecord.setUserId(reservation.getUserId());
                creditRecord.setChange(deduction);
                creditRecord.setReason(reason);
                creditRecordMapper.insert(creditRecord);

                // Update user credit score
                User user = userMapper.selectById(reservation.getUserId());
                if (user != null) {
                    user.setCreditScore(Math.max(0, user.getCreditScore() + deduction));
                    userMapper.updateById(user);
                }
            }
        }

        // Broadcast SSE update
        sseService.broadcast(getRealtimeStatus(null));
    }

    private void handleLock(UsageDTO.ActionRequest request, String operatorName) {
        // Role check: only admin or teacher can lock equipment
        String currentRole = SecurityUtil.getCurrentRole();
        if (!"admin".equals(currentRole) && !"teacher".equals(currentRole)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        Reservation reservation = reservationMapper.selectById(request.getReservationId());
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        Equipment equipment = equipmentMapper.selectById(reservation.getEquipmentId());
        if (equipment != null) {
            equipment.setStatus("locked");
            equipmentMapper.updateById(equipment);
        }

        orderService.addEvent(reservation.getId(), "lock", operatorName,
                request.getRemark() != null ? request.getRemark() : "锁定设备");

        sseService.broadcast(getRealtimeStatus(null));
    }

    private void handleUnlock(UsageDTO.ActionRequest request, String operatorName) {
        // Role check: only admin or teacher can unlock equipment
        String currentRole = SecurityUtil.getCurrentRole();
        if (!"admin".equals(currentRole) && !"teacher".equals(currentRole)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        Reservation reservation = reservationMapper.selectById(request.getReservationId());
        if (reservation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        Equipment equipment = equipmentMapper.selectById(reservation.getEquipmentId());
        if (equipment != null) {
            equipment.setStatus("available");
            equipmentMapper.updateById(equipment);
        }

        orderService.addEvent(reservation.getId(), "unlock", operatorName,
                request.getRemark() != null ? request.getRemark() : "解锁设备");

        sseService.broadcast(getRealtimeStatus(null));
    }

    private UsageVO toVO(UsageRecord record) {
        UsageVO vo = new UsageVO();
        vo.setId(record.getId());
        vo.setReservationId(record.getReservationId());
        vo.setEquipmentId(record.getEquipmentId());
        vo.setUserId(record.getUserId());
        vo.setCheckInTime(ConvertUtil.formatDateTime(record.getCheckInTime()));
        vo.setCheckOutTime(ConvertUtil.formatDateTime(record.getCheckOutTime()));
        vo.setActualUsage(record.getActualUsage());
        vo.setCondition(record.getCondition());
        vo.setRemark(record.getRemark());

        // Enrich equipment name
        if (record.getEquipmentId() != null) {
            Equipment equipment = equipmentMapper.selectById(record.getEquipmentId());
            if (equipment != null) {
                vo.setEquipmentName(equipment.getName());
            }
        }

        // Enrich user name
        if (record.getUserId() != null) {
            User user = userMapper.selectById(record.getUserId());
            if (user != null) {
                vo.setUserName(user.getRealName());
            }
        }

        return vo;
    }
}
