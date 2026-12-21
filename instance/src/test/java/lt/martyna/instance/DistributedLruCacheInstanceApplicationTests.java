package lt.martyna.instance;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "grpc.server.port=-1")
class DistributedLruCacheInstanceApplicationTests {
    @Test
    void contextLoads() {
    }

}
