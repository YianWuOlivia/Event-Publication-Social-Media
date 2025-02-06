package com.olivia.demotest2;

import com.olivia.demotest2.Service.UserRepository;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionRequest;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import com.volcengine.ark.runtime.model.embeddings.EmbeddingRequest;
import com.volcengine.ark.runtime.model.embeddings.EmbeddingResult;
import com.volcengine.ark.runtime.service.ArkService;
import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class UserRepositoryTest {

//    @Autowired
//    private UserRepository userRepository;
//
//    @Test
//    public void testUserRepository() {
//        String phoneNumber = "1234567890";
//
//        // 保存用户
//        User user = new User();
//        user.setPhoneNumber(phoneNumber);
//        user.setUsername("usertest1");
//        user.setPassword("123456");
//        userRepository.save(user);
//
//        // 查询用户
//        User fetchedUser = userRepository.findByPhoneNumber(phoneNumber);
//        assertThat(fetchedUser).isNotNull();
//        assertThat(fetchedUser.getPhoneNumber()).isEqualTo(phoneNumber);
//    }


//    @Test
//    public void test() {
//        ConnectionPool connectionPool = new ConnectionPool(5, 1, TimeUnit.SECONDS);
//        Dispatcher dispatcher = new Dispatcher();
//        ArkService service = ArkService.builder()
//                .dispatcher(dispatcher)
//                .connectionPool(connectionPool)
//                .baseUrl("https://ark.cn-beijing.volces.com/api/v3")
//                .apiKey("54b41b5f-9bdf-43ed-be85-f681126f9b36")
//                .build();
//
//            System.out.println("\n----- embeddings request -----");
//
//            List<String> inputs = new ArrayList<>();
//            inputs.add("The food was delicious and the waiter...");
//            EmbeddingRequest chatCompletionRequest = EmbeddingRequest.builder()
//                    .model("ep-20250108103825-d5dt5")
//                    .input(inputs)
//                    .build();
//
//            EmbeddingResult res = service.createEmbeddings(chatCompletionRequest);
//            System.out.println(res);
//
//
//            // shutdown service after all requests is finished
//            service.shutdownExecutor();
//    }
}

