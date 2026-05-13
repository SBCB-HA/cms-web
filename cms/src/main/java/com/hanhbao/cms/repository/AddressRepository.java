package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Integer> {
    List<Address> findByUserUserId (Integer userId);
    Optional<Address> findByUserUserIdAndIsDefaultTrue(Integer userId);

    @Modifying
    @Transactional
    @Query("Update Address a SET a.isDefault = false WHERE a.user.userId = :userId")
    void clearDefaultByUserId (Integer userId);
}
