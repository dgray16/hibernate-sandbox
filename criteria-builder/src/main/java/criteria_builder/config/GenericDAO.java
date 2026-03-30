package criteria_builder.config;

import criteria_builder.entities.Service;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import jakarta.persistence.criteria.Subquery;
import org.hibernate.Session;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Created by java-user on 27.01.2017.
 */
public class GenericDAO<T> implements IGenericDAO<T> {

    @Override
    public List<T> list(Class<T> type) {
        List<T> list;
        getSession().beginTransaction();
        CriteriaBuilder criteriaBuilder = getSession().getCriteriaBuilder();
        CriteriaQuery<T> query = criteriaBuilder.createQuery(type);
        Root<T> root = query.from(type);
        query.select(root);

        list = getSession().createQuery(query).getResultList();
        getSession().getTransaction().commit();

        return list;
    }

    @Override
    public Long count(Class<T> type) {
        Session session = getSession();
        session.beginTransaction();

        CriteriaBuilder criteriaBuilder = session.getCriteriaBuilder();
        CriteriaQuery<Long> criteriaQuery = criteriaBuilder.createQuery(Long.class);

        criteriaQuery.select(criteriaBuilder.count(criteriaQuery.from(type)));

        Long count = session.createQuery(criteriaQuery).getSingleResult();
        session.getTransaction().commit();

        return count;
    }

    @Override
    public void update() {
        Session session = getSession();
        session.beginTransaction();

        Service entity = session.find(Service.class, 1);
        entity.setHost(entity.getHost() + "--" + ThreadLocalRandom.current().nextInt(200, 400));
        session.persist(entity);

        session.getTransaction().commit();
    }

    @Override
    public void add(T instance) {
        getSession().beginTransaction();
        getSession().persist(instance);
        getSession().getTransaction().commit();
    }

    @Override
    public void remove(T instance) {
        getSession().beginTransaction();
        getSession().remove(instance);
        getSession().getTransaction().commit();
    }

    @Override
    public List groupBy(Class<T> type, String ... filters) {
        List<T> list;
        getSession().beginTransaction();
        CriteriaBuilder criteriaBuilder = getSession().getCriteriaBuilder();
        CriteriaQuery<T> query = criteriaBuilder.createQuery(type);
        Root<T> root = query.from(type);

        List<Expression<?>> grouppedBy = Arrays.stream(filters).map(root::get).collect(Collectors.toUnmodifiableList());
        List<Selection<?>> columns = Arrays.stream(filters).map(root::get).collect(Collectors.toUnmodifiableList());

        query
                .multiselect(columns)
                .groupBy(grouppedBy);

        list = getSession().createQuery(query).getResultList();
        getSession().getTransaction().commit();

        return list;
    }

    @Override
    public List<T> having(Class<T> type, Integer number, String ... columns) {
        List<T> list;
        getSession().beginTransaction();
        CriteriaBuilder criteriaBuilder = getSession().getCriteriaBuilder();
        CriteriaQuery<T> query = criteriaBuilder.createQuery(type);
        Root<T> root = query.from(type);

        List<Selection<?>> columnsList = Arrays.stream(columns).map(root::get).collect(Collectors.toList());
        List<Expression<?>> groupedBy = Arrays.stream(columns).map(root::get).collect(Collectors.toList());

        query
                .multiselect(columnsList)
                .groupBy(groupedBy)
                .having(criteriaBuilder.gt(criteriaBuilder.max(root.get("port")), number));

        list = getSession().createQuery(query).getResultList();
        getSession().getTransaction().commit();

        return list;
    }

    @Override
    public List<T> in(Class<T> type, String column, Integer ... values) {
        List<T> list;
        getSession().beginTransaction();
        CriteriaBuilder criteriaBuilder = getSession().getCriteriaBuilder();
        CriteriaQuery<T> query = criteriaBuilder.createQuery(type);
        Root<T> root = query.from(type);

        query.where(root.get(column).in(values));

        list = getSession().createQuery(query).getResultList();
        getSession().getTransaction().commit();

        return list;
    }

