package edu.nxu.lab.controller;

import edu.nxu.lab.common.Result;
import edu.nxu.lab.dto.EquipmentRequest;
import edu.nxu.lab.entity.Equipment;
import edu.nxu.lab.service.EquipmentService;
import edu.nxu.lab.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/equipments")
public class EquipmentController {

    private final EquipmentService equipmentService;
    private final UserService userService;

    public EquipmentController(EquipmentService equipmentService, UserService userService) {
        this.equipmentService = equipmentService;
        this.userService = userService;
    }

    // 条件查询 + 分页：keyword / labId / status 都可空，page 从 0 开始
    @GetMapping
    public Result<Page<Equipment>> list(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Long labId,
                                        @RequestParam(required = false) String status,
                                        Pageable pageable) {
        return Result.ok(equipmentService.search(keyword, labId, status, pageable));
    }

    @GetMapping("/{id}")
    public Result<Equipment> detail(@PathVariable Long id) {
        return Result.ok(equipmentService.getRequired(id));
    }

    // 管理员新增设备
    @PostMapping
    public Result<Equipment> create(@RequestAttribute("currentUserId") Long currentUserId,
                                    @Valid @RequestBody EquipmentRequest request) {
        userService.requireAdmin(currentUserId);
        return Result.ok(equipmentService.create(request));
    }

    // 管理员修改设备
    @PutMapping("/{id}")
    public Result<Equipment> update(@RequestAttribute("currentUserId") Long currentUserId,
                                    @PathVariable Long id,
                                    @Valid @RequestBody EquipmentRequest request) {
        userService.requireAdmin(currentUserId);
        return Result.ok(equipmentService.update(id, request));
    }

    // 管理员删除设备
    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute("currentUserId") Long currentUserId,
                               @PathVariable Long id) {
        userService.requireAdmin(currentUserId);
        equipmentService.delete(id);
        return Result.ok();
    }
}
