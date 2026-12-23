package org.example.cmmaicodebacktend.ai.model.message;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)  //生成equals和hashcode方法
@NoArgsConstructor
public class ToolRequestMessage extends  StreamMessage{

    private String id;

    private String name;

    private String arguments;

    public ToolRequestMessage(ToolExecutionRequest toolExecutionRequest){
        super(StreamMessageTypeEnum.TOOL_REQUEST.getValue());
        this.id=toolExecutionRequest.id();
        this.name=toolExecutionRequest.name();
        this.arguments=toolExecutionRequest.arguments();
    }

}
