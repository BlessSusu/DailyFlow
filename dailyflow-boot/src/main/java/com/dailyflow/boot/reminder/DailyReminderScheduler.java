package com.dailyflow.boot.reminder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
public class DailyReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(DailyReminderScheduler.class);

    private final ReminderService reminderService;
    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String fromAddress;

    public DailyReminderScheduler(
            ReminderService reminderService,
            JavaMailSender mailSender,
            @Value("${dailyflow.reminder.mail-enabled:false}") boolean mailEnabled,
            @Value("${spring.mail.username:noreply@dailyflow.local}") String fromAddress) {
        this.reminderService = reminderService;
        this.mailSender = mailSender;
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
    }

    @Scheduled(cron = "0 */15 * * * *")
    public void sendReminders() {
        if (!mailEnabled) {
            return;
        }
        LocalTime now = LocalTime.now();
        int hour = now.getHour();
        int minute = now.getMinute();
        int slot = (minute / 15) * 15;
        for (ReminderSubscriptionEntity sub : reminderService.activeSubscriptions()) {
            int subSlot = (sub.getRemindMinute() / 15) * 15;
            if (sub.getRemindHour() == hour && subSlot == slot) {
                sendMail(sub);
            }
        }
    }

    private void sendMail(ReminderSubscriptionEntity sub) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(sub.getEmail());
            message.setSubject("DailyFlow 日报提醒");
            message.setText("该写今日日报啦！打开 DailyFlow 快速生成结构化汇报。");
            mailSender.send(message);
            log.info("Reminder sent to {}", sub.getEmail());
        } catch (Exception e) {
            log.warn("Failed to send reminder to {}: {}", sub.getEmail(), e.getMessage());
        }
    }
}
