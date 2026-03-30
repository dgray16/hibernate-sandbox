package criteria_builder.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Created by java-user on 27.01.2017.
 */
@Table(
        name = "services",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"host", "port"})}
        )
@Entity
public class Service {

    @Id
    @GeneratedValue
    private Integer id;

    @Column(unique = true)
    private String host;

    @Column(unique = true)
    private Integer port;

    public Service() {

    }

    public Service(Integer port) {
        this.port = port;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getHost() {
        return host;
    }
    public void setHost(String host) {
        this.host = host;
    }

    public Integer getPort() {
        return port;
    }
    public void setPort(Integer port) {
        this.port = port;
    }
}
