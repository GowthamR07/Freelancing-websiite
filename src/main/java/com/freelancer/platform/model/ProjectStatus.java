package com.freelancer.platform.model;

import java.util.Arrays;
import java.util.List;

/**
 * Project lifecycle. The rules for who may move a project live here,
 * so the service and the API response both use the same source.
 *
 * <pre>
 * PENDING      to IN_PROGRESS (freelancer accepts) or CANCELLED (either side)
 * IN_PROGRESS  to COMPLETED or CANCELLED (client only)
 * COMPLETED and CANCELLED are final.
 * </pre>
 */
public enum ProjectStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    public boolean canMoveTo(ProjectStatus next, Role actor) {
        return switch (this) {
            case PENDING -> next == CANCELLED || (next == IN_PROGRESS && actor == Role.FREELANCER);
            case IN_PROGRESS -> actor == Role.CLIENT && (next == COMPLETED || next == CANCELLED);
            case COMPLETED, CANCELLED -> false;
        };
    }

    public List<ProjectStatus> nextFor(Role actor) {
        return Arrays.stream(values()).filter(next -> canMoveTo(next, actor)).toList();
    }
}
