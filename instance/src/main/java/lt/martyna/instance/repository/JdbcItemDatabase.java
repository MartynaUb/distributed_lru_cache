package lt.martyna.instance.repository;

import entity.Item;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class MySqlItemDatabase implements ItemDatabase {

    private final JdbcTemplate jdbcTemplate;

    public MySqlItemDatabase(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void put(Item item) {
        jdbcTemplate.update("INSERT INTO item VALUES (?, ?, ?, ?)", item.key(), item.value());
    }

    @Override
    public Optional<Item> get(String key) {
        String value = jdbcTemplate.queryForObject(
                "SELECT value FROM item WHERE key = ?", String.class);
        return value == null ? Optional.empty() : Optional.of(new Item(key, value));
    }

    @Override
    public void delete(String key) {
    }
}
