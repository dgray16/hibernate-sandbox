package reactive;

import jakarta.persistence.criteria.CriteriaQuery;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.cfg.JdbcSettings;
import org.hibernate.cfg.SchemaToolingSettings;
import org.hibernate.reactive.provider.ReactiveServiceRegistryBuilder;
import org.hibernate.reactive.stage.Stage;
import org.testcontainers.containers.PostgreSQLContainerProvider;
import reactive.entity.User;

public final class ReactiveStarter {

    static void main() {
        try (var container = new PostgreSQLContainerProvider().newInstance("18-alpine")) {
            container.start();

            StandardServiceRegistry registry = new ReactiveServiceRegistryBuilder()
                    .applySetting(JdbcSettings.JAKARTA_JDBC_URL, container.getJdbcUrl())
                    .applySetting(JdbcSettings.JAKARTA_JDBC_USER, container.getUsername())
                    .applySetting(JdbcSettings.JAKARTA_JDBC_PASSWORD, container.getPassword())
                    .applySetting(SchemaToolingSettings.HBM2DDL_AUTO, "create")
                    .build();

            Metadata metadata = new MetadataSources(registry).addAnnotatedClass(User.class).buildMetadata();

            try (var factory = metadata.buildSessionFactory().unwrap(Stage.SessionFactory.class)) {
                factory
                        .withTransaction(session -> {
                            User user = new User();
                            user.setName("Gorillaz");
                            return session.persist(user);
                        })
                        .toCompletableFuture()
                        .join();

                Long size = factory
                        .withTransaction(session -> {
                            CriteriaQuery<User> query = session.getCriteriaBuilder().createQuery(User.class);
                            query.from(User.class);
                            return session.createQuery(query).getResultCount();
                        })
                        .toCompletableFuture()
                        .join();

                assert size == 1;
            }
        }
    }

}
