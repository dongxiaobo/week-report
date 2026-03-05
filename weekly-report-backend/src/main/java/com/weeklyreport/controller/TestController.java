package com.weeklyreport.controller;

import com.weeklyreport.controller.dto.GenerateAndSendEmailRequest;
import com.weeklyreport.controller.dto.SendEmailRequest;
import com.weeklyreport.controller.vo.Result;
import com.weeklyreport.service.McpEmailService;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/test")
public class TestController { 

    private final ChatClient chatClient;
    private final McpEmailService mcpEmailService;

    public TestController(ChatClient.Builder chatClientBuilder, McpEmailService mcpEmailService) {
        this.chatClient = chatClientBuilder.build();
        this.mcpEmailService = mcpEmailService;
    }

    /**
     * Spring AI 测试接口：调用 OpenAI 模型，返回模型回复。
     * 需配置 spring.ai.openai.api-key
     */
    @GetMapping("/ai")
    public Result<Map<String, String>> ai(
            @RequestParam(defaultValue = "用一句话介绍你自己") String message) {
        String content = chatClient.prompt()
                .user(message)
                .call()
                .content();
        return Result.ok(Map.of(
                "prompt", message,
                "reply", content
        ));
    }

    /**
     * 测试发送简单邮件：通过 MCP 调用 Python 邮件服务（email_server.py）的 send_email 等工具发送邮件。
     * 需在 application.yml 中配置 stdio.connections.email，并保证 D:\python\email_server.py 可执行。
     *
     * @param request to 收件人, subject 主题, body 正文, cc 抄送（可选）
     * @return 发送结果（MCP 工具返回的文本）
     */
    @PostMapping("/email/send")
    public Result<Map<String, String>> sendEmail(@RequestBody SendEmailRequest request) {
        if (request.getTo() == null || request.getTo().isBlank()) {
            return Result.fail("收件人不能为空");
        }
        if (request.getSubject() == null || request.getSubject().isBlank()) {
            return Result.fail("邮件主题不能为空");
        }
        String result = mcpEmailService.sendEmail(request);
        return Result.ok(Map.of(
                "message", "发送请求已提交",
                "detail", result
        ));
    }

    /**
     * 一键生成周报并发送邮件：通过 MCP 调用 Python 邮件服务（email_server.py）中的 generate_and_send_email 工具。
     * 会根据 JSON 数据和 Key 描述生成 Excel 周报，并作为附件发送给默认领导邮箱或指定收件人。
     *
     * @param request jsonDataFile JSON 数据文件路径, keyDescFile Key 描述文件路径,
     *                subject 主题（可选）, body 正文（可选）, outputFile 输出 Excel 路径（可选）,
     *                recipients 收件人邮箱列表（必填，与 Python 端 generate_and_send_email 的必填参数保持一致）
     * @return 生成与发送结果（MCP 工具返回的文本）
     */
    @PostMapping("/email/generate-and-send")
    public Result<Map<String, String>> generateAndSendEmail(@RequestBody GenerateAndSendEmailRequest request) {
        if (request.getJsonDataFile() == null || request.getJsonDataFile().isBlank()) {
            return Result.fail("jsonDataFile（JSON 数据文件路径）不能为空");
        }
        if (request.getKeyDescFile() == null || request.getKeyDescFile().isBlank()) {
            return Result.fail("keyDescFile（Key 描述文件路径）不能为空");
        }
        if (request.getRecipients() == null || request.getRecipients().isEmpty()) {
            return Result.fail("recipients（收件人列表）不能为空");
        }
        String result = mcpEmailService.generateAndSendEmail(request);
        return Result.ok(Map.of(
                "message", "生成周报并发送邮件的请求已提交",
                "detail", result
        ));
    }

    /**
     * 列出当前 MCP 邮件服务暴露的工具名称，便于调试或确认 send_email / generate_and_send_email 等工具名。
     */
    @GetMapping("/email/tools")
    public Result<List<String>> listEmailTools() {
        List<String> tools = mcpEmailService.listEmailToolNames();
        return Result.ok(tools);
    }
}
