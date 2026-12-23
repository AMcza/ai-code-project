package org.example.cmmaicodebacktend.langgraph4j.demo;

import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphRepresentation;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.NodeOutput;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.prebuilt.MessagesState;
import org.bsc.langgraph4j.prebuilt.MessagesStateGraph;
import org.example.cmmaicodebacktend.langgraph4j.state.WorkflowContext;

import java.util.Map;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.example.cmmaicodebacktend.langgraph4j.node.ImageCollectorNode.makeNode;

@Slf4j
public class SimpleWorkflowApp {
//
//    static AsyncNodeAction<MessagesState<String>> makeStatefulNode(String messageName){
//        return AsyncNodeAction.node_async(state->{
//            WorkflowContext context=WorkflowContext.getContext(state);
//            log.info("执行节点：{}-{}");
//            log.info("Node {} is running");
//            return Map.of("message");
//        });
//    }

//    public static void main(String[] args) throws GraphStateException {
//        //创建工作流图
//        CompiledGraph<MessagesState<String>> workflow=new MessagesStateGraph<String>()
//                .addNode("image_controller",makeNode("获取图片素材"))
//                .addNode("prompt_enhancer",makeNode("增强提示词"))
//                .addNode("router",makeNode("智能路由选择"))
//                .addNode("code_generator",makeNode("网站代码生成"))
//                .addNode("project_builder",makeNode("项目构建"))
//                //添加边
//                .addEdge(START,"image_controller")
//                .addEdge("image_controller","prompt_enhancer")
//                .addEdge("prompt_enhancer","router")
//                .addEdge("router","code_generator")
//                .addEdge("router","project_builder")
//                .addEdge("project_builder",END)
//                .compile();
//        //初始化WorkflowContext-只设置基本信息
//        WorkflowContext initialContext=WorkflowContext.builder()
//                        .originalPrompt("创建一个cmm的个人博客网站")
//                        .currentStep("初始化")
//                        .build();
//        log.info("初始输入:{}",initialContext.getOriginalPrompt());
//        log.info("开始执行工作流");
//        GraphRepresentation graph=workflow.getGraph(GraphRepresentation.Type.MERMAID);
//        log.info("工作流图：\n{}",graph.toString());
//        //执行工作流
//        int stepCounter=1;
//        for(NodeOutput<MessagesState<String>> step:workflow.stream(Map.of())){
//            log.info("---第{}步完成---",++stepCounter);
//            //显示当前状态
//            WorkflowContext currentContext=WorkflowContext.getContext(step.state());
//            if(currentContext!=null){
//                log.info("当前步骤上下文:{}",currentContext);
//            }
//            log.info("步骤输出:{}",step);
//        }
//        log.info("工作流执行完成");
//    }
}
