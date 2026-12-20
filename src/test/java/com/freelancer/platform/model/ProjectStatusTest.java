package com.freelancer.platform.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.freelancer.platform.model.ProjectStatus.CANCELLED;
import static com.freelancer.platform.model.ProjectStatus.COMPLETED;
import static com.freelancer.platform.model.ProjectStatus.IN_PROGRESS;
import static com.freelancer.platform.model.ProjectStatus.PENDING;
import static org.assertj.core.api.Assertions.assertThat;

class ProjectStatusTest {

    @Test
    void onlyTheFreelancerCanAcceptAPendingProject() {
        assertThat(PENDING.nextFor(Role.FREELANCER)).isEqualTo(List.of(IN_PROGRESS, CANCELLED));
        assertThat(PENDING.nextFor(Role.CLIENT)).isEqualTo(List.of(CANCELLED));
    }

    @Test
    void onlyTheClientCanFinishAProjectInProgress() {
        assertThat(IN_PROGRESS.nextFor(Role.CLIENT)).isEqualTo(List.of(COMPLETED, CANCELLED));
        assertThat(IN_PROGRESS.nextFor(Role.FREELANCER)).isEmpty();
    }

    @Test
    void finishedProjectsCannotChange() {
        for (Role role : Role.values()) {
            assertThat(COMPLETED.nextFor(role)).isEmpty();
            assertThat(CANCELLED.nextFor(role)).isEmpty();
        }
    }
}
