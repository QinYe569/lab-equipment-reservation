package edu.nxu.lab.repository;

import edu.nxu.lab.entity.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 我的预约（分页），最新的排在前面
    Page<Reservation> findByUserIdOrderByStartTimeDesc(Long userId, Pageable pageable);

    // 我的预约按状态过滤
    Page<Reservation> findByUserIdAndStatusOrderByStartTimeDesc(Long userId, String status, Pageable pageable);

    // 管理员按状态过滤（分页）
    Page<Reservation> findByStatusOrderByStartTimeDesc(String status, Pageable pageable);

    // 时间段冲突检测：同一设备、状态在给定集合内、且时间区间有重叠
    List<Reservation> findByEquipmentIdAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
            Long equipmentId, List<String> statuses, LocalDateTime endTime, LocalDateTime startTime);

    // 某设备的有效预约数
    long countByEquipmentIdAndStatus(Long equipmentId, String status);

    // 某用户的有效预约数
    long countByUserIdAndStatus(Long userId, String status);

    // 看板顶部统计
    long countByStatus(String status);

    // 数据看板用的条件查询：状态可空 + 关键字匹配设备名或用途
    @Query("select r from Reservation r "
            + "where (:status is null or r.status = :status) "
            + "and (:keyword is null or r.equipment.name like concat('%', :keyword, '%') "
            + "     or r.purpose like concat('%', :keyword, '%')) "
            + "order by r.startTime desc")
    Page<Reservation> search(@Param("status") String status,
                             @Param("keyword") String keyword,
                             Pageable pageable);
}
