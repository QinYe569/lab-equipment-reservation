package edu.nxu.lab.controller;

import edu.nxu.lab.common.Result;
import edu.nxu.lab.entity.Laboratory;
import edu.nxu.lab.service.LaboratoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/laboratories")
public class LaboratoryController {

    private final LaboratoryService laboratoryService;

    public LaboratoryController(LaboratoryService laboratoryService) {
        this.laboratoryService = laboratoryService;
    }

    @GetMapping
    public Result<List<Laboratory>> list() {
        return Result.ok(laboratoryService.list());
    }

    @GetMapping("/{id}")
    public Result<Laboratory> detail(@PathVariable Long id) {
        return Result.ok(laboratoryService.getRequired(id));
    }
}
