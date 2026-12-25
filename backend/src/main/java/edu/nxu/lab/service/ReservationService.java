package edu.nxu.lab.service;

import edu.nxu.lab.common.BusinessException;
import edu.nxu.lab.dto.ReservationRequest;
import edu.nxu.lab.entity.Equipment;
import edu.nxu.lab.entity.Reservation;
import edu.nxu.lab.repository.EquipmentRepository;
import edu.nxu.lab.repository.ReservationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    // 占用时间段的状态：待审核与已通过都算占用，避免同一时段被重复提交
    private static final List<String> OCCUPY_STATUS = List.of("PENDING", "APPROVED");

    private final ReservationRepository reservationRepository;
    private final EquipmentRepository equipmentRepository;
    private final EquipmentService equipmentService;
    private final UserService userService;

    public ReservationService(ReservationRepository reservationRepository,
                              EquipmentRepository equipmentRepository,
                              EquipmentService equipmentService,
                              UserService userService) {
        this.reservationRepository = reservationRepository;
        this.equipmentRepository = equipmentRepository;
        this.equipmentService = equipmentService;
        this.userService = userService;
    }

    public Reservation create(Long userId, ReservationRequest request) {
        Equipment equipment = equipmentService.getRequired(request.getEquipmentId());
        if (!"AVAILABLE".equals(equipment.getStatus())) {
            throw new BusinessException(400, "该设备当前不可预约");
        }
        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new BusinessException(400, "结束时间必须晚于开始时间");
        }
        if (request.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(400, "开始时间必须晚于当前时间");
        }
        List<Reservation> conflicts = reservationRepository
                .findByEquipmentIdAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                        equipment.getId(), OCCUPY_STATUS, request.getEndTime(), request.getStartTime());
        if (!conflicts.isEmpty()) {
            throw new BusinessException(400, "该时间段已被预约，请更换时间");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(userService.getRequired(userId));
        reservation.setEquipment(equipment);
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setPurpose(request.getPurpose().trim());
        reservation.setStatus("PENDING");
        reservation.setCreatedAt(LocalDateTime.now());
        return reservationRepository.save(reservation);
    }

    public Page<Reservation> mine(Long userId, String status, Pageable pageable) {
        if (status == null || status.isBlank()) {
            return reservationRepository.findByUserIdOrderByStartTimeDesc(userId, pageable);
        }
        return reservationRepository.findByUserIdAndStatusOrderByStartTimeDesc(userId, status, pageable);
    }

    public Reservation detail(Long userId, Long id) {
        Reservation reservation = getRequired(id);
        boolean owner = reservation.getUser().getId().equals(userId);
        boolean admin = "ADMIN".equals(userService.getRequired(userId).getRole());
        if (!owner && !admin) {
            throw new BusinessException(403, "无权限查看他人的预约");
        }
        return reservation;
    }

    public Reservation cancel(Long userId, Long id) {
        Reservation reservation = getRequired(id);
        if (!reservation.getUser().getId().equals(userId)) {
            throw new BusinessException(403, "只能取消自己的预约");
        }
        if (!"PENDING".equals(reservation.getStatus()) && !"APPROVED".equals(reservation.getStatus())) {
            throw new BusinessException(400, "该预约已结束或已取消");
        }
        reservation.setStatus("CANCELLED");
        return reservationRepository.save(reservation);
    }

    public Page<Reservation> all(String status, Pageable pageable) {
        if (status == null || status.isBlank()) {
            return reservationRepository.findAll(pageable);
        }
        return reservationRepository.findByStatusOrderByStartTimeDesc(status, pageable);
    }

    public Reservation audit(Long operatorId, Long id, String status) {
        userService.requireAdmin(operatorId);
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BusinessException(400, "审核结果只能是 APPROVED 或 REJECTED");
        }
        Reservation reservation = getRequired(id);
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new BusinessException(400, "只有待审核的预约可以审核");
        }
        if ("APPROVED".equals(status)) {
            // 审核通过前再查一次冲突，防止两条待审核记录时段重叠
            List<Reservation> conflicts = reservationRepository
                    .findByEquipmentIdAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                            reservation.getEquipment().getId(), List.of("APPROVED"),
                            reservation.getEndTime(), reservation.getStartTime());
            if (!conflicts.isEmpty()) {
                throw new BusinessException(400, "该时间段已有通过的预约，不能重复通过");
            }
            // 设备被预约时同步确认设备存在且可预约
            Equipment equipment = equipmentRepository.findById(reservation.getEquipment().getId())
                    .orElseThrow(() -> new BusinessException(404, "设备不存在"));
            if (!"AVAILABLE".equals(equipment.getStatus())) {
                throw new BusinessException(400, "该设备当前不可预约");
            }
        }
        reservation.setStatus(status);
        return reservationRepository.save(reservation);
    }

    private Reservation getRequired(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "预约记录不存在"));
    }
}
