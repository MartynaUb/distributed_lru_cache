package lt.martyna.instance.repository;

import lt.martyna.common.entity.Item;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ItemDatabaseIntegrationTest {
    abstract static class Contract {
        @Autowired
        ItemDatabase database;

        @Test
        void putThenGet() {
            database.put(new Item("a", "A"));

            assertEquals(Optional.of(new Item("a", "A")), database.get("a"));
        }

        @Test
        void putExistingKeyOverwritesValue() {
            database.put(new Item("b", "B1"));
            database.put(new Item("b", "B2"));

            assertEquals(Optional.of(new Item("b", "B2")), database.get("b"));
        }

        @Test
        void getMissingKeyReturnsEmpty() {
            assertEquals(Optional.empty(), database.get("missing"));
        }

        @Test
        void deleteRemovesKey() {
            database.put(new Item("c", "C"));

            database.delete("c");

            assertEquals(Optional.empty(), database.get("c"));
        }
    }

    @Nested
    @SpringBootTest(properties = {"grpc.server.port=-1", "cache.storage=jpa"})
    class Jpa extends Contract {
        @Test
        void usesJpaImplementation() {
            assertInstanceOf(SpringBasedItemDatabase.class, database);
        }
    }

    @Nested
    @SpringBootTest(properties = {"grpc.server.port=-1", "cache.storage=jdbc"})
    class Jdbc extends Contract {
        @Test
        void usesJdbcImplementation() {
            assertInstanceOf(JdbcItemDatabase.class, database);
        }
    }
}
