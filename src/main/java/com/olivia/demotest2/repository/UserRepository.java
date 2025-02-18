package com.olivia.demotest2.repository;

//import com.olivia.demotest2.entity.User;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//public interface UserRepository extends JpaRepository<User, Long> {
//    // Find a user by their phone number
//    User findByPhoneNumber(String phoneNumber);
//}
import com.olivia.demotest2.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhoneNumber(String phoneNumber);
    Page<User> findByNicknameContaining(String username, Pageable pageable);  // 根据用户名模糊查询
    Optional<User> findByNickname(String nickname);

    @Query("SELECT u.id FROM User u WHERE u.nickname IN :nicknames")
    List<Long> findUserIdsByNicknames(List<String> nicknames);

    Optional<User> findByUserID(String userId);
}

