package edu.nxu.lab.controller;

import edu.nxu.lab.entity.Reservation;
import edu.nxu.lab.repository.ReservationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private static final int PAGE_SIZE = 10;

    private final ReservationRepository reservationRepository;

    public DashboardController(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    // 后端数据看板：只做列表 + 条件查询，不做新增/编辑/删除
    @GetMapping
    public String dashboard(@RequestParam(required = false) String status,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        String s = (status == null || status.isBlank()) ? null : status;
        String k = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        Page<Reservation> result = reservationRepository.search(s, k, PageRequest.of(page, PAGE_SIZE));

        model.addAttribute("page", result);
        model.addAttribute("status", s == null ? "" : s);
        model.addAttribute("keyword", k == null ? "" : k);
        model.addAttribute("total", reservationRepository.count());
        model.addAttribute("pendingCount", reservationRepository.countByStatus("PENDING"));
        model.addAttribute("approvedCount", reservationRepository.countByStatus("APPROVED"));
        model.addAttribute("cancelledCount", reservationRepository.countByStatus("CANCELLED"));
        return "dashboard";
    }
}
