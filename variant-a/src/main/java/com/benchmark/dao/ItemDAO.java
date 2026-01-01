package com.benchmark.dao;

import com.benchmark.entity.Item;
import com.benchmark.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

public class ItemDAO {
    private final SessionFactory sessionFactory;

    public ItemDAO() {
        this.sessionFactory = HibernateUtil.getSessionFactory();
    }

    public List<Item> findAll(int page, int size) {
        try (Session session = sessionFactory.openSession()) {
            Query<Item> query = session.createQuery("FROM Item", Item.class);
            query.setFirstResult(page * size);
            query.setMaxResults(size);
            return query.list();
        }
    }

    public List<Item> findByCategoryId(Long categoryId, int page, int size) {
        try (Session session = sessionFactory.openSession()) {
            Query<Item> query = session.createQuery(
                    "FROM Item i WHERE i.category.id = :categoryId", Item.class);
            query.setParameter("categoryId", categoryId);
            query.setFirstResult(page * size);
            query.setMaxResults(size);
            return query.list();
        }
    }

    public long count() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("SELECT COUNT(*) FROM Item", Long.class)
                    .uniqueResult();
        }
    }

    public long countByCategoryId(Long categoryId) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                    "SELECT COUNT(*) FROM Item i WHERE i.category.id = :categoryId", Long.class)
                    .setParameter("categoryId", categoryId)
                    .uniqueResult();
        }
    }

    public Optional<Item> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return Optional.ofNullable(session.get(Item.class, id));
        }
    }

    public Item save(Item item) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.persist(item);
            session.getTransaction().commit();
            return item;
        }
    }

    public Optional<Item> update(Long id, Item item) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Item existing = session.get(Item.class, id);
            if (existing != null) {
                existing.setSku(item.getSku());
                existing.setName(item.getName());
                existing.setPrice(item.getPrice());
                existing.setStock(item.getStock());
                if (item.getCategory() != null) {
                    existing.setCategory(item.getCategory());
                }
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
            Item item = session.get(Item.class, id);
            if (item != null) {
                session.remove(item);
                session.getTransaction().commit();
                return true;
            }
            session.getTransaction().rollback();
            return false;
        }
    }
}

