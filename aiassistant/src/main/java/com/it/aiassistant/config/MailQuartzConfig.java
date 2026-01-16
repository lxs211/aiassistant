package com.it.aiassistant.config;

import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MailQuartzConfig {
    // 配置 JobDetail 绑定 MailNotifyQuartzJob
    @Bean
    public JobDetail mailNotifyJobDetail() {
        return JobBuilder.newJob(MailNotifyQuartzJob.class)
                .withIdentity("mailNotifyJob", "mailJobGroup")
                .storeDurably()
                .build();
    }

    // 配置 Cron 触发器（示例：每天10点执行，对应原 Cron 逻辑）
    @Bean
    public Trigger mailNotifyCronTrigger() {
//        CronScheduleBuilder cronScheduleBuilder = CronScheduleBuilder.cronSchedule("0 0 9 * * ?");
        CronScheduleBuilder cronScheduleBuilder = CronScheduleBuilder.cronSchedule("0 25 13 * * ?");
        return TriggerBuilder.newTrigger()
                .forJob(mailNotifyJobDetail())
                .withIdentity("mailNotifyCronTrigger", "mailTriggerGroup")
                .withSchedule(cronScheduleBuilder)
                .build();
    }
}