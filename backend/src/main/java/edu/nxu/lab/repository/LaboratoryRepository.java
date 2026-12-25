package edu.nxu.lab.repository;

import edu.nxu.lab.entity.Laboratory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LaboratoryRepository extends JpaRepository<Laboratory, Long> {

    // 下拉筛选用的实验室列表，按名称排序
    List<Laboratory> findAllByOrderByNameAsc();

    boolean existsByName(String name);
}
