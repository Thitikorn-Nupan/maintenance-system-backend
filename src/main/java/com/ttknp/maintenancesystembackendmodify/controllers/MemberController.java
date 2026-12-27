package com.ttknp.maintenancesystembackendmodify.controllers;

import com.ttknp.maintenancesystembackendmodify.dto.MemberDTO;
import com.ttknp.maintenancesystembackendmodify.entities.Member;
import com.ttknp.maintenancesystembackendmodify.helpers.custom_annotations.CommonRestAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CommonRestAPI(configPath = "/api/member")
public class MemberController {

    private final MemberDTO memberDTO;

    @Autowired
    public MemberController(MemberDTO memberDTO) {
        this.memberDTO = memberDTO;
    }

    @GetMapping(value = "/selectAll") // User only req this
    protected ResponseEntity<List<Member>> selectAll() {
        return ResponseEntity.ok(memberDTO.findAll());
    }

    @GetMapping(value = "/selectAllOnlyMid") //
    protected ResponseEntity<List<Long>> selectAllOnlyMid() {
        return ResponseEntity.ok(memberDTO.findAllOnlyMid());
    }

    @GetMapping(value = "/selectOne" ,params = "mid")
    protected ResponseEntity<Member> selectOne(Long mid) {
        return ResponseEntity.ok(memberDTO.findOneByPk(mid));
    }

    @GetMapping(value = "/selectOneIncludeInvoicesDetailAndProblem",params = "mid")
    protected ResponseEntity<Member> selectOneIncludeInvoicesDetailAndCompany(Long mid) {
        return ResponseEntity.ok(memberDTO.findOneIncludeRelation(mid));
    }

    @PostMapping(value = "/insertOne")
    public ResponseEntity<Boolean> insertOne(@RequestBody Member member) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(memberDTO.saveModel(member) > 0);
    }

    @PutMapping(value = "/updateOne")
    public ResponseEntity<Boolean> updateOne(@RequestBody Member member) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(memberDTO.editModelByPk(member) > 0);
    }


    @DeleteMapping(value = "/deleteOne",params = "mid")
    public ResponseEntity<Boolean> deleteOne(Long mid) {
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(memberDTO.removeModelByPk(mid) > 0);
    }

}
