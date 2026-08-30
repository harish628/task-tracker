package com.harish.tasktracker.service;

import com.harish.tasktracker.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Value("${notifications.sns.enabled:false}")
    private boolean snsEnabled;

    @Value("${notifications.sns.topic-arn:}")
    private String topicArn;

    @Value("${notifications.sns.region:ap-south-1}")
    private String region;

    public void notifyTaskCompleted(Task task) {
        String message = "Task completed: [" + task.getId() + "] " + task.getTitle();

        if (!snsEnabled || topicArn.isBlank()) {
            // Local/dev fallback - just log it instead of failing the request.
            log.info("SNS disabled - would have published: {}", message);
            return;
        }

        try (SnsClient snsClient = SnsClient.builder().region(Region.of(region)).build()) {
            PublishRequest request = PublishRequest.builder()
                    .topicArn(topicArn)
                    .subject("Task Tracker Notification")
                    .message(message)
                    .build();
            snsClient.publish(request);
            log.info("Published SNS notification for task {}", task.getId());
        } catch (Exception e) {
            // Notification failure should never break the actual task update.
            log.error("Failed to publish SNS notification for task {}: {}", task.getId(), e.getMessage());
        }
    }
}
