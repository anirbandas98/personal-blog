package com.example.auth.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "app_config")
public class AppConfig {
    @Id
    private String id;
    private String value;

    public AppConfig() {}
    public AppConfig(String id, String value) { this.id = id; this.value = value; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
}