package com.tarasov.tic_tac_toe.lobby.invites;

import java.util.List;
import java.util.UUID;


public interface InvitationService {
    Invite sendInvite(Long fromUserId, Long toUserId);
    Invite acceptInvite(UUID inviteId, Long acceptingUserId);
    Invite declineInvite(UUID inviteId, Long decliningUserId);
    List<Invite> getPendingInvites(Long userId);
}