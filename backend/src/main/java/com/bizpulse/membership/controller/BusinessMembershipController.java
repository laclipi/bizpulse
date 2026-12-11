
package com.bizpulse.membership.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizpulse.membership.dto.MembershipResponse;
import com.bizpulse.membership.service.BusinessMembershipService;

@RestController
@RequestMapping("/api/v1/businesses/members")
public class BusinessMembershipController {

    private final BusinessMembershipService membershipService;

    public BusinessMembershipController(
            BusinessMembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @GetMapping
    public List<MembershipResponse> findAllMembers() {
        return membershipService.findAllMembers();
    }
}
