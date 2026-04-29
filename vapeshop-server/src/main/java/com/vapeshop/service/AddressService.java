package com.vapeshop.service;

import com.vapeshop.dto.AddressRequest;
import org.springframework.stereotype.Service;
import com.vapeshop.dto.AddressResponse;
import com.vapeshop.entity.Address;
import com.vapeshop.exception.BusinessException;
import com.vapeshop.repository.AddressRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AddressService {

    private final AddressRepository addressRepository;

    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    /**
     * 获取用户地址列表
     */
    public List<AddressResponse> getAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId)
            .stream()
            .map(AddressResponse::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * 创建地址
     */
    @Transactional
    public AddressResponse createAddress(Long userId, AddressRequest request) {
        Address address = new Address();
        address.setUserId(userId);
        updateAddressFields(address, request);

        // 如果设为默认，先移除其他默认
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            clearDefaultAddress(userId);
            address.setIsDefault(true);
        }

        Address saved = addressRepository.save(address);
        return AddressResponse.fromEntity(saved);
    }

    /**
     * 更新地址
     */
    @Transactional
    public AddressResponse updateAddress(Long userId, Long addressId, AddressRequest request) {
        Address address = getAddressIfOwned(userId, addressId);
        updateAddressFields(address, request);

        // 如果设为默认，先移除其他默认
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            clearDefaultAddress(userId);
            address.setIsDefault(true);
        }

        Address saved = addressRepository.save(address);
        return AddressResponse.fromEntity(saved);
    }

    /**
     * 删除地址
     */
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = getAddressIfOwned(userId, addressId);

        if (Boolean.TRUE.equals(address.getIsDefault())) {
            throw new BusinessException("CANNOT_DELETE_DEFAULT", "Cannot delete default address");
        }

        addressRepository.delete(address);
    }

    /**
     * 设置默认地址
     */
    @Transactional
    public void setDefaultAddress(Long userId, Long addressId) {
        Address address = getAddressIfOwned(userId, addressId);

        // 移除该用户的所有默认标记
        clearDefaultAddress(userId);

        // 设置新默认地址
        address.setIsDefault(true);
        addressRepository.save(address);
    }

    /**
     * 获取地址实体（内部使用）
     */
    public Address getAddressById(Long addressId) {
        return addressRepository.findById(addressId)
            .orElseThrow(() -> new BusinessException("ADDRESS_NOT_FOUND", "Address not found"));
    }

    /**
     * 校验地址归属
     */
    private Address getAddressIfOwned(Long userId, Long addressId) {
        Address address = getAddressById(addressId);
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException("ACCESS_DENIED", "Address does not belong to user");
        }
        return address;
    }

    /**
     * 清除用户所有默认地址标记
     */
    private void clearDefaultAddress(Long userId) {
        List<Address> addresses = addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
        addresses.forEach(addr -> {
            if (Boolean.TRUE.equals(addr.getIsDefault())) {
                addr.setIsDefault(false);
                addressRepository.save(addr);
            }
        });
    }

    /**
     * 更新地址字段
     */
    private void updateAddressFields(Address address, AddressRequest request) {
        if (request.getName() != null) {
            address.setName(request.getName());
        }
        if (request.getPhone() != null) {
            address.setPhone(request.getPhone());
        }
        if (request.getCountry() != null) {
            address.setCountry(request.getCountry());
        }
        if (request.getCity() != null) {
            address.setCity(request.getCity());
        }
        if (request.getDistrict() != null) {
            address.setDistrict(request.getDistrict());
        }
        if (request.getDetail() != null) {
            address.setDetail(request.getDetail());
        }
    }
}