    @Override
    public List<T> notIn(Class<T> type, String column, Integer... values) {
        List<T> list;
        getSession().beginTransaction();
        CriteriaBuilder criteriaBuilder = getSession().getCriteriaBuilder();
        CriteriaQuery<T> query = criteriaBuilder.createQuery(type);
        Root<T> root = query.from(type);

        query.where(criteriaBuilder.not(root.get(column).in(values)));

        list = getSession().createQuery(query).getResultList();
        getSession().getTransaction().commit();

        return list;
    }

    @Override
    public void dropIndex(String indexName) {
        getSession().beginTransaction();
        getSession().createNativeQuery("DROP INDEX IF EXISTS " + indexName + ";", Void.class).executeUpdate();
        getSession().getTransaction().commit();
    }

    @Override
    public List<T> notExists(Class parent, Class child) {
        List<T> list;
        getSession().beginTransaction();

        CriteriaBuilder criteriaBuilder = getSession().getCriteriaBuilder();
        CriteriaQuery<Object> query = criteriaBuilder.createQuery(parent);
        Root<Object> rootParent = query.from(parent);

        CriteriaQuery<Object> select = query.select(rootParent);

        Subquery<Object> subquery = query.subquery(child);
        Root rootChild = subquery.from(child);

        subquery.select(rootChild.get("service"));

        select.where(criteriaBuilder.not(criteriaBuilder.exists(subquery)));

        list = (List<T>) getSession().createQuery(select).getResultList();
        getSession().getTransaction().commit();

        return list;
    }

    @Override
    public List<T> subquery(Class parentClass, Class childClass) {
        List<T> list;
        Session session = getSession();
        session.beginTransaction();
        HibernateCriteriaBuilder criteriaBuilder = session.getCriteriaBuilder();

        CriteriaQuery query = criteriaBuilder.createQuery(parentClass);
        Root parentTable = query.from(parentClass);

        Subquery subquery = query.subquery(childClass);
        Root childTable = subquery.from(childClass);

        query.where(criteriaBuilder.exists(subquery.where(childTable.get("service").equalTo(parentTable))));
        list = session.createQuery(query).getResultList();

        session.getTransaction().commit();
        return list;
    }

    @Override
    public Number min(Class type, String field) {
        Number result;
        getSession().beginTransaction();
        CriteriaBuilder criteriaBuilder = getSession().getCriteriaBuilder();
        CriteriaQuery<Number> query = criteriaBuilder.createQuery(Number.class);
        Root<T> root = query.from(type);

        query.select(criteriaBuilder.min(root.get(field)));

        result = getSession().createQuery(query).getSingleResult();
        getSession().getTransaction().commit();

        return result;
    }

    @Override
    public Number max(Class type, String field) {
        Number result;
        getSession().beginTransaction();
        CriteriaBuilder criteriaBuilder = getSession().getCriteriaBuilder();
        CriteriaQuery<Number> query = criteriaBuilder.createQuery(Number.class);
        Root<T> root = query.from(type);

        query.select(criteriaBuilder.max(root.get(field)));

        result = getSession().createQuery(query).getSingleResult();
        getSession().getTransaction().commit();

        return result;
    }

    @Override
    public Number avg(Class type, String field) {
        Number result;
        getSession().beginTransaction();
        CriteriaBuilder criteriaBuilder = getSession().getCriteriaBuilder();
        CriteriaQuery<Number> query = criteriaBuilder.createQuery(Number.class);
        Root<T> root = query.from(type);

        query.select(criteriaBuilder.avg(root.get(field)));

        result = getSession().createQuery(query).getSingleResult();
        getSession().getTransaction().commit();

        return result;
    }

    @Override
    public void callStoredProcedure(String name, String value) {
        getSession().beginTransaction();

        getSession().createNativeQuery("CALL " + name + "('" + value + "')", Void.class).executeUpdate();

        /*StoredProcedureQuery query = getSession().createStoredProcedureQuery(name);
        query.registerStoredProcedureParameter(arg, String.class, ParameterMode.IN);

        query.setParameter(arg, value);

        query.execute();*/

        getSession().getTransaction().commit();
    }

    private Session getSession() {
        return HibernateUtil.getSessionFactory().getCurrentSession() == null
                ? HibernateUtil.getSessionFactory().openSession()
                : HibernateUtil.getSessionFactory().getCurrentSession();
    }
}
