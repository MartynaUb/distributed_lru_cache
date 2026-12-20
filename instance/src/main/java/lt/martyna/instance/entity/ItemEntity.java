package lt.martyna.instance.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class ItemEntity {
    @Id
    private final String key;
    private final String value;

    public ItemEntity(String key, String value) {
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }
}
