package edu.nxu.lab.controller;

import edu.nxu.lab.common.Result;
import edu.nxu.lab.dto.AuditRequest;
import edu.nxu.lab.dto.ReservationRequest;
import edu.nxu.lab.entity.Reservation;
import edu.nxu.lab.service.ReservationService;
import edu.nxu.lab.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final UserService userService;

    public ReservationController(ReservationService reservationService, UserService userService) {
        this.reservationService = reservationService;
        this.userService = userService;
    }

    // 提交预约（前端校验之外，后端再校验时间与冲突）
    @PostMapping
    public Result<Reservation> create(@RequestAttribute("currentUserId") Long currentUserId,
                                      @Valid @RequestBody ReservationRequest request) {
        return Result.ok(reservationService.create(currentUserId, request));
    }

    // 我的预约（分页 + 状态过滤）
    @GetMapping("/my")
    public Result<Page<Reservation>> mine(@RequestAttribute("currentUserId") Long currentUserId,
                                          @RequestParam(required = false) String status,
                                          Pageable pageable) {
        return Result.ok(reservationService.mine(currentUserId, status, pageable));
    }

    // 管理员查看全部预约
    @GetMapping
    public Result<Page<Reservation>> all(@RequestAttribute("currentUserId") Long currentUserId,
                                         @RequestParam(required = false) String status,
                                         Pageable pageable) {
        userService.requireAdmin(currentUserId);
        return Result.ok(reservationService.all(status, pageable));
    }

    @GetMapping("/{id}")
    public Result<Reservation> detail(@RequestAttribute("currentUserId") Long currentUserId,
                                      @PathVariable Long id) {
        return Result.ok(reservationService.detail(currentUserId, id));
    }

    // 取消预约
    @PutMapping("/{id}/cancel")
    public Result<Reservation> cancel(@RequestAttribute("currentUserId") Long currentUserId,
                                      @PathVariable Long id) {
        return Result.ok(reservationService.cancel(currentUserId, id));
    }

    // 管理员审核通过或驳回
    @PutMapping("/{id}/audit")
    public Result<Reservation> audit(@RequestAttribute("currentUserId") Long currentUserId,
                                     @PathVariable Long id,
                                     @Valid @RequestBody AuditRequest request) {
        return Result.ok(reservationService.audit(currentUserId, id, request.getStatus()));
    }
}
