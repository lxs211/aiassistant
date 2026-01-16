package com.it.aiassistant.config;

import com.it.aiassistant.entity.Task;
import com.it.aiassistant.entity.User;
import com.it.aiassistant.service.TaskService;
import com.it.aiassistant.service.UserService;
import com.it.aiassistant.utils.MailSendUtils;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 基于 Quartz 的定期邮件通知定时任务（彻底移除原生 @Scheduled 注解）
 */
@Component
public class MailNotifyQuartzJob implements Job {

    @Autowired
    private MailSendUtils mailSendUtils;

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    /**
     * Quartz 任务唯一执行入口（替代原有的 @Scheduled 注解方法）
     * 整合原有的固定频率、Cron 表达式对应的邮件发送逻辑（可根据业务选择保留/拆分）
     * @param jobExecutionContext 任务执行上下文（包含任务、触发器、参数等信息）
     * @throws JobExecutionException 任务执行异常（封装邮件发送等业务异常）
     */
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        try {


            //  原 Cron 表达式对应邮件逻辑（整合到 Quartz 执行方法中）
            sendCronExpressionMail();

        } catch (jakarta.mail.MessagingException e) {
            // 邮件发送失败，封装为 Quartz 任务执行异常，便于调度器记录和后续重试
            throw new JobExecutionException("Quartz 定期邮件通知任务执行失败：邮件发送异常", e);
        }
    }



    private void sendCronExpressionMail() throws jakarta.mail.MessagingException {
        String subject = "【定期通知】每日任务提醒";
        // 1. 定义时间格式化器（复用，提升性能）
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDateTime now = LocalDateTime.now();
        String currentTime = now.format(dateTimeFormatter);
        String currentDate = now.format(dateFormatter); // 当天日期（用于筛选当天任务）

        // 2. 获取所有数据
        List<User> allUsers = userService.getAllUsers();
        List<Task> allTasks = taskService.getAllTask();

        // 3. 第一步：更新超期任务状态（endTime < 当前时间 且 状态为0未开始 → 强制设为1处理完，或根据业务调整）
        updateOverdueTaskStatus(allTasks, now);

        // 4. 第二步：遍历所有启用状态的用户，发送专属当天任务邮件
        for (User user : allUsers) {
            // 过滤：只给启用状态（status=1）的用户发送邮件，且用户邮箱不为空/不为空字符串
            if (user.getStatus() == 1 && user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
                // 4.1 筛选该用户的「当天任务」（假设Task有userId字段关联用户，有endTime字段判断日期）
                List<Task> userTodayTasks = filterUserTodayTasks(allTasks, user.getId(), currentDate);

                // 4.2 动态构建用户专属HTML邮件内容
                String htmlContent = buildUserTaskHtmlContent(user, currentTime, userTodayTasks);

                // 4.3 发送邮件（收件人为用户的邮箱，主题可添加用户昵称更友好）
                String userSubject = String.format("【定期通知】%s，您的每日任务提醒",
                        user.getNickname() != null ? user.getNickname() : user.getUsername());
                mailSendUtils.sendHtmlMail(user.getEmail().trim(), userSubject, htmlContent);

                System.out.printf("已给用户【%s】（邮箱：%s）发送当天任务提醒邮件，当前时间：%s，任务数量：%d%n",
                        user.getUsername(), user.getEmail(), currentTime, userTodayTasks.size());
            }
        }

        System.out.println("Cron表达式邮件发送任务执行完成，当前时间：" + currentTime);
    }

    /**
     * 更新超期任务状态：endTime < 当前时间 且 状态为0（未开始）→ 可根据业务设为1（处理完）或保留0
     * @param allTasks 所有任务列表
     * @param now 当前系统时间
     */
    private void updateOverdueTaskStatus(List<Task> allTasks, LocalDateTime now) {
        for (Task task : allTasks) {
            // 假设Task有endTime(LocalDateTime)、getStatus()、setStatus(Integer)方法
            if (task.getEndTime() != null && task.getEndTime().isBefore(now) && task.getStatus() == 0) {
                // 业务规则：超期未开始的任务，强制标记为处理完（或根据需求调整逻辑）
                task.setStatus(1);
                // 持久化到数据库（实际项目中添加）
                 taskService.updateById(task);
            }
        }
    }

    /**
     * 筛选指定用户的当天任务
     * @param allTasks 所有任务列表
     * @param userId 用户ID（关联Task和User）
     * @param currentDate 当天日期（格式：yyyy-MM-dd）
     * @return 该用户的当天任务列表
     */
    private List<Task> filterUserTodayTasks(List<Task> allTasks, String userId, String currentDate) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        List<Task> userTodayTasks = new ArrayList<>();

        for (Task task : allTasks) {
            // 条件1：任务关联当前用户  条件2：任务截止时间是当天
            if (userId.equals(task.getUserId()) && task.getEndTime() != null) {
                String taskDate = task.getEndTime().format(dateFormatter);
                if (currentDate.equals(taskDate)) {
                    userTodayTasks.add(task);
                }
            }
        }

        return userTodayTasks;
    }

    /**
     * 构建用户专属的任务提醒HTML邮件内容（仅保留0未开始、1处理完两个状态）
     */
    private String buildUserTaskHtmlContent(User user, String currentTime, List<Task> userTodayTasks) {
        // 1. 动态拼接多任务表格行
        StringBuilder taskTableRows = new StringBuilder();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (Task task : userTodayTasks) {
            // 状态映射：0→未开始（蓝色），1→处理完（绿色）
            String statusColor = task.getStatus() == 0 ? "#17a2b8" : "#28a745";
            String statusDesc = task.getStatus() == 0 ? "未开始" : "处理完";

            // 拼接单个任务的表格行（假设Task有taskName、endTime字段）
            taskTableRows.append("<tr>")
                    .append("<td>").append(task.getTitle() != null ? task.getTitle() : "未命名任务").append("</td>")
                    .append("<td>").append(task.getEndTime().format(dateTimeFormatter)).append("</td>")
                    .append("<td style='color: ").append(statusColor).append("; font-weight: 600;'>")
                    .append(statusDesc).append("</td>")
                    .append("</tr>");
        }

        // 2. 若用户当天无任务，添加默认提示行
        if (userTodayTasks.isEmpty()) {
            taskTableRows.append("<tr>")
                    .append("<td colspan='3' style='color: #888888; padding: 20px;'>")
                    .append("恭喜您，当天暂无待处理任务！")
                    .append("</td>")
                    .append("</tr>");
        }

        // 3. 构建美观的HTML内容
        return "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<style>" +
                "body {font-family: 'Microsoft YaHei', 'Arial', sans-serif; background-color: #f5f8fa; margin: 0; padding: 20px;}" +
                ".mail-container {max-width: 600px; margin: 0 auto; background-color: #ffffff; border-radius: 12px; box-shadow: 0 2px 15px rgba(0, 0, 0, 0.08); padding: 30px;}" +
                ".mail-title {color: #0056b3; font-size: 20px; font-weight: 600; text-align: center; margin-bottom: 25px; padding-bottom: 15px; border-bottom: 1px solid #e9f0f5;}" +
                ".mail-content {font-size: 15px; color: #333333; line-height: 1.8; margin-bottom: 25px;}" +
                ".highlight-text {color: #dc3545; font-weight: 600;}" +
                ".nickname-text {color: #0056b3; font-weight: 600;}" +
                ".task-table {width: 100%; border-collapse: collapse; font-size: 14px; margin-bottom: 20px;}" +
                ".task-table th {background-color: #0056b3; color: #ffffff; padding: 12px; text-align: center; font-weight: 600; border: 1px solid #dee2e6;}" +
                ".task-table td {padding: 12px; text-align: center; color: #555555; border: 1px solid #dee2e6;}" +
                ".task-table tr:nth-child(even) {background-color: #f8f9fa;}" +
                ".task-table tr:hover {background-color: #e9f5ff;}" +
                ".mail-footer {font-size: 12px; color: #888888; text-align: center; margin-top: 30px; padding-top: 15px; border-top: 1px solid #e9f0f5;}" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='mail-container'>" +
                "<h2 class='mail-title'>每日任务定时通知</h2>" +
                "<div class='mail-content'>" +
                // 昵称使用新增的 .nickname-text 类（深蓝色），不再使用红色高亮
                "<p>尊敬的 <span class='nickname-text'>" + (user.getNickname() != null ? user.getNickname() : user.getUsername()) + "</span>，您好！</p>" +
                "<p>这是一封每日10点自动发送的任务提醒邮件，当前系统时间：<span class='highlight-text'>" + currentTime + "</span></p>" +
                "<p>您当天共有 <span class='highlight-text'>" + userTodayTasks.size() + "</span> 项任务，请留意查看！</p>" +
                "</div>" +
                "<table class='task-table'>" +
                "<tr><th>任务名称</th><th>截止时间</th><th>任务状态</th></tr>" +
                taskTableRows.toString() +
                "</table>" +
                "<div class='mail-footer'>" +
                "<p>本邮件由系统自动发送，请勿直接回复</p>" +
                "<p>如有疑问，请联系系统管理员</p>" +
                "</div>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
}