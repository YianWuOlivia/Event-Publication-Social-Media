package com.olivia.demotest2.Service;

//import com.olivia.demotest2.entity.User;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//public interface UserRepository extends JpaRepository<User, Long> {
//    // Find a user by their phone number
//    User findByPhoneNumber(String phoneNumber);
//}
import com.olivia.demotest2.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhoneNumber(String phoneNumber);
    List<User> findByNicknameContaining(String username);  // 根据用户名模糊查询
    Optional<User> findByNickname(String nickname);
}

