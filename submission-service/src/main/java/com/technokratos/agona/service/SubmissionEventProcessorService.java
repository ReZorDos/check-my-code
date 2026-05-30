package com.technokratos.agona.service;

import com.technokratos.agona.events.model.ReviewersAllocatedEvent;
import com.technokratos.agona.events.model.TaskDeadlineExpiredEvent;
import com.technokratos.agona.events.push.AllocationReviewersProducerService;
import com.technokratos.agona.mapper.SubmissionMapper;
import com.technokratos.agona.model.Submission;
import com.technokratos.agona.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubmissionEventProcessorService {

    private final SubmissionRepository submissionRepository;
    private final SubmissionMapper submissionMapper;
    private final AllocationReviewersProducerService allocationReviewersProducerService;

    @Transactional
    public void convertSubmissionsToEvent(TaskDeadlineExpiredEvent taskDeadlineExpiredEvent) {
        List<Submission> submissions = submissionRepository.findLatestSubmissionsByTaskWithFiles(taskDeadlineExpiredEvent.taskId());
        allocationReviewersProducerService.send(ReviewersAllocatedEvent.builder()
                .taskId(taskDeadlineExpiredEvent.taskId())
                .deadline(taskDeadlineExpiredEvent.deadline())
                .reviewDeadline(taskDeadlineExpiredEvent.reviewDeadline())
                .submissions(submissionMapper.toSubmissionInfo(submissions))
                .build()
        );
    }

}

