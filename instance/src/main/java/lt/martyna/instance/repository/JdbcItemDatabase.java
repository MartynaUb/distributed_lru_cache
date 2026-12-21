package lt.martyna.instance.repository;

import lt.martyna.common.entity.Item;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@ConditionalOnProperty(name = "cache.storage", havingValue = "jdbc")
public class JdbcItemDatabase implements ItemDatabase {
    private final JdbcTemplate jdbcTemplate;

    public JdbcItemDatabase(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void put(Item item) {
        int updated = jdbcTemplate.update(
                "UPDATE item SET item_value = ? WHERE item_key = ?", item.value(), item.key());
        if (updated == 0) {
            jdbcTemplate.update(
                    "INSERT INTO item (item_key, item_value) VALUES (?, ?)", item.key(), item.value());
        }
    }

    @Override
    public Optional<Item> get(String key) {
        return jdbcTemplate.query(
                        "SELECT item_value FROM item WHERE item_key = ?",
                        (resultSet, rowNum) -> new Item(key, resultSet.getString(1)),
                        key)
                .stream()
                .findFirst();
    }

    @Override
    public void delete(String key) {
        jdbcTemplate.update("DELETE FROM item WHERE item_key = ?", key);
    }
}
