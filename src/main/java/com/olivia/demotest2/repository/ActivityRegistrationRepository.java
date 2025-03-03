package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.ActivityRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActivityRegistrationRepository extends JpaRepository<ActivityRegistration, Long> {

    boolean existsByUserIdAndActivityIdAndStatus(Long userId, Long activityId, Integer status);

    List<ActivityRegistration> findTop3ByActivityIdOrderByRegistrationTimeDesc(Long activityId);

    Optional<ActivityRegistration> findByUserIdAndActivityIdAndNameAndPhone(Long userId, Long activityId, String name, String phone);

    Optional<ActivityRegistration> findByUserIdAndId(Long userId, Long id);

    // 查询指定用户和活动的报名记录
    Optional<ActivityRegistration> findByUserIdAndActivityId(Long userId, Long activityId);

    // 查询某活动的所有报名记录
    // Custom query method to find registrations by activityId and status
    List<ActivityRegistration> findByActivityIdAndStatus(Long activityId, Integer status);

    // JPQL 删除方法，根据用户ID和活动ID删除记录
    @Modifying
    @Transactional
    void deleteByUserIdAndActivityId(Long userId, Long activityId);
}

