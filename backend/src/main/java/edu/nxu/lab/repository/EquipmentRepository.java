package edu.nxu.lab.repository;

import edu.nxu.lab.entity.Equipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    // 派生查询①：按名称模糊查（Containing 对应 SQL 的 LIKE %?%）
    Page<Equipment> findByNameContaining(String keyword, Pageable pageable);

    // 派生查询②：按实验室查
    Page<Equipment> findByLabId(Long labId, Pageable pageable);

    // 派生查询③：名称模糊 + 实验室组合条件
    Page<Equipment> findByNameContainingAndLabId(String keyword, Long labId, Pageable pageable);

    // 派生查询④：统计某个实验室下的设备数
    long countByLabId(Long labId);

    // 设备编号唯一性校验
    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    // 条件查询（三条件均可为空）与分页合在一起，App 端换筛选条件时只调这一个接口
    @Query("select e from Equipment e "
            + "where (:keyword is null or e.name like concat('%', :keyword, '%')) "
            + "and (:labId is null or e.lab.id = :labId) "
            + "and (:status is null or e.status = :status)")
    Page<Equipment> search(@Param("keyword") String keyword,
                           @Param("labId") Long labId,
                           @Param("status") String status,
                           Pageable pageable);
}
