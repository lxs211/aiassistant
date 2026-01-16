package com.it.aiassistant.config;

import com.it.aiassistant.tools.TaskTools;
import jakarta.annotation.Resource;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Primary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * 参考 https://blog.csdn.net/m0_48514299/article/details/149447229
 */

@Configuration
public class ToolIntegrationConfig {


    @Bean
    @Primary // 标记为主要Bean，解决冲突
    @Lazy
    public ToolCallbackProvider combinedToolCallbackProvider(TaskTools taskTools,ToolCallbackProvider toolCallbackProvider) {
        // 1. 创建自定义工具的提供者
        ToolCallbackProvider customProvider = MethodToolCallbackProvider.builder()
                .toolObjects(taskTools)
                .build();

        // 2. 创建合并提供者
        return () -> {
            List<FunctionCallback> allCallbacks = new ArrayList<>();

            // 添加MCP工具
            if (toolCallbackProvider != null) {
                allCallbacks.addAll(Arrays.asList(toolCallbackProvider.getToolCallbacks()));
            }
            // 添加自定义工具
            allCallbacks.addAll(Arrays.asList(customProvider.getToolCallbacks()));
            return allCallbacks.toArray(new ToolCallback[0]);
        };
    }


}
