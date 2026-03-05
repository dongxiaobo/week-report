package com.weeklyreport.service;

import com.weeklyreport.controller.dto.GenerateAndSendEmailRequest;
import com.weeklyreport.controller.dto.SendEmailRequest;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 通过 MCP 客户端调用邮件工具发送邮件。
 * 依赖 application.yml 中配置的 stdio.connections.email（Python email_server.py）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class McpEmailService {

    private static final String EMAIL_CONNECTION_NAME = "email";

    /**
     * 简单发邮件时调用的 MCP 工具名，需与 Python 服务端暴露的工具名一致（如 send_email）。
     */
    @Value("${app.mcp.email-tool-name:send_email}")
    private String emailToolName;

    /**
     * 一键生成周报并发送邮件时调用的 MCP 工具名，需与 Python 端 generate_and_send_email 对齐。
     */
    @Value("${app.mcp.generate-email-tool-name:generate_and_send_email}")
    private String generateEmailToolName;

    private final List<McpSyncClient> mcpSyncClients;

    /**
     * 获取名为 "email" 的 MCP 客户端。
     * 与 application.yml 中 stdio.connections.email 对应。
     * 若服务端上报的名称不是 "email"，则当仅有一个客户端时使用该唯一客户端。
     */
    private Optional<McpSyncClient> getEmailClient() {
        if (mcpSyncClients == null || mcpSyncClients.isEmpty()) {
            return Optional.empty();
        }
        Optional<McpSyncClient> byName = mcpSyncClients.stream()
                .filter(c -> EMAIL_CONNECTION_NAME.equals(getServerName(c)))
                .findFirst();
        if (byName.isPresent()) {
            return byName;
        }
        if (mcpSyncClients.size() == 1) {
            return Optional.of(mcpSyncClients.get(0));
        }
        return Optional.empty();
    }

    private String getServerName(McpSyncClient client) {
        try {
            return client.getServerInfo() != null ? client.getServerInfo().name() : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 列出 email MCP 服务暴露的工具名，便于调试或动态解析工具名。
     */
    public List<String> listEmailToolNames() {
        return getEmailClient()
                .map(client -> {
                    try {
                        McpSchema.ListToolsResult result = client.listTools();
                        if (result != null && result.tools() != null) {
                            return result.tools().stream()
                                    .map(McpSchema.Tool::name)
                                    .toList();
                        }
                    } catch (Exception e) {
                        log.warn("列出 MCP 邮件工具失败", e);
                    }
                    return List.<String>of();
                })
                .orElse(List.of());
    }

    /**
     * 解析实际要调用的邮件工具名：优先使用配置的 app.mcp.email-tool-name；
     * 若不存在则优先选名称含 send 或 email 的工具；否则仅当只有一个工具时使用该工具。
     */
    private String resolveSendEmailToolName(McpSyncClient client) {
        try {
            McpSchema.ListToolsResult result = client.listTools();
            if (result == null || result.tools() == null || result.tools().isEmpty()) {
                return emailToolName;
            }
            var tools = result.tools();
            var configured = tools.stream().filter(t -> emailToolName.equals(t.name())).findFirst();
            if (configured.isPresent()) {
                return configured.get().name();
            }
            var sendOrEmail = tools.stream()
                    .filter(t -> {
                        String n = t.name().toLowerCase();
                        return n.contains("send") || n.contains("email");
                    })
                    .findFirst();
            if (sendOrEmail.isPresent()) {
                return sendOrEmail.get().name();
            }
            if (tools.size() == 1) {
                return tools.get(0).name();
            }
            return emailToolName;
        } catch (Exception e) {
            log.warn("解析邮件工具名失败，使用默认: {}", emailToolName, e);
            return emailToolName;
        }
    }

    /**
     * 通过 MCP 调用简单邮件工具发送邮件（映射到 Python 端 send_email / send_simple_email 等）。
     *
     * @param request 收件人、主题、正文等
     * @return 工具返回的文本内容（通常为成功或错误信息）
     * @throws IllegalStateException 未找到 email MCP 客户端
     * @throws RuntimeException      调用工具失败或返回错误
     */
    public String sendEmail(SendEmailRequest request) {
        McpSyncClient client = getEmailClient()
                .orElseThrow(() -> new IllegalStateException(
                        "未找到 MCP 邮件客户端，请确认 application.yml 中 spring.ai.mcp.client.stdio.connections.email 已配置且 Python 邮件服务可启动。"));

        String toolName = resolveSendEmailToolName(client);
        Map<String, Object> args = buildSimpleEmailToolArguments(request);
        try {
            McpSchema.CallToolResult result = client.callTool(new McpSchema.CallToolRequest(toolName, args));
            if (result == null) {
                return "调用成功，无返回内容";
            }
            return extractTextContent(result);
        } catch (Exception e) {
            log.error("MCP 调用简单邮件工具失败: tool={}, args={}", toolName, args, e);
            throw new RuntimeException("发送邮件失败: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> buildSimpleEmailToolArguments(SendEmailRequest request) {
        Map<String, Object> args = new LinkedHashMap<>();
        args.put("to", request.getTo());
        args.put("subject", request.getSubject());
        args.put("body", request.getBody() != null ? request.getBody() : "");
        if (request.getCc() != null && !request.getCc().isBlank()) {
            args.put("cc", request.getCc());
        }
        return args;
    }

    /**
     * 通过 MCP 调用 Python 端 generate_and_send_email：
     * 先生成周报 Excel，再作为附件批量发送给领导或指定收件人。
     *
     * @param request 周报 JSON 路径、Key 描述路径、收件人等
     * @return 工具返回的文本内容（包含生成及发送统计信息）
     */
    public String generateAndSendEmail(GenerateAndSendEmailRequest request) {
        if (request.getRecipients() == null || request.getRecipients().isEmpty()) {
            throw new IllegalArgumentException("recipients（收件人列表）不能为空，需与 Python 端 generate_and_send_email 的必填参数保持一致");
        }
        McpSyncClient client = getEmailClient()
                .orElseThrow(() -> new IllegalStateException(
                        "未找到 MCP 邮件客户端，请确认 application.yml 中 spring.ai.mcp.client.stdio.connections.email 已配置且 Python 邮件服务可启动。"));

        String toolName = generateEmailToolName;
        Map<String, Object> args = buildGenerateAndSendEmailToolArguments(request);
        try {
            McpSchema.CallToolResult result = client.callTool(new McpSchema.CallToolRequest(toolName, args));
            if (result == null) {
                return "调用成功，无返回内容";
            }
            return extractTextContent(result);
        } catch (Exception e) {
            log.error("MCP 调用 generate_and_send_email 工具失败: tool={}, args={}", toolName, args, e);
            throw new RuntimeException("生成周报并发送邮件失败: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> buildGenerateAndSendEmailToolArguments(GenerateAndSendEmailRequest request) {
        Map<String, Object> args = new LinkedHashMap<>();
        args.put("json_data_file", request.getJsonDataFile());
        args.put("key_desc_file", request.getKeyDescFile());
        // recipients 为 Python 端必填参数，这里始终传递
        args.put("recipients", request.getRecipients());
        args.put("sender", request.getSender());
        args.put("password", request.getPassword());
        args.put("name", request.getName());
        if (request.getSubject() != null && !request.getSubject().isBlank()) {
            args.put("subject", request.getSubject());
        }
        if (request.getBody() != null && !request.getBody().isBlank()) {
            args.put("body", request.getBody());
        }
        if (request.getOutputFile() != null && !request.getOutputFile().isBlank()) {
            args.put("output_file", request.getOutputFile());
        }
        return args;
    }

    private String extractTextContent(McpSchema.CallToolResult result) {
        if (result.content() == null || result.content().isEmpty()) {
            return "调用成功，无返回内容";
        }
        StringBuilder sb = new StringBuilder();
        for (McpSchema.Content content : result.content()) {
            if (content instanceof McpSchema.TextContent text) {
                sb.append(text.text());
            }
        }
        return sb.isEmpty() ? "调用成功，无文本返回" : sb.toString();
    }
}
