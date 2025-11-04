package com.notification.notification.entity;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Map;

@Getter
@Setter
public class SendEmailRequest  {
     // Use ID instead of entire object for requests
    private String templateName;
    private Map<String, String> variables;
    private String to;
}