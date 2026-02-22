package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab.reservation.common.BusinessException;
import com.lab.reservation.common.ErrorCode;
import com.lab.reservation.common.PageResult;
import com.lab.reservation.dto.LabDTO;
import com.lab.reservation.entity.Equipment;
import com.lab.reservation.entity.Lab;
import com.lab.reservation.entity.User;
import com.lab.reservation.mapper.EquipmentMapper;
import com.lab.reservation.mapper.LabMapper;
import com.lab.reservation.mapper.UserMapper;
import com.lab.reservation.service.LabService;
import com.lab.reservation.util.ConvertUtil;
import com.lab.reservation.vo.LabVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LabServiceImpl implements LabService {

    private final LabMapper labMapper;
    private final UserMapper userMapper;
    private final EquipmentMapper equipmentMapper;

    @Override
    public PageResult<LabVO> getLabList(int page, int size) {
        Page<Lab> pageParam = new Page<>(page, size);
        Page<Lab> result = labMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Lab>().orderByDesc(Lab::getCreatedAt));

        List<LabVO> records = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        return new PageResult<>(records, result.getTotal(), result.getCurrent(),
                result.getSize(), result.getPages());
    }

    @Override
    public LabVO getLabDetail(Long id) {
        Lab lab = labMapper.selectById(id);
        if (lab == null) {
            throw new BusinessException(ErrorCode.LAB_NOT_FOUND);
        }
        return toVO(lab);
    }

    @Override
    public LabVO createLab(LabDTO.CreateRequest request) {
        Lab lab = new Lab();
        lab.setName(request.getName());
        lab.setLocation(request.getLocation());
        lab.setBuilding(request.getBuilding());
        lab.setFloor(request.getFloor());
        lab.setRoomNumber(request.getRoomNumber());
        lab.setManagerId(request.getManagerId());
        lab.setCapacity(request.getCapacity());
        lab.setOpenTime(request.getOpenTime());
        lab.setCloseTime(request.getCloseTime());
        lab.setDescription(request.getDescription());
        lab.setStatus("open");

        labMapper.insert(lab);
        return toVO(lab);
    }

    @Override
    public LabVO updateLab(Long id, LabDTO.CreateRequest request) {
        Lab lab = labMapper.selectById(id);
        if (lab == null) {
            throw new BusinessException(ErrorCode.LAB_NOT_FOUND);
        }

        lab.setName(request.getName());
        lab.setLocation(request.getLocation());
        lab.setBuilding(request.getBuilding());
        lab.setFloor(request.getFloor());
        lab.setRoomNumber(request.getRoomNumber());
        lab.setManagerId(request.getManagerId());
        lab.setCapacity(request.getCapacity());
        lab.setOpenTime(request.getOpenTime());
        lab.setCloseTime(request.getCloseTime());
        lab.setDescription(request.getDescription());

        labMapper.updateById(lab);
        return toVO(lab);
    }

    @Override
    public void deleteLab(Long id) {
        labMapper.deleteById(id);
    }

    private LabVO toVO(Lab lab) {
        LabVO vo = new LabVO();
        vo.setId(lab.getId());
        vo.setName(lab.getName());
        vo.setLocation(lab.getLocation());
        vo.setBuilding(lab.getBuilding());
        vo.setFloor(lab.getFloor());
        vo.setRoomNumber(lab.getRoomNumber());
        vo.setManagerId(lab.getManagerId());
        vo.setCapacity(lab.getCapacity());
        vo.setOpenTime(lab.getOpenTime());
        vo.setCloseTime(lab.getCloseTime());
        vo.setDescription(lab.getDescription());
        vo.setImage(lab.getImage());
        vo.setStatus(lab.getStatus());
        vo.setCreatedAt(ConvertUtil.formatDateTime(lab.getCreatedAt()));

        // Enrich manager name
        if (lab.getManagerId() != null) {
            User manager = userMapper.selectById(lab.getManagerId());
            if (manager != null) {
                vo.setManager(manager.getRealName());
            }
        }

        // Enrich equipment count
        Long count = equipmentMapper.selectCount(
                new LambdaQueryWrapper<Equipment>().eq(Equipment::getLabId, lab.getId()));
        vo.setEquipmentCount(count.intValue());

        return vo;
    }
}
