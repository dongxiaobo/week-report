package com.weeklyreport.service;

import com.weeklyreport.controller.dto.GenerateAndSendEmailRequest;
import com.weeklyreport.entity.EmailSender;
import com.weeklyreport.entity.EmailRecipient;
import com.weeklyreport.entity.ScheduleTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 定时任务执行器：
 * 1. 定时扫描已启用的任务；
 * 2. 根据任务的 cron 表达式判断是否在当前时间触发；
 * 3. 为当前任务设置发件人相关的环境变量；
 * 4. 调用 {@link McpEmailService#generateAndSendEmail(GenerateAndSendEmailRequest)} 发送邮件。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduleTaskExecutor {

    private static final String JSON_DATA_FILE = "D:\\python\\周报_需求明细_en.json";
    private static final String KEY_DESC_FILE = "D:\\python\\周报_需求明细_en_key_descriptions.json";

    private final ScheduleTaskService scheduleTaskService;
    private final EmailSenderService emailSenderService;
    private final EmailRecipientService emailRecipientService;
    private final McpEmailService mcpEmailService;

    /**
     * 每分钟检查一次任务列表，按各自的 cron 表达式决定是否触发。
     * 这里选择「统一调度 + CronExpression 判断」，避免为每条任务动态注册 / 取消调度器，整体实现更简洁可控。
     */
    @Scheduled(cron = "0 * * * * *")
    public void dispatchScheduledTasks() {
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        List<ScheduleTask> tasks = scheduleTaskService.listAll();
        if (tasks == null || tasks.isEmpty()) {
            return;
        }
        for (ScheduleTask task : tasks) {
            try {
                if (!shouldRun(task, now)) {
                    continue;
                }
                executeTask(task, now);
            } catch (Exception e) {
                log.error("执行定时任务失败, taskId={}", task.getId(), e);
            }
        }
    }

    private boolean shouldRun(ScheduleTask task, LocalDateTime now) {
        if (task == null || task.getEnabled() == null || task.getEnabled() != 1) {
            return false;
        }
        String cron = task.getCronExpression();
        if (!StringUtils.hasText(cron)) {
            log.warn("任务未配置 cron 表达式, 跳过, taskId={}", task.getId());
            return false;
        }
        CronExpression cronExpression;
        try {
            cronExpression = CronExpression.parse(cron);
        } catch (IllegalArgumentException ex) {
            log.warn("任务 cron 表达式非法, 跳过, taskId={}, cron={}", task.getId(), cron);
            return false;
        }

        // 利用 CronExpression.next(from) 判断在上一个调度周期到现在之间是否有触发点
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime from = now.minusMinutes(1).atZone(zoneId);
        ZonedDateTime until = now.atZone(zoneId);
        ZonedDateTime next = cronExpression.next(from);
        return next != null && !next.isAfter(until);
    }

    private void executeTask(ScheduleTask task, LocalDateTime now) {
        if (task.getSenderId() == null) {
            log.warn("任务未配置发件人, 跳过执行, taskId={}", task.getId());
            return;
        }
        EmailSender sender = emailSenderService.getById(task.getSenderId());
        if (sender == null) {
            log.warn("未找到任务对应的发件人, taskId={}, senderId={}", task.getId(), task.getSenderId());
            return;
        }


        GenerateAndSendEmailRequest request = new GenerateAndSendEmailRequest();
        request.setJsonDataFile(JSON_DATA_FILE);
        request.setKeyDescFile(KEY_DESC_FILE);
        request.setSubject(task.getSubject());
        request.setBody(task.getContent());
        request.setRecipients(parseRecipients(task.getRecipientIds()));
        request.setSender(sender.getEmail());
        request.setPassword(sender.getPassword());
        request.setName(sender.getName());

        String result = mcpEmailService.generateAndSendEmail(request);
        log.info("定时任务执行完成, taskId={}, result={}", task.getId(), result);

        // 更新任务最近执行时间
        task.setLastRunTime(now);
        scheduleTaskService.save(task);
    }

    private List<String> parseRecipients(String recipientIds) {
        List<String> recipients = new ArrayList<>();
        if (!StringUtils.hasText(recipientIds)) {
            return recipients;
        }
        for (String part : recipientIds.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                Long recipientId = Long.valueOf(trimmed);
                EmailRecipient recipient = emailRecipientService.getById(recipientId);
                if (recipient != null && StringUtils.hasText(recipient.getEmail())) {
                    recipients.add(recipient.getEmail());
                } else {
                    log.warn("根据收件人ID未找到有效邮箱, recipientId={}", recipientId);
                }
            } catch (NumberFormatException ex) {
                log.warn("收件人ID格式非法, 值={}", trimmed);
            }
        }
        return recipients;
    }


   
}

