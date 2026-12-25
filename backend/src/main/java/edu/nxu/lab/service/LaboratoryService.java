package edu.nxu.lab.service;

import edu.nxu.lab.common.BusinessException;
import edu.nxu.lab.entity.Laboratory;
import edu.nxu.lab.repository.LaboratoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LaboratoryService {

    private final LaboratoryRepository laboratoryRepository;

    public LaboratoryService(LaboratoryRepository laboratoryRepository) {
        this.laboratoryRepository = laboratoryRepository;
    }

    public List<Laboratory> list() {
        return laboratoryRepository.findAllByOrderByNameAsc();
    }

    public Laboratory getRequired(Long id) {
        return laboratoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "实验室不存在"));
    }
}
