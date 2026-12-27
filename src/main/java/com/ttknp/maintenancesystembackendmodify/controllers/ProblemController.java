package com.ttknp.maintenancesystembackendmodify.controllers;

import com.ttknp.maintenancesystembackendmodify.dto.ProblemDTO;
import com.ttknp.maintenancesystembackendmodify.entities.Problem;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;



@CommonRestAPI(configPath = "/api/problem")
public class ProblemController {

    private final ProblemDTO problemDTO;

    @Autowired
    public ProblemController(ProblemDTO problemDTO) {
        this.problemDTO = problemDTO;
    }

    @GetMapping(value = "/selectAll") // For dropdown | list on ui
    protected ResponseEntity<List<Problem>> selectAll() {
        return ResponseEntity.ok(problemDTO.findAll());
    }

    @GetMapping(value = "/selectOneIncludeInvoicesDetailAndCompany",params = "pid") // For table after choose dropdown
    protected ResponseEntity<Problem> selectOneIncludeInvoicesDetailAndCompany(Long pid) {
        return ResponseEntity.ok(problemDTO.findOneIncludeRelation(pid));
    }



}
