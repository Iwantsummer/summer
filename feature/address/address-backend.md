# 地址管理模块 - 后端开发笔记

## 概述
收货地址增删改查，支持默认地址设置

## 引用依赖

```xml
<!-- pom.xml -->
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
</dependencies>
```

## 数据表

### addresses 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| name | VARCHAR(100) | 收货人 |
| phone | VARCHAR(50) | 电话 |
| country | VARCHAR(50) | 国家 |
| city | VARCHAR(100) | 城市 |
| district | VARCHAR(100) | 区县 |
| detail | TEXT | 详细地址 |
| is_default | BOOLEAN | 是否默认 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

## API 接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | /api/addresses | 地址列表 | 用户 |
| POST | /api/addresses | 新增地址 | 用户 |
| PUT | /api/addresses/{id} | 更新地址 | 用户 |
| DELETE | /api/addresses/{id} | 删除地址 | 用户 |
| PUT | /api/addresses/{id}/default | 设置默认 | 用户 |

## 关键业务：设置默认地址

### 流程
```
1. 用户选择某地址为默认
2. 将该用户所有地址的 is_default 设为 false
3. 将选中地址的 is_default 设为 true
```

### 实现
```java
@Transactional
public void setDefaultAddress(Long userId, Long addressId) {
    // 1. 移除该用户的所有默认标记
    List<Address> addresses = addressRepository.findByUserId(userId);
    addresses.forEach(addr -> addr.setIsDefault(false));
    addressRepository.saveAll(addresses);

    // 2. 设置新默认地址
    Address address = addressRepository.findById(addressId)
        .orElseThrow(() -> new BusinessException("地址不存在"));
    address.setIsDefault(true);
    addressRepository.save(address);
}
```

## DTO 设计

### AddressRequest
```java
public class AddressRequest {
    @NotBlank
    private String name;

    @NotBlank
    private String phone;

    @NotBlank
    private String country;

    @NotBlank
    private String city;

    private String district;

    @NotBlank
    private String detail;

    private Boolean isDefault;
}
```

### AddressResponse
```java
public class AddressResponse {
    private Long id;
    private String name;
    private String phone;
    private String country;
    private String city;
    private String district;
    private String detail;
    private Boolean isDefault;
}
```

## 状态
- [ ] 待开发
