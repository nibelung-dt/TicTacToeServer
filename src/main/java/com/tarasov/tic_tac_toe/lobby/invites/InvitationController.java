package com.tarasov.tic_tac_toe.lobby.invites;

import com.tarasov.tic_tac_toe.auth.AuthUser;
import com.tarasov.tic_tac_toe.lobby.dto.InviteRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/invites")
public class InvitationController {
    private static final Logger log = LoggerFactory.getLogger(InvitationController.class);

    private final InvitationService invitationService;

    @PostMapping("")
    public Invite sendInvite(@RequestBody @Valid InviteRequest req,
                             @AuthenticationPrincipal AuthUser me) {
        log.info("InvitationController - sendInvite : me.id()) =" + me.id());
        return invitationService.sendInvite(me.id(), req.targetUserId());
    }

    @PostMapping("/{inviteId}/accept")
    public Invite acceptInvite(@PathVariable UUID inviteId,
                               @AuthenticationPrincipal AuthUser me) {
        log.info("InvitationController: acceptInvite, userId={}, inviteId={}", me.id(), inviteId);
        return invitationService.acceptInvite(inviteId, me.id());
    }

    @PostMapping("/{inviteId}/decline")
    public Invite declineInvite(@PathVariable UUID inviteId,
                                @AuthenticationPrincipal AuthUser me) {
        log.info("InvitationController: declineInvite, userId={}, inviteId={}", me.id(), inviteId);
        return invitationService.declineInvite(inviteId, me.id());
    }

    @GetMapping("/pending")
    public List<Invite> getPendingInvites(@AuthenticationPrincipal AuthUser me) { //TODO нужно возвращать список имен
        log.info("InvitationController - getPendingInvites: me.id()) = " + me.id());

        return invitationService.getPendingInvites(me.id());
    }
}