package org.jeecg.modules.vlChat.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class ChatVo {
    private String model;
    private Boolean stream;
    private Format format;
    private Map<String,Object> options;

    private List<Message> messages;


    public ChatVo() {
        this.model="qwen2.5vl:7b";
        this.model="mistral-small3.1:latest";
//        this.model="PetrosStav/gemma3-tools:12b";
        this.stream=false;
        this.format = new Format();
        Map<String,Object> optionsMap = new HashMap<>();
        optionsMap.put("temperature",0);
        this.options = optionsMap;
        this.messages = new ArrayList<>();
        Message message = new Message();
        message.setRole("user");
        this.messages.add(message);
    }

    @Data
    public static class Format{
        private String type;
        private Map<String, Object> properties;
        private List<String> required;
        // 默认构造函数
        public Format() {
            this.type="object";
            this.properties = new HashMap<>();
            this.required  = new ArrayList<>();
        }
    }

    @Data
    public static class  Message{
        private String role;
        private String content;
        private List<String> images;
    }




}
