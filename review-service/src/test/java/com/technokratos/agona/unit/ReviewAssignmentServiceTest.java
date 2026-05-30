package com.technokratos.agona.unit;

import com.technokratos.agona.enums.AssignmentStatus;
import com.technokratos.agona.events.model.ReviewNotAvailableEvent;
import com.technokratos.agona.events.model.ReviewersAllocatedEvent;
import com.technokratos.agona.events.model.SubmissionInfo;
import com.technokratos.agona.events.push.AllocationReviewersProducerService;
import com.technokratos.agona.events.push.ReviewNotAvailableProducerService;
import com.technokratos.agona.mapper.ReviewAssignmentMapper;
import com.technokratos.agona.model.ReviewAssignment;
import com.technokratos.agona.repository.ReviewAssignmentRepository;
import com.technokratos.agona.service.ReviewAssignmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewAssignmentServiceTest {

    @Mock
    private ReviewAssignmentRepository reviewAssignmentRepository;

    @Mock
    private AllocationReviewersProducerService allocationReviewersProducerService;

    @Mock
    private ReviewNotAvailableProducerService reviewNotAvailableProducerService;

    @Mock
    private ReviewAssignmentMapper mapper;

    @InjectMocks
    private ReviewAssignmentService reviewAssignmentService;

    @Test
    void shouldSendReviewNotAvailableWhenFewerThanThreeSubmissions() {
        UUID taskId = UUID.randomUUID();
        ReviewersAllocatedEvent event = buildEvent(taskId, 2);

        reviewAssignmentService.allocateReviewers(event);

        ArgumentCaptor<ReviewNotAvailableEvent> captor = ArgumentCaptor.forClass(ReviewNotAvailableEvent.class);
        verify(reviewNotAvailableProducerService).send(captor.capture());
        assertThat(captor.getValue().taskId()).isEqualTo(taskId);
    }

    @Test
    void shouldCreateTwoAssignmentsPerStudentForNStudents() {
        UUID taskId = UUID.randomUUID();
        int n = 4;
        ReviewersAllocatedEvent event = buildEvent(taskId, n);

        when(reviewAssignmentRepository.saveAll(anyList())).thenReturn(List.of());
        when(mapper.toDto(anyList())).thenReturn(List.of());

        List<ReviewAssignment> result = reviewAssignmentService.allocateReviewers(event);

        ArgumentCaptor<List<ReviewAssignment>> captor = ArgumentCaptor.forClass(List.class);
        verify(reviewAssignmentRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).hasSize(n * 2);
    }

    @Test
    void shouldSendAllocationEventAfterCreatingAssignments() {
        UUID taskId = UUID.randomUUID();
        ReviewersAllocatedEvent event = buildEvent(taskId, 3);

        when(reviewAssignmentRepository.saveAll(anyList())).thenReturn(List.of());
        when(mapper.toDto(anyList())).thenReturn(List.of());

        reviewAssignmentService.allocateReviewers(event);

        verify(allocationReviewersProducerService).send(any());
    }

    @Test
    void shouldReturnEmptyListWhenFewerThanThreeSubmissions() {
        ReviewersAllocatedEvent event = buildEvent(UUID.randomUUID(), 1);

        List<ReviewAssignment> result = reviewAssignmentService.allocateReviewers(event);

        assertThat(result).isEmpty();
    }

    private ReviewersAllocatedEvent buildEvent(UUID taskId, int submissionsCount) {
        List<SubmissionInfo> submissions = java.util.stream.IntStream
                .range(0, submissionsCount)
                .mapToObj(i -> new SubmissionInfo(UUID.randomUUID(), UUID.randomUUID()))
                .toList();

        return ReviewersAllocatedEvent.builder()
                .taskId(taskId)
                .deadline(LocalDateTime.now().plusDays(7))
                .reviewDeadline(LocalDateTime.now().plusDays(14))
                .submissions(submissions)
                .build();
    }
}
