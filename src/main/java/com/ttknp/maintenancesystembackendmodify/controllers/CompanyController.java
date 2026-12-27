package com.ttknp.maintenancesystembackendmodify.controllers;

import com.ttknp.maintenancesystembackendmodify.dto.CompanyDTO;
import com.ttknp.maintenancesystembackendmodify.entities.Company;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@CommonRestAPI(configPath = "/api/company")
public class CompanyController {

    private final CompanyDTO companyDTO;

    @Autowired
    public CompanyController(CompanyDTO companyDTO) {
        this.companyDTO = companyDTO;
    }
    
    @GetMapping(value = "/selectAll") // User only req this
    protected ResponseEntity<List<Company>> selectAll() {
        return ResponseEntity.ok(companyDTO.findAll());
    }

    @GetMapping(value = "/selectAllOnlyCid")
    protected ResponseEntity<List<Long>> selectAllOnlyCid() {
        return ResponseEntity.ok(companyDTO.findAllOnlyCid());
    }

    @GetMapping(value = "/selectOne" ,params = "cid")
    protected ResponseEntity<Company> selectOne(Long cid) {
        return ResponseEntity.ok(companyDTO.findOneByPk(cid));
    }

    @PostMapping(value = "/insertOne")
    public ResponseEntity<Boolean> insertOne(@RequestBody Company company) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(companyDTO.saveModel(company) > 0);
    }

    @PutMapping(value = "/updateOne")
    public ResponseEntity<Boolean> updateOne(@RequestBody Company company) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(companyDTO.editModelByPk(company) > 0);
    }


    @DeleteMapping(value = "/deleteOne",params = "cid")
    public ResponseEntity<Boolean> deleteOne(Long cid) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(companyDTO.removeModelByPk(cid) > 0);
    }


}
