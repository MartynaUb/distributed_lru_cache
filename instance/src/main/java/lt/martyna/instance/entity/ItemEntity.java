package lt.martyna.instance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "item")
public class ItemEntity {
    @Id
    @Column(name = "item_key")
    private String key;

    @Column(name = "item_value")
    private String value;

    protected ItemEntity() {
    }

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
