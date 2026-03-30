package criteria_builder.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

/**
 * Created by a1 on 02.05.17.
 */
@Entity
public class Backup {

    @Id
    @GeneratedValue
    private Integer id;

    @Column(name = "hostname_value")
    private String hostnameValue;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getHostnameValue() {
        return hostnameValue;
    }

    public void setHostnameValue(String hostnameValue) {
        this.hostnameValue = hostnameValue;
    }
}
