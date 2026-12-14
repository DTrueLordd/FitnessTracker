package org.example.sport_app.Cleanup;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.sport_app.Repository.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
@AllArgsConstructor
@Slf4j
@Component
public class CleanupScheduler {
    private final UserRepository userRepository;

    @Scheduled(cron = "${app.anonymous.cleanup-cron:0 0 2 * * *}")
    @Transactional
    public void cleanupExpiredUsers() {
        int deletedCount = userRepository.deleteExpiredTempUsers(LocalDateTime.now());
        log.info("Cleaned up {} expired anonymous users", deletedCount);
    }
}
