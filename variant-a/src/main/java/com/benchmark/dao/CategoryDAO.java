package com.benchmark.dao;

import com.benchmark.entity.Category;
import com.benchmark.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

public class CategoryDAO {
    private final SessionFactory sessionFactory;

    public CategoryDAO() {
        this.sessionFactory = HibernateUtil.getSessionFactory();
    }

    public List<Category> findAll(int page, int size) {
        try (Session session = sessionFactory.openSession()) {
            Query<Category> query = session.createQuery("FROM Category", Category.class);
            query.setFirstResult(page * size);
            query.setMaxResults(size);
            return query.list();
        }
    }

    public long count() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("SELECT COUNT(*) FROM Category", Long.class)
                    .uniqueResult();
        }
    }

    public Optional<Category> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return Optional.ofNullable(session.get(Category.class, id));
        }
    }

    public Category save(Category category) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.persist(category);
            session.getTransaction().commit();
            return category;
        }
    }

    public Optional<Category> update(Long id, Category category) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Category existing = session.get(Category.class, id);
            if (existing != null) {
                existing.setCode(category.getCode());
                existing.setName(category.getName());
                session.merge(existing);
                session.getTransaction().commit();
                return Optional.of(existing);
            }
            session.getTransaction().rollback();
            return Optional.empty();
        }
    }

    public boolean delete(Long id) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Category category = session.get(Category.class, id);
            if (category != null) {
                session.remove(category);
                session.getTransaction().commit();
                return true;
            }
            session.getTransaction().rollback();
            return false;
        }
    }
}

