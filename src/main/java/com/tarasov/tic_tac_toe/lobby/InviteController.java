package com.tarasov.tic_tac_toe.lobby;

import com.tarasov.tic_tac_toe.webSocket.events.InviteReceivedEvent;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.net.URI;


@RestController
@RequestMapping("/api/invites")
public class InviteController {

    @PostMapping
    public ResponseEntity<InviteReceivedEvent> invite(@RequestBody @Valid InviteRequest req,
                                                      @AuthenticationPrincipal ... me) {
        Invite invite = inviteService.create(me.id(), req.targetUserId()); // бросит 409/404
        messagingTemplate.convertAndSendToUser(targetUsername, "/queue/invite",
                InviteReceivedEvent.from(invite));
        return ResponseEntity.created(URI.create("/api/invites/" + invite.id())).body(...);
    }
}