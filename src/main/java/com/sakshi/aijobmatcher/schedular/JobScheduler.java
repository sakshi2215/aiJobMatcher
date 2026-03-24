package com.sakshi.aijobmatcher.schedular;


import com.sakshi.aijobmatcher.service.JobFetchService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobScheduler {

    private final JobFetchService jobFetchService;

    // Every 12 hours
    @Scheduled(cron = "0 0 */12 * * *")
    public void fetchJobs() {
        jobFetchService.fetchAndStoreJobs();
    }
}