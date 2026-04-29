package com.vapeshop.dto;

import com.vapeshop.entity.Address;

public class AddressResponse {
    private Long id;
    private String name;
    private String phone;
    private String country;
    private String city;
    private String district;
    private String detail;
    private Boolean isDefault;

    public AddressResponse() {}

    public AddressResponse(Long id, String name, String phone, String country, String city,
                          String district, String detail, Boolean isDefault) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.country = country;
        this.city = city;
        this.district = district;
        this.detail = detail;
        this.isDefault = isDefault;
    }

    public static AddressResponse fromEntity(Address address) {
        return new AddressResponse(
            address.getId(),
            address.getName(),
            address.getPhone(),
            address.getCountry(),
            address.getCity(),
            address.getDistrict(),
            address.getDetail(),
            address.getIsDefault()
        );
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public Boolean getIsDefault() { return isDefault; }
    public void setIsDefault(Boolean isDefault) { this.isDefault = isDefault; }
}
