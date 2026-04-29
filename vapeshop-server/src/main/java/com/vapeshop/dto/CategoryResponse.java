package com.vapeshop.dto;

/**
 * 分类响应 DTO
 */
public class CategoryResponse {

    private String key;
    private String name;

    public CategoryResponse() {}

    public CategoryResponse(String key, String name) {
        this.key = key;
        this.name = name;
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
