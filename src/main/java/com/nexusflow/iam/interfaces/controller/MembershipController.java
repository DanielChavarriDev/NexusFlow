
package com.nexusflow.iam.interfaces.controller;

import com.nexusflow.iam.application.port.in.ActivateMembershipUseCase;
import com.nexusflow.iam.application.port.in.AssignRoleUseCase;
import com.nexusflow.iam.application.port.in.CreateMembershipUseCase;
import com.nexusflow.iam.application.port.in.DeactivateMembershipUseCase;
import com.nexusflow.iam.application.port.in.GetCompanyMembershipsUseCase;
import com.nexusflow.iam.application.port.in.GetMembershipByIdUseCase;
import com.nexusflow.iam.application.port.in.GetUserMembershipsUseCase;
import com.nexusflow.iam.domain.model.Membership;
import com.nexusflow.iam.interfaces.dto.request.CreateMembershipRequest;
import com.nexusflow.iam.interfaces.dto.response.MembershipResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/iam/memberships")
@Tag(name = "Membership Management", description = "Management of user-company memberships")
public class MembershipController {

    private final CreateMembershipUseCase createMembershipUseCase;
    private final ActivateMembershipUseCase activateMembershipUseCase;
    private final DeactivateMembershipUseCase deactivateMembershipUseCase;
    private final GetMembershipByIdUseCase getMembershipByIdUseCase;
    private final GetCompanyMembershipsUseCase getCompanyMembershipsUseCase;
    private final GetUserMembershipsUseCase getUserMembershipsUseCase;
    private final AssignRoleUseCase assignRoleUseCase;

    public MembershipController(
            CreateMembershipUseCase createMembershipUseCase,
            ActivateMembershipUseCase activateMembershipUseCase,
            DeactivateMembershipUseCase deactivateMembershipUseCase,
            GetMembershipByIdUseCase getMembershipByIdUseCase,
            GetCompanyMembershipsUseCase getCompanyMembershipsUseCase,
            GetUserMembershipsUseCase getUserMembershipsUseCase,
            AssignRoleUseCase assignRoleUseCase) {

        this.createMembershipUseCase = createMembershipUseCase;
        this.activateMembershipUseCase = activateMembershipUseCase;
        this.deactivateMembershipUseCase = deactivateMembershipUseCase;
        this.getMembershipByIdUseCase = getMembershipByIdUseCase;
        this.getCompanyMembershipsUseCase = getCompanyMembershipsUseCase;
        this.getUserMembershipsUseCase = getUserMembershipsUseCase;
        this.assignRoleUseCase = assignRoleUseCase;
    }

    @PostMapping
    @Operation(summary = "Create a membership", description = "Creates a pending membership for a user in the authenticated company")
    public ResponseEntity<MembershipResponse> createMembership(
            @Valid @RequestBody CreateMembershipRequest request) {

        var command = new CreateMembershipUseCase.Command(request.userId());

        Membership membership = createMembershipUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(MembershipResponse.fromDomain(membership));
    }

    @PostMapping("/{membershipId}/activate")
    @Operation(summary = "Activate a membership")
    public ResponseEntity<MembershipResponse> activateMembership(
            @PathVariable UUID membershipId) {

        var command = new ActivateMembershipUseCase.Command(membershipId);

        Membership membership = activateMembershipUseCase.execute(command);

        return ResponseEntity.ok(MembershipResponse.fromDomain(membership));
    }

    @PostMapping("/{membershipId}/deactivate")
    @Operation(summary = "Deactivate a membership")
    public ResponseEntity<MembershipResponse> deactivateMembership(
            @PathVariable UUID membershipId) {

        var command = new DeactivateMembershipUseCase.Command(membershipId);

        Membership membership = deactivateMembershipUseCase.execute(command);

        return ResponseEntity.ok(MembershipResponse.fromDomain(membership));
    }

    @GetMapping("/{membershipId}")
    @Operation(summary = "Get membership by ID")
    public ResponseEntity<MembershipResponse> getMembershipById(
            @PathVariable UUID membershipId) {

        Membership membership = getMembershipByIdUseCase.execute(membershipId);

        return ResponseEntity.ok(MembershipResponse.fromDomain(membership));
    }

    @GetMapping("/company")
    @Operation(summary = "Get company memberships")
    public ResponseEntity<List<MembershipResponse>> getCompanyMemberships() {

        List<MembershipResponse> memberships = getCompanyMembershipsUseCase.execute()
                .stream()
                .map(MembershipResponse::fromDomain)
                .toList();

        return ResponseEntity.ok(memberships);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user membership")
    public ResponseEntity<List<MembershipResponse>> getUserMemberships(
            @PathVariable UUID userId) {

        List<MembershipResponse> memberships = getUserMembershipsUseCase.execute(userId)
                .stream()
                .map(MembershipResponse::fromDomain)
                .toList();

        return ResponseEntity.ok(memberships);
    }

    @PostMapping("/{membershipId}/roles/{roleId}")
    @Operation(summary = "Assign a role to a membership", description = "Assigns an existing role to an active membership within the authenticated company")
    public ResponseEntity<Void> assignRole(
            @PathVariable UUID membershipId,
            @PathVariable UUID roleId) {

        var command = new AssignRoleUseCase.Command(membershipId, roleId);

        assignRoleUseCase.execute(command);

        return ResponseEntity.noContent().build();
    }
}