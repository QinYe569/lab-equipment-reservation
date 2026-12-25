package edu.nxu.lab.service;

import edu.nxu.lab.common.BusinessException;
import edu.nxu.lab.dto.EquipmentRequest;
import edu.nxu.lab.entity.Equipment;
import edu.nxu.lab.repository.EquipmentRepository;
import edu.nxu.lab.repository.ReservationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EquipmentService {

    private static final List<String> VALID_STATUS = List.of("AVAILABLE", "MAINTENANCE", "RETIRED");

    private final EquipmentRepository equipmentRepository;
    private final ReservationRepository reservationRepository;
    private final LaboratoryService laboratoryService;

    public EquipmentService(EquipmentRepository equipmentRepository,
                            ReservationRepository reservationRepository,
                            LaboratoryService laboratoryService) {
        this.equipmentRepository = equipmentRepository;
        this.reservationRepository = reservationRepository;
        this.laboratoryService = laboratoryService;
    }

    public Page<Equipment> search(String keyword, Long labId, String status, Pageable pageable) {
        String k = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        String s = (status == null || status.isBlank()) ? null : status;
        return equipmentRepository.search(k, labId, s, pageable);
    }

    public Equipment getRequired(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "设备不存在"));
    }

    public Equipment create(EquipmentRequest request) {
        validateStatus(request.getStatus());
        if (equipmentRepository.existsByCode(request.getCode())) {
            throw new BusinessException(400, "设备编号已存在");
        }
        Equipment equipment = new Equipment();
        apply(equipment, request);
        equipment.setCreatedAt(LocalDateTime.now());
        return equipmentRepository.save(equipment);
    }

    public Equipment update(Long id, EquipmentRequest request) {
        validateStatus(request.getStatus());
        Equipment equipment = getRequired(id);
        if (equipmentRepository.existsByCodeAndIdNot(request.getCode(), id)) {
            throw new BusinessException(400, "设备编号已存在");
        }
        apply(equipment, request);
        return equipmentRepository.save(equipment);
    }

    public void delete(Long id) {
        Equipment equipment = getRequired(id);
        // 已有有效预约的设备不允许删除，避免预约记录指向不存在的设备
        long active = reservationRepository.countByEquipmentIdAndStatus(id, "APPROVED")
                + reservationRepository.countByEquipmentIdAndStatus(id, "PENDING");
        if (active > 0) {
            throw new BusinessException(400, "该设备还有未结束的预约，不能删除");
        }
        equipmentRepository.delete(equipment);
    }

    private void apply(Equipment equipment, EquipmentRequest request) {
        equipment.setName(request.getName().trim());
        equipment.setCode(request.getCode().trim());
        equipment.setStatus(request.getStatus());
        equipment.setDescription(request.getDescription());
        equipment.setImagePath(request.getImagePath());
        equipment.setLab(laboratoryService.getRequired(request.getLabId()));
    }

    private void validateStatus(String status) {
        if (!VALID_STATUS.contains(status)) {
            throw new BusinessException(400, "设备状态只能是 AVAILABLE / MAINTENANCE / RETIRED");
        }
    }
}
