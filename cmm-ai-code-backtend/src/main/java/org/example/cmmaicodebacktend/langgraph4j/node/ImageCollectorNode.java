package org.example.cmmaicodebacktend.langgraph4j.node;

import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.prebuilt.MessagesState;

import java.util.Map;

@Slf4j
public class ImageCollectorNode {

    public static AsyncNodeAction<MessagesState<String>> makeNode() {
        return AsyncNodeAction.node_async(state -> {
            log.info("Node  is running", state.data().get("message"));
            return Map.of("message", "获取图片素材");
        });
    }
}
