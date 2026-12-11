
package com.bizpulse.membership.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bizpulse.membership.dto.AddMemberRequest;
import com.bizpulse.membership.dto.MembershipResponse;
import com.bizpulse.membership.dto.UpdateMemberRoleRequest;
import com.bizpulse.membership.service.BusinessMembershipService;


import jakarta.validation.Valid;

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

    @PostMapping
    @PreAuthorize("@businessAuthorization.canManageMembers()")
    @ResponseStatus(HttpStatus.CREATED)
    public MembershipResponse addMember(
            @Valid @RequestBody AddMemberRequest request) {
        return membershipService.addMember(request);
    }

    @PatchMapping("/{membershipId}/role")
    @PreAuthorize("@businessAuthorization.canManageMemberRoles()")
    public MembershipResponse updateMemberRole(
            @PathVariable Long membershipId,
            @Valid @RequestBody UpdateMemberRoleRequest request) {
        return membershipService.updateMemberRole(membershipId, request);
    }

    @DeleteMapping("/{membershipId}")

    @PreAuthorize("@businessAuthorization.canManageMemberRoles()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@PathVariable Long membershipId) {
        membershipService.removeMember(membershipId);
    }
}
