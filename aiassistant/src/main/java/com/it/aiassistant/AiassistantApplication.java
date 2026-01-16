package com.it.aiassistant;

import com.it.aiassistant.tools.TaskTools;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


@SpringBootApplication
@MapperScan("com.it.aiassistant.mapper")
public class AiassistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiassistantApplication.class, args);
    }


}
