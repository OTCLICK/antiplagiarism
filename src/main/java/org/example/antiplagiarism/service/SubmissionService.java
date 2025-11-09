package org.example.antiplagiarism.service;

import jakarta.validation.ValidationException;
import org.example.antiplagiarism.config.RabbitMQConfig;
import org.example.antiplagiarism.dto.GradeResponse;
import org.example.antiplagiarism.dto.WorkSubmissionRequest;
import org.example.antiplagiarism.dto.WorkSubmissionResponse;
import org.example.antiplagiarism.exception.ResourceNotFoundException;
import org.example.antiplagiarism.events.WorkSubmittedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class SubmissionService {

    private final Map<String, WorkSubmissionResponse> submissions = new ConcurrentHashMap<>();
    private final Set<String> submissionKeys = ConcurrentHashMap.newKeySet();
    private final RabbitTemplate rabbitTemplate;

    public SubmissionService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public WorkSubmissionResponse submitWork(WorkSubmissionRequest request) {
        String key = request.studentId() + "_" + request.title();
        if (submissionKeys.contains(key)) {
            throw new ValidationException("Работа с таким названием уже была загружена этим студентом");
        }

        String workId = UUID.randomUUID().toString();
        WorkSubmissionResponse response = new WorkSubmissionResponse(
                workId,
                request.title(),
                request.studentId(),
                LocalDateTime.now()
        );

        submissions.put(workId, response);
        submissionKeys.add(key);

        sendWorkSubmittedEvent(response);


        return response;
    }

    public WorkSubmissionResponse getWorkById(String workId) {
        WorkSubmissionResponse work = submissions.get(workId);
        if (work == null) {
            throw new ResourceNotFoundException("Работа", workId);
        }
        return work;
    }

    public List<WorkSubmissionResponse> getAllWorks() {
        return new ArrayList<>(submissions.values());
    }

    private void sendWorkSubmittedEvent(WorkSubmissionResponse response) {
        WorkSubmittedEvent event = new WorkSubmittedEvent(
                response.getWorkId(),
                response.getTitle(),
                response.getStudentId(),
                response.getWorkedAt()
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, RabbitMQConfig.ROUTING_KEY_WORK_SUBMITTED, event);
    }
}
